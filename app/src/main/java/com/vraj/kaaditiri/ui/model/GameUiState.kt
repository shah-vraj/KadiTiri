package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card

data class GameUiState(
    val roomCode: String = "",
    val host: String = "",
    val participants: List<User> = emptyList(),
    val state: String = RoomDto.State.NOT_READY.name,
    val trumpSuit: String? = null,
    val turn: String? = null,
    val playingCards: Map<String, List<Card>> = emptyMap(),
    val currentGame: List<Card> = emptyList(),
    val currentGameWithPlayer: List<Pair<String, Card>> = emptyList(),
    val winningCards: Map<String, List<Card>> = emptyMap(),
    val currentBid: Int = 0,
    val bidWinner: String? = null,
    val activeBidders: List<String> = emptyList(),
    val friendCards: List<String> = emptyList(),
    val friendCardOwners: Map<String, String> = emptyMap(),
    val friendCardPlayCount: Map<String, Int> = emptyMap(),
    val roundWinner: String? = null,
    val reshuffleVotes: Map<String, String> = emptyMap(),
    val baseFriends: Int = 0,
    val bonusFriendThreshold: Int = 0,
    val bonusFriends: Int = 0,
    val friendsCount: Int = 0
) {

    fun getBidWinnerName(): String =
        participants.find { it.userId == bidWinner }?.username ?: "None"

    fun getHostname(): String = getUsernameFromId(host)

    fun getPlayerTurnName(): String = getUsernameFromId(turn.orEmpty())

    fun getRoundWinnerName(): String = getUsernameFromId(roundWinner.orEmpty())

    private fun getUsernameFromId(userId: String): String =
        participants.find { it.userId == userId }?.username ?: "Unknown"
}
