package com.vraj.kaaditiri.data.models

import com.vraj.kaaditiri.data.DeckGenerator.NO_OF_PLAYERS_PER_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.CardSerializer
import java.time.LocalDateTime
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
    val currentCommunication: Communication? = null,
    val createdAt: String = LocalDateTime.now().toString()
) {
    val roomStateForJoinedRoom: String
        get() = when (state) {
            State.WAITING.name -> "Waiting for players"
            State.BIDDING.name -> "Bidding"
            State.VOTING.name -> "Voting"
            State.TRUMP_SELECTION.name -> "Trump Selection"
            State.PLAYING.name -> "Playing"
            State.RESULT.name -> "Results"
            else -> "Unknown"
        }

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
        val totalPlayers = participants.size
        val canHaveEvenTeamSize = totalPlayers % 2 == 0

        val deckCount = (totalPlayers + (NO_OF_PLAYERS_PER_DECK - 1)) / NO_OF_PLAYERS_PER_DECK
        val totalPointsInGame = deckCount * TOTAL_POINTS_IN_ONE_DECK
        val rawThreshold = (totalPointsInGame * 0.70)
        val bonusFriendThreshold = (ceil(rawThreshold / 5.0) * 5).toInt()

        val bidderTeamSize = if (canHaveEvenTeamSize) totalPlayers / 2
        else ceil(totalPlayers / 3.0).toInt()
        val bonusFriends = if (canHaveEvenTeamSize) 0
        else if (currentBid >= bonusFriendThreshold) 1 else 0

        val baseFriends = (bidderTeamSize - 1).coerceAtLeast(0)
        val friendsCount =
            (baseFriends + bonusFriends).coerceAtMost(ceil(totalPlayers / 2.0).toInt() - 1)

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
            currentCommunication = currentCommunication,
            baseFriends = baseFriends,
            bonusFriendThreshold = bonusFriendThreshold,
            canHaveEvenTeamSize = canHaveEvenTeamSize,
            friendsCount = friendsCount
        )
    }
}
