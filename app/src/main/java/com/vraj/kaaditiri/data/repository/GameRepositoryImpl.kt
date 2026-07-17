package com.vraj.kaaditiri.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Communication
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.util.CardSerializer
import com.vraj.kaaditiri.util.DeckGenerator
import com.vraj.kaaditiri.viewmodel.MainViewModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

@Singleton
class GameRepositoryImpl @Inject constructor(db: DatabaseReference) : GameRepository {
    private val roomsRef = db.child("rooms")

    private var currentRoomCode: String? = null
    private var roomEventListener: ValueEventListener? = null
    private var availableRoomsListener: ValueEventListener? = null
    private var joinedRoomsListener: ValueEventListener? = null

    override suspend fun createRoom(user: User): String {
        val roomCode = generateRoomCode()
        val roomDto = RoomDto(host = user.userId, participants = listOf(user))
        roomsRef.child(roomCode).setValue(roomDto).await()
        return roomCode
    }

    override suspend fun joinRoom(roomCode: String, user: User) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.abort()

            if (room.participants.any { it.userId == user.userId })
                return@runTransactionAwait Transaction.success(currentData)

            if (room.state != RoomDto.State.WAITING.name)
                return@runTransactionAwait Transaction.abort()

            val updatedParticipants = room.participants + user
            currentData.value = room.copy(participants = updatedParticipants)
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override suspend fun updateState(roomCode: String, state: String) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("state").setValue(state).await()
    }

    override suspend fun updateParticipants(roomCode: String, participants: List<User>) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("participants").setValue(participants).await()
    }

    override suspend fun setTrumpSuit(roomCode: String, suit: Suit) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("trumpSuit").setValue(suit.name).await()
    }

    override suspend fun updateTurn(roomCode: String, userId: String) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("turn").setValue(userId).await()
    }

    override suspend fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>) {
        if (roomCode.isBlank()) return
        val serializedHands = hands.mapValues { CardSerializer.toJsonList(it.value) }
        roomsRef.child(roomCode).child("playingCards").setValue(serializedHands).await()
    }

    override suspend fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("currentGame").setValue(cards).await()
    }

    override suspend fun addWinningCards(
        roomCode: String,
        userId: String,
        cardsWon: List<Card>
    ) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.child("winningCards").child(userId).get().await()
        val existingCards = if (snapshot.exists()) {
            snapshot.getValue(object : GenericTypeIndicator<List<String>>() {}) ?: emptyList()
        } else {
            emptyList()
        }
        val newCards = existingCards + CardSerializer.toJsonList(cardsWon)
        roomRef.child("winningCards").child(userId).setValue(newCards).await()
    }

    override suspend fun closeRoom(roomCode: String) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).removeValue().await()
    }

    override suspend fun leaveRoom(roomCode: String, userId: String) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.success(currentData)

            if (room.host == userId) {
                currentData.value = null
            } else {
                val updatedParticipants = room.participants.filter { it.userId != userId }
                currentData.value = room.copy(participants = updatedParticipants)
            }
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override fun observeRoom(roomCode: String): Flow<Result<RoomDto>> = callbackFlow {
        if (roomCode.isBlank()) {
            trySend(Result.failure(Exception("Invalid room code")))
            close()
            return@callbackFlow
        }
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.value == null) {
                    trySend(Result.failure(Exception("Room has been closed")))
                    close()
                    return
                }
                snapshot.getValue(RoomDto::class.java)?.let { room ->
                    trySend(Result.success(room))
                }
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(error.toException()))
                close(error.toException())
            }
        }
        currentRoomCode = roomCode
        roomEventListener = listener
        roomsRef.child(roomCode).addValueEventListener(listener)
        awaitClose { roomsRef.child(roomCode).removeEventListener(listener) }
    }

    override fun observeAvailableRooms(userId: String, onChange: (Map<String, RoomDto>) -> Unit) {
        val listener = getAvailableRoomsEventListener(userId, onChange)
        availableRoomsListener = listener
        roomsRef.orderByChild("state")
            .equalTo(RoomDto.State.WAITING.name)
            .addValueEventListener(listener)
    }

    override fun observeJoinedRooms(userId: String, onChange: (Map<String, RoomDto>) -> Unit) {
        val listener = getJoinedRoomsEventListener(userId, onChange)
        joinedRoomsListener = listener
        roomsRef.addValueEventListener(listener)
    }

    override suspend fun placeBid(roomCode: String, userId: String, bidAmount: Int) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.success(currentData)
            val isCurrentUserOnlyBidder = room.activeBidders.let { activeBidders ->
                activeBidders.size == 1 && activeBidders.first() == userId
            }
            val updatedRoom = when {
                isCurrentUserOnlyBidder -> room.copy(
                    currentBid = bidAmount,
                    bidWinner = userId,
                    turn = userId,
                    state = RoomDto.State.TRUMP_SELECTION.name
                )
                else -> room.copy(currentBid = bidAmount, bidWinner = userId, turn = userId)
            }
            currentData.value = updatedRoom
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override suspend fun passBid(roomCode: String, userId: String) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.success(currentData)
            val remainingBidders = room.activeBidders - userId
            val didAllPassedWithoutBidding = remainingBidders.isEmpty() && room.bidWinner == null
            val didAllPassedWithOneBidding = remainingBidders.size == 1 && room.bidWinner != null

            val updatedRoom = when {
                didAllPassedWithoutBidding -> {
                    room.copy(
                        activeBidders = remainingBidders,
                        state = RoomDto.State.VOTING.name,
                        reshuffleVotes = emptyMap()
                    )
                }

                didAllPassedWithOneBidding -> {
                    room.copy(
                        activeBidders = remainingBidders,
                        turn = remainingBidders.first(),
                        state = RoomDto.State.TRUMP_SELECTION.name
                    )
                }

                else -> room.copy(
                    activeBidders = remainingBidders,
                    turn = userId
                )
            }
            currentData.value = updatedRoom
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override suspend fun setTrumpAndFriends(roomCode: String, suit: Suit, friends: List<String>) {
        if (roomCode.isBlank()) return
        val updates = mapOf(
            "trumpSuit" to suit.name,
            "friendCards" to friends,
            "state" to RoomDto.State.PLAYING.name
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun initializeBidding(
        roomCode: String,
        participants: List<User>,
        initialBid: Int
    ) {
        if (roomCode.isBlank()) return
        val participantIds = participants.map { it.userId }
        val updates = mapOf(
            "state" to RoomDto.State.BIDDING.name,
            "currentBid" to initialBid,
            "turn" to participantIds.first(),
            "activeBidders" to participantIds,
            "bidWinner" to null,
            "reshuffleVotes" to null
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun setRoundWinner(roomCode: String, winnerId: String?) {
        if (roomCode.isBlank()) return
        roomsRef.child(roomCode).child("roundWinner").setValue(winnerId).await()
    }

    override suspend fun updateFriendCardTracking(
        roomCode: String,
        playCount: Map<String, Int>,
        owners: Map<String, String>
    ) {
        if (roomCode.isBlank()) return
        val updates = mapOf<String, Any>(
            "friendCardPlayCount" to playCount,
            "friendCardOwners" to owners
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun initializeVoting(roomCode: String) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.success(currentData)
            currentData.value = room.copy(
                state = RoomDto.State.VOTING.name,
                reshuffleVotes = emptyMap()
            )
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override suspend fun castReshuffleVote(roomCode: String, userId: String, vote: String) {
        if (roomCode.isBlank()) return
        val roomRef = roomsRef.child(roomCode)
        roomRef.runTransactionAwait { currentData ->
            val room = currentData.getValue(RoomDto::class.java)
                ?: return@runTransactionAwait Transaction.success(currentData)

            val updatedVotes = room.reshuffleVotes + (userId to vote)
            var updatedRoom = room.copy(reshuffleVotes = updatedVotes)

            if (updatedVotes.size == room.participants.size) {
                val bidVotes = updatedVotes.filter { it.value == MainViewModel.VOTE_BID }
                val participantsId = room.participants.map { it.userId }

                updatedRoom = when {
                    bidVotes.isEmpty() -> {
                        val deck = DeckGenerator.generateDeck(participantsId.size)
                        val playerHands = DeckGenerator.distributeCards(deck, participantsId)
                        updatedRoom.copy(
                            state = RoomDto.State.BIDDING.name,
                            playingCards = playerHands.mapValues { CardSerializer.toJsonList(it.value) },
                            currentBid = room.currentBid,
                            turn = participantsId.first(),
                            activeBidders = participantsId,
                            bidWinner = null,
                            reshuffleVotes = emptyMap()
                        )
                    }

                    bidVotes.size == 1 -> {
                        val winnerId = bidVotes.keys.first()
                        updatedRoom.copy(
                            state = RoomDto.State.TRUMP_SELECTION.name,
                            turn = winnerId,
                            bidWinner = winnerId,
                            reshuffleVotes = emptyMap()
                        )
                    }

                    else -> {
                        val deck = DeckGenerator.generateDeck(participantsId.size)
                        val playerHands = DeckGenerator.distributeCards(deck, participantsId)
                        updatedRoom.copy(
                            state = RoomDto.State.BIDDING.name,
                            playingCards = playerHands.mapValues { CardSerializer.toJsonList(it.value) },
                            currentBid = DeckGenerator.getInitialBid(participantsId.size),
                            turn = participantsId.first(),
                            activeBidders = participantsId,
                            bidWinner = null,
                            reshuffleVotes = emptyMap()
                        )
                    }
                }
            }

            currentData.value = updatedRoom
            return@runTransactionAwait Transaction.success(currentData)
        }
    }

    override suspend fun sendCommunication(roomCode: String, communication: Communication?) {
        if (roomCode.isBlank()) return
        val updates = mapOf("currentCommunication" to communication)
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override fun removeRoomListener() {
        roomEventListener?.let { listener ->
            currentRoomCode?.let { roomCode ->
                if (roomCode.isNotBlank())
                    roomsRef.child(roomCode).removeEventListener(listener)
            }
        }
        roomEventListener = null
        currentRoomCode = null
    }

    override fun removeAllListeners() {
        removeRoomListener()

        availableRoomsListener?.let {
            roomsRef.orderByChild("state")
                .equalTo(RoomDto.State.WAITING.name)
                .removeEventListener(it)
        }
        availableRoomsListener = null

        joinedRoomsListener?.let {
            roomsRef.removeEventListener(it)
        }
        joinedRoomsListener = null
    }

    private fun generateRoomCode(): String {
        return (1..ROOM_CODE_LENGTH)
            .map { ALL_CHARS[Random.nextInt(ALL_CHARS.length)] }
            .joinToString("")
    }

    private fun getAvailableRoomsEventListener(
        userId: String,
        onChange: (Map<String, RoomDto>) -> Unit
    ) =
        object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val availableRooms = snapshot.children.mapNotNull {
                    it.key?.let { roomCode ->
                        it.getValue(RoomDto::class.java)?.let { room ->
                            if (room.participants.any { user -> user.userId == userId })
                                null
                            else if (Instant.parse(room.createdAt).isBefore(availableRoomThreshold))
                                null
                            else roomCode to room
                        }
                    }
                }.toMap()
                onChange(availableRooms)
            }

            override fun onCancelled(error: DatabaseError) {
                // For now, do nothing on cancellation
            }
        }

    private fun getJoinedRoomsEventListener(
        userId: String,
        onChange: (Map<String, RoomDto>) -> Unit
    ) =
        object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val availableRooms = snapshot.children.mapNotNull {
                    it.key?.let { roomCode ->
                        it.getValue(RoomDto::class.java)?.let { room ->
                            if (room.participants.any { user -> user.userId == userId })
                                roomCode to room
                            else null
                        }
                    }
                }.toMap()
                onChange(availableRooms)
            }

            override fun onCancelled(error: DatabaseError) {
                // For now, do nothing on cancellation
            }
        }

    suspend fun DatabaseReference.runTransactionAwait(
        doTransaction: (MutableData) -> Transaction.Result
    ): DataSnapshot = suspendCancellableCoroutine { continuation ->
        val handler = object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result =
                doTransaction(currentData)

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                dataSnapshot: DataSnapshot?
            ) {
                if (error != null) {
                    continuation.resumeWithException(error.toException())
                } else if (committed && dataSnapshot != null) {
                    continuation.resume(dataSnapshot)
                } else {
                    // Handle cases where the transaction was not committed
                    // Can happen if retried and failed after 5 retries
                    continuation.resumeWithException(Exception("Transaction not committed"))
                }
            }
        }
        runTransaction(handler)
    }

    companion object {
        private const val ROOM_CODE_LENGTH = 6
        private const val ALL_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        private val availableRoomThreshold = Instant.now().minus(1, ChronoUnit.DAYS)
    }
}
