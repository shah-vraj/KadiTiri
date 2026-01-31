package com.vraj.kaaditiri.domain.model

data class Card(
    val suit: Suit,
    val rank: Rank
) {

    fun points(): Int = when {
        suit == Suit.SPADES && rank == Rank.THREE -> 30
        rank == Rank.FIVE -> 5
        rank in listOf(Rank.TEN, Rank.JACK, Rank.QUEEN, Rank.KING, Rank.ACE) -> 10
        else -> 0
    }

    override fun toString(): String = "${rank.name} of ${suit.name}"
}