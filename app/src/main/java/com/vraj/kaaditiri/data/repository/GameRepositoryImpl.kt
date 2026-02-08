package com.vraj.kaaditiri.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.ValueEventListener
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.util.CardSerializer
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class GameRepositoryImpl @Inject constructor(db: DatabaseReference) : GameRepository {
    private val roomsRef = db.child("rooms")

    override suspend fun createRoom(hostUser: String): String {
        val roomCode = generateRoomCode()
        val roomDto = RoomDto(host = hostUser)
        roomsRef.child(roomCode).setValue(roomDto).await()
        return roomCode
    }

    override suspend fun joinRoom(roomCode: String, username: String) {
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.get().await()

        if (!snapshot.exists()) throw Exception("Room not found")

        val room = snapshot.getValue(RoomDto::class.java)
            ?: throw IllegalStateException("Invalid room")

        if (room.participants.contains(username))
            return // Already joined

        if (room.state != RoomDto.State.WAITING.name && room.state != RoomDto.State.NOT_READY.name)
            throw Exception("Game already started")

        val updatedParticipants = room.participants + username
        roomRef.child("participants").setValue(updatedParticipants).await()
    }

    override suspend fun updateState(roomCode: String, state: String) {
        roomsRef.child(roomCode).child("state").setValue(state).await()
    }

    override suspend fun updateParticipants(roomCode: String, participants: List<String>) {
        roomsRef.child(roomCode).child("participants").setValue(participants).await()
    }

    override suspend fun setTrumpSuit(roomCode: String, suit: Suit) {
        roomsRef.child(roomCode).child("trumpSuit").setValue(suit.name).await()
    }

    override suspend fun updateTurn(roomCode: String, username: String) {
        roomsRef.child(roomCode).child("turn").setValue(username).await()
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
        username: String,
        cardsWon: List<Card>
    ) {
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.child("winningCards").child(username).get().await()
        val existingCards = if (snapshot.exists()) {
            snapshot.getValue(object : GenericTypeIndicator<List<String>>() {}) ?: emptyList()
        } else {
            emptyList()
        }
        val newCards = existingCards + CardSerializer.toJsonList(cardsWon)
        roomRef.child("winningCards").child(username).setValue(newCards).await()
    }

    override suspend fun closeRoom(roomCode: String) {
        roomsRef.child(roomCode).removeValue().await()
    }

    override suspend fun leaveRoom(roomCode: String, username: String) {
        val roomSnapshot = roomsRef.child(roomCode).get().await()
        if (!roomSnapshot.exists())
            return

        val room = roomSnapshot.getValue(RoomDto::class.java) ?: return
        if (room.host == username) {
            closeRoom(roomCode)
        } else {
            val updatedParticipants = room.participants.filter { it != username }
            roomsRef.child(roomCode)
                .child("participants")
                .setValue(updatedParticipants)
                .await()
        }
    }

    override fun observeRoom(roomCode: String, onChange: (RoomDto) -> Unit) {
        roomsRef.child(roomCode)
            .addValueEventListener(
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        snapshot.getValue(RoomDto::class.java)?.let(onChange)
                    }

                    override fun onCancelled(error: DatabaseError) { }
                }
            )
    }

    override suspend fun placeBid(roomCode: String, username: String, bidAmount: Int, nextPlayer: String) {
        val roomRef = roomsRef.child(roomCode)
        val updates = mapOf(
            "currentBid" to bidAmount,
            "bidWinner" to username,
            "turn" to nextPlayer
        )
        roomRef.updateChildren(updates).await()
    }

    override suspend fun passBid(roomCode: String, username: String, nextPlayer: String) {
        val roomRef = roomsRef.child(roomCode)
        val snapshot = roomRef.child("activeBidders").get().await()
        if (snapshot.exists()) {
            val list = snapshot.getValue(object : GenericTypeIndicator<List<String>>() {}) ?: emptyList()
            val updatedList = list - username
            val updates = mapOf(
                "activeBidders" to updatedList,
                "turn" to nextPlayer
            )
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
        participants: List<String>,
        initialBid: Int
    ) {
        val updates = mapOf(
            "state" to RoomDto.State.BIDDING.name,
            "currentBid" to initialBid,
            "turn" to participants.first(),
            "activeBidders" to participants,
            "bidWinner" to null
        )
        roomsRef.child(roomCode).updateChildren(updates).await()
    }

    override suspend fun setRoundWinner(roomCode: String, winner: String?) {
        roomsRef.child(roomCode).child("roundWinner").setValue(winner).await()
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

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
    }
}
