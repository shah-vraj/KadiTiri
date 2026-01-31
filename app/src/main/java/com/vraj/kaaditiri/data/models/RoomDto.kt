package com.vraj.kaaditiri.data.models

import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.CardSerializer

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
    val friendCards: List<String> = emptyList(), // Format: "SUIT:RANK:INSTANCE_INDEX" e.g. "SPADES:KING:1"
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
            roundWinner = roundWinner
        )
    }
}
