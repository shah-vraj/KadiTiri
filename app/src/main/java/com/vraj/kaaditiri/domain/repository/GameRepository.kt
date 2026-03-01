package com.vraj.kaaditiri.domain.repository

import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Communication
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.data.models.User
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createRoom(user: User): String

    suspend fun joinRoom(roomCode: String, user: User)

    suspend fun updateState(roomCode: String, state: String)

    suspend fun updateParticipants(roomCode: String, participants: List<User>)

    suspend fun setTrumpSuit(roomCode: String, suit: Suit)

    suspend fun updateTurn(roomCode: String, userId: String)

    suspend fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>)

    suspend fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>)

    suspend fun addWinningCards(roomCode: String, userId: String, cardsWon: List<Card>)

    suspend fun closeRoom(roomCode: String)

    suspend fun leaveRoom(roomCode: String, userId: String)

    fun observeRoom(roomCode: String) : Flow<Result<RoomDto>>

    fun observeAvailableRooms(userId: String, onChange: (Map<String, RoomDto>) -> Unit)

    fun observeJoinedRooms(userId: String, onChange: (Map<String, RoomDto>) -> Unit)

    suspend fun placeBid(roomCode: String, userId: String, bidAmount: Int)

    suspend fun passBid(roomCode: String, userId: String)

    suspend fun setTrumpAndFriends(roomCode: String, suit: Suit, friends: List<String>)

    suspend fun initializeBidding(
        roomCode: String,
        participants: List<User>,
        initialBid: Int
    )

    suspend fun setRoundWinner(roomCode: String, winnerId: String?)

    suspend fun updateFriendCardTracking(
        roomCode: String,
        playCount: Map<String, Int>,
        owners: Map<String, String>
    )

    suspend fun initializeVoting(roomCode: String)

    suspend fun castReshuffleVote(roomCode: String, userId: String, vote: String)

    suspend fun sendCommunication(roomCode: String, communication: Communication?)

    fun removeRoomListener()

    fun removeAllListeners()
}
