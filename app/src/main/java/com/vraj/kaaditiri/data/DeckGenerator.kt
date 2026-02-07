package com.vraj.kaaditiri.data

import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Rank
import com.vraj.kaaditiri.domain.model.Suit

object DeckGenerator {
    const val TOTAL_CARDS_IN_ONE_DECK = 52
    const val TOTAL_POINTS_IN_ONE_DECK = 250

    fun generateDeck(playerCount: Int): List<Card> {
        var deckCount = 1
        while (((deckCount * 52) / playerCount) < 13) {
            deckCount += 1
        }

        val deck = buildList {
            repeat(deckCount) {
                for (suit in Suit.entries) {
                    for (rank in Rank.entries) {
                        add(Card(suit, rank))
                    }
                }
            }
        }
        return removeExtraCards(deck, playerCount).shuffled().shuffled()
    }

    private fun removeExtraCards(cards: List<Card>, playerCount: Int): List<Card> {
        val remainder = cards.size % playerCount
        if (remainder == 0)
            return cards
        return cards.sortedBy { it.rank.value }
            .subList(remainder, cards.size)
    }
}