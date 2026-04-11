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
        return thoroughShuffle(removeExtraCards(deck, playerCount))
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
}