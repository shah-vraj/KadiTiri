package com.vraj.kaaditiri.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.ValueEventListener
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.util.CardSerializer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class GameRepositoryImpl @Inject constructor(db: DatabaseReference) : GameRepository {
    private val roomsRef = db.child("rooms")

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
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.get().await()

        if (!snapshot.exists()) throw Exception("Room not found")

        val room = snapshot.getValue(RoomDto::class.java)
            ?: throw IllegalStateException("Invalid room")

        if (room.participants.any { it.userId == user.userId }) return

        if (room.state != RoomDto.State.WAITING.name && room.state != RoomDto.State.NOT_READY.name)
            throw Exception("Game already started")

        val updatedParticipants = room.participants + user
        roomRef.child("participants").setValue(updatedParticipants).await()
    }

    override suspend fun updateState(roomCode: String, state: String) {
        roomsRef.child(roomCode).child("state").setValue(state).await()
    }

    override suspend fun updateParticipants(roomCode: String, participants: List<User>) {
        roomsRef.child(roomCode).child("participants").setValue(participants).await()
    }

    override suspend fun setTrumpSuit(roomCode: String, suit: Suit) {
        roomsRef.child(roomCode).child("trumpSuit").setValue(suit.name).await()
    }

    override suspend fun updateTurn(roomCode: String, userId: String) {
        roomsRef.child(roomCode).child("turn").setValue(userId).await()
    }

    override suspend fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>) {
        val serializedHands = hands.mapValues { CardSerializer.toJsonList(it.value) }
        roomsRef.child(roomCode).child("playingCards").setValue(serializedHands).await()
    }

    override suspend fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>) {
        roomsRef.child(roomCode).child("currentGame").setValue(cards).await()
    }

    override suspend fun addWinningCards(
        roomCode: String,
        userId: String,
        cardsWon: List<Card>
    ) {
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
        roomsRef.child(roomCode).removeValue().await()
    }

    override suspend fun leaveRoom(roomCode: String, userId: String) {
        val roomSnapshot = roomsRef.child(roomCode).get().await()
        if (!roomSnapshot.exists())
            return

        val room = roomSnapshot.getValue(RoomDto::class.java) ?: return
        if (room.host == userId) {
            closeRoom(roomCode)
        } else {
            val updatedParticipants = room.participants.filter { it.userId != userId }
            roomsRef.child(roomCode)
                .child("participants")
                .setValue(updatedParticipants)
                .await()
        }
    }

    override fun observeRoom(roomCode: String): Flow<Result<RoomDto>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(RoomDto::class.java)?.let { user ->
                    trySend(Result.success(user))
                } ?: trySend(Result.failure(Exception("Room not found")))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(error.toException()))
                close(error.toException())
            }
        }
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
        val roomRef = roomsRef.child(roomCode)
        val updates = mapOf(
            "currentBid" to bidAmount,
            "bidWinner" to userId
        )
        roomRef.updateChildren(updates).await()
    }

    override suspend fun passBid(roomCode: String, userId: String) {
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.child("activeBidders").get().await()
        if (snapshot.exists()) {
            val list = snapshot.getValue(object : GenericTypeIndicator<List<String>>() {})
                ?: emptyList()
            val updatedList = list - userId
            val updates = mapOf("activeBidders" to updatedList)
            roomRef.updateChildren(updates).await()
        }
    }

    override suspend fun setTrumpAndFriends(roomCode: String, suit: Suit, friends: List<String>) {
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
        roomsRef.child(roomCode).child("roundWinner").setValue(winnerId).await()
    }

    override suspend fun updateFriendCardTracking(
        roomCode: String,
        playCount: Map<String, Int>,
        owners: Map<String, String>
    ) {
        val updates = mapOf<String, Any>(
            "friendCardPlayCount" to playCount,
            "friendCardOwners" to owners
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun initializeVoting(roomCode: String) {
        val updates = mapOf<String, Any?>(
            "state" to RoomDto.State.VOTING.name,
            "reshuffleVotes" to null
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun castReshuffleVote(roomCode: String, userId: String, vote: String) {
        roomsRef.child(roomCode)
            .child("reshuffleVotes")
            .child(userId)
            .setValue(vote)
            .await()
    }

    override fun removeCurrentRoomListener() {
        roomEventListener?.let {
            roomsRef.removeEventListener(it)
        }
        roomEventListener = null
    }

    override fun removeAllListeners() {
        removeCurrentRoomListener()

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
                            else if (room.createdAt < twentyFourHoursAgo)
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

    companion object {
        private const val ROOM_CODE_LENGTH = 6
        private const val ALL_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        private val twentyFourHoursAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000
    }
}
