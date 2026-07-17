package com.vraj.kaaditiri.util

import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import kotlin.math.ceil

object DeckGenerator {
    const val TOTAL_CARDS_IN_ONE_DECK = 52
    const val TOTAL_POINTS_IN_ONE_DECK = 250
    const val NO_OF_PLAYERS_PER_DECK = 4

    fun generateDeck(playerCount: Int): List<Card> {
        if (playerCount <= 0)
            return emptyList()

        val deckCount = (playerCount + (NO_OF_PLAYERS_PER_DECK - 1)) / NO_OF_PLAYERS_PER_DECK
        val deck = buildList {
            repeat(deckCount) {
                for (suit in Suit.entries) {
                    for (rank in Rank.entries) {
                        add(Card(suit, rank))
                    }
                }
            }
        }
        // Shuffle first, then remove extra, then thorough shuffle
        return thoroughShuffle(removeExtraCards(deck.shuffled(), playerCount))
    }

    fun getInitialBid(playerCount: Int): Int {
        val bidThreshold = if (playerCount % 2 == 0) 0.6 else 0.5
        val deckCount = (playerCount + (NO_OF_PLAYERS_PER_DECK - 1)) / NO_OF_PLAYERS_PER_DECK
        val initialBid = (deckCount * TOTAL_POINTS_IN_ONE_DECK) * bidThreshold
        return (ceil(initialBid / 5.0) * 5).toInt()
    }

    private fun thoroughShuffle(cards: List<Card>): List<Card> {
        var shuffled = cards.shuffled()
        repeat(3) {
            val cutPoint = (shuffled.size / 2 + (-5..5).random()).coerceIn(0, shuffled.size)
            val leftIterator = shuffled.subList(0, cutPoint).iterator()
            val rightIterator = shuffled.subList(cutPoint, shuffled.size).iterator()
            shuffled = buildList {
                while (leftIterator.hasNext() || rightIterator.hasNext()) {
                    if (leftIterator.hasNext())
                        add(leftIterator.next())
                    if (rightIterator.hasNext())
                        add(rightIterator.next())
                }
            }.shuffled()
        }
        return shuffled
    }

    private fun removeExtraCards(cards: List<Card>, playerCount: Int): List<Card> {
        val remainder = cards.size % playerCount
        if (remainder == 0)
            return cards
        return cards.sortedBy { it.rank.value }
            .subList(remainder, cards.size)
    }

    /**
     * Distributes cards using a "Batch Round-Robin" approach.
     * 1. Mid-level point cards (10s, Jacks, and Queens) are spread out evenly.
     * 2. The rest (Aces, Kings, 5s, Spades 3) are dealt in batches to allow bidding spikes.
     * 3. Guarantees every player receives exactly the same number of cards.
     */
    fun distributeCards(deck: List<Card>, participants: List<String>): Map<String, List<Card>> {
        val playerHands = participants.associateWith { mutableListOf<Card>() }
        val cardsPerPlayer = deck.size / participants.size

        // Separate point-baseline cards from the power/batch pool
        val (pointCards, remainingCards) = deck.shuffled().partition {
            it.rank == Rank.TEN || it.rank == Rank.JACK || it.rank == Rank.QUEEN
        }

        val pointPool = pointCards.shuffled().toMutableList()
        val remainingPool = remainingCards.shuffled().toMutableList()
        var playerIndex = 0

        // Phase 1: Distribute Point Cards 1-by-1
        while (pointPool.isNotEmpty()) {
            val player = participants[playerIndex % participants.size]
            playerHands[player]?.let { hand ->
                if (hand.size < cardsPerPlayer)
                    hand.add(pointPool.removeAt(0))
            }
            playerIndex++
            if (playerHands.values.all { it.size >= cardsPerPlayer }) break
        }

        // Phase 2: Distribute remaining cards in batches of 2
        // Shared playerIndex ensures the round-robin continues seamlessly
        while (remainingPool.isNotEmpty()) {
            val player = participants[playerIndex % participants.size]
            playerHands[player]?.let { hand ->
                repeat(2) {
                    if (remainingPool.isNotEmpty() && hand.size < cardsPerPlayer) {
                        hand.add(remainingPool.removeAt(0))
                    }
                }
            }

            playerIndex++
            if (playerHands.values.all { it.size >= cardsPerPlayer }) break
        }

        // Sort for UI and return
        return playerHands.mapValues { (_, hand) ->
            hand.sortedWith(compareBy({ it.suit }, { it.rank.value }))
        }
    }
}