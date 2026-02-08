package com.vraj.kaaditiri.data.models

import com.vraj.kaaditiri.data.DeckGenerator
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.CardSerializer
import kotlin.math.floor

data class RoomDto(
    val host: String = "",
    val participants: List<String> = listOf(host),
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
    val createdAt: Long = System.currentTimeMillis()
) {
    enum class State {
        NOT_READY,
        WAITING,
        BIDDING,
        TRUMP_SELECTION,
        PLAYING,
        RESULT
    }

    fun toUiState(roomCode: String): GameUiState {
        // Friend calculation logic
        val totalPlayers = participants.size
        val baseFriends = floor(totalPlayers / 2.0).toInt() - 1
        val deckCount = ((playingCards.values.flatten().size - 1) /
                DeckGenerator.TOTAL_CARDS_IN_ONE_DECK) + 1
        val highBidThreshold = ((deckCount * DeckGenerator.TOTAL_POINTS_IN_ONE_DECK) * 0.70).toInt()
        val bonusFriends = if (currentBid >= highBidThreshold) 1 else 0
        val friendsCount = (baseFriends + bonusFriends).coerceAtMost(totalPlayers - 1)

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
            baseFriends = baseFriends,
            bonusFriendThreshold = highBidThreshold,
            bonusFriends = bonusFriends,
            friendsCount = friendsCount
        )
    }
}
