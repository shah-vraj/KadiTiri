package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Communication
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.User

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
    val currentCommunication: Communication? = null,
    val baseFriends: Int = 0,
    val bonusFriendThreshold: Int = 0,
    val canHaveEvenTeamSize: Boolean = true,
    val friendsCount: Int = 0,
    val isProcessing: Boolean = false
) {
    val bidderTeamMembers by lazy {
        buildList {
            bidWinner?.let {
                add(it)
                addAll(friendCardOwners.values)
            }
        }
    }

    val scores by lazy {
        winningCards.mapValues { (_, cards) ->
            cards.sumOf { it.points() }
        }
    }

    fun getBidWinnerName(): String =
        participants.find { it.userId == bidWinner }?.username ?: "None"

    fun getHostname(): String = getUsernameFromId(host)

    fun getPlayerTurnName(): String = getUsernameFromId(turn.orEmpty())

    fun getRoundWinnerName(): String = getUsernameFromId(roundWinner.orEmpty())

    fun getBiddingTeamPlayers(): List<PlayerDetails> = participants
        .filter { it.userId in bidderTeamMembers }
        .map { it.toPlayerDetail()}

    fun getNonBiddingTeamPlayers(): List<PlayerDetails> = participants
        .filter { it.userId !in bidderTeamMembers }
        .map { it.toPlayerDetail() }

    fun getUsernameFromId(userId: String): String =
        participants.find { it.userId == userId }?.username ?: "Unknown"

    private fun User.toPlayerDetail() = PlayerDetails(
        name = username,
        score = scores[userId] ?: 0,
        cards = winningCards[userId] ?: emptyList()
    )

    companion object {
        const val BIDDER_TEAM = "Bidder Team"
        const val NON_BIDDER_TEAM = "Non-Bidder Team"
    }
}
