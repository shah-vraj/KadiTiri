package com.vraj.kaaditiri.data.models

import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.CardSerializer
import kotlin.math.ceil

data class RoomDto(
    val host: String = "",
    val participants: List<User> = emptyList(),
    val state: String = State.WAITING.name,
    val trumpSuit: String? = null,
    val turn: String? = null,
    val playingCards: Map<String, List<String>> = emptyMap(),
    val currentGame: List<PlayedCardDto> = emptyList(),
    val winningCards: Map<String, List<String>> = emptyMap(),
    val currentBid: Int = 0,
    val bidWinner: String? = null,
    val activeBidders: List<String> = emptyList(),
    val friendCards: List<String> = emptyList(),
    val friendCardOwners: Map<String, String> = emptyMap(),
    val friendCardPlayCount: Map<String, Int> = emptyMap(),
    val roundWinner: String? = null,
    val reshuffleVotes: Map<String, String> = emptyMap(),
    val createdAt: Long = System.currentTimeMillis()
) {
    enum class State {
        NOT_READY,
        WAITING,
        BIDDING,
        VOTING,
        TRUMP_SELECTION,
        PLAYING,
        RESULT
    }

    fun toUiState(roomCode: String): GameUiState {
        // Friend calculation logic
        val totalPlayers = participants.size
        val bidderTeamSize = ceil(totalPlayers / 3.0).toInt()
        val baseFriends = (bidderTeamSize - 1).coerceAtLeast(0)
        val deckCount = ((playingCards.values.flatten().size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1
        val totalPointsInGame = deckCount * TOTAL_POINTS_IN_ONE_DECK

        // Calculate the threshold at 70% of total points rounded up to the nearest multiple of 5.
        val rawThreshold = (totalPointsInGame * 0.70)
        val bonusFriendThreshold = (ceil(rawThreshold / 5.0) * 5).toInt()

        val bonusFriends = if (currentBid >= bonusFriendThreshold) 1 else 0
        val friendsCount = (baseFriends + bonusFriends).coerceAtMost(ceil(totalPlayers / 2.0).toInt() - 1)

        return GameUiState(
            roomCode = roomCode,
            host = host,
            participants = participants,
            state = state,
            trumpSuit = trumpSuit,
            turn = turn,
            playingCards = playingCards.mapValues { CardSerializer.fromJsonList(it.value) },
            currentGame = currentGame.map { it.card }.let { CardSerializer.fromJsonList(it) },
            currentGameWithPlayer = currentGame.map { it.toPlayedCard() },
            winningCards = winningCards.mapValues { CardSerializer.fromJsonList(it.value) },
            currentBid = currentBid,
            bidWinner = bidWinner,
            activeBidders = activeBidders,
            friendCards = friendCards,
            friendCardOwners = friendCardOwners,
            friendCardPlayCount = friendCardPlayCount,
            roundWinner = roundWinner,
            reshuffleVotes = reshuffleVotes,
            baseFriends = baseFriends,
            bonusFriendThreshold = bonusFriendThreshold,
            bonusFriends = bonusFriends,
            friendsCount = friendsCount
        )
    }

    fun getRoomStateForJoinedRoom(): String = when (state) {
        State.WAITING.name -> "Waiting for players"
        State.BIDDING.name -> "Bidding"
        State.VOTING.name -> "Voting"
        State.TRUMP_SELECTION.name -> "Trump Selection"
        State.PLAYING.name -> "Playing"
        State.RESULT.name -> "Results"
        else -> "Unknown"
    }
}
