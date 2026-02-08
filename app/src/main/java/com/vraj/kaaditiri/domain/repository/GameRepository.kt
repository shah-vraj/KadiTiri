package com.vraj.kaaditiri.domain.repository

import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Suit

interface GameRepository {
    suspend fun createRoom(hostUser: String): String

    suspend fun joinRoom(roomCode: String, username: String)

    suspend fun updateState(roomCode: String, state: String)

    suspend fun updateParticipants(roomCode: String, participants: List<String>)

    suspend fun setTrumpSuit(roomCode: String, suit: Suit)

    suspend fun updateTurn(roomCode: String, username: String)

    suspend fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>)

    suspend fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>)

    suspend fun addWinningCards(roomCode: String, username: String, cardsWon: List<Card>)

    suspend fun closeRoom(roomCode: String)

    suspend fun leaveRoom(roomCode: String, username: String)

    fun observeRoom(roomCode: String, onChange: (RoomDto) -> Unit)

    suspend fun placeBid(roomCode: String, username: String, bidAmount: Int, nextPlayer: String)

    suspend fun passBid(roomCode: String, username: String, nextPlayer: String)

    suspend fun setTrumpAndFriends(roomCode: String, suit: Suit, friends: List<String>)

    suspend fun initializeBidding(roomCode: String, participants: List<String>, initialBid: Int)

    suspend fun setRoundWinner(roomCode: String, winner: String?)

    suspend fun updateFriendCardTracking(
        roomCode: String,
        playCount: Map<String, Int>,
        owners: Map<String, String>
    )
}
