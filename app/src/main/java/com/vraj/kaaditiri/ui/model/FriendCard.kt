package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.game.toOrdinal

data class FriendCard(
    val suit: Suit,
    val rank: Rank,
    val instance: Int
) {

    override fun toString(): String {
        return "${suit.symbol()}${rank.shortName()} (${instance.toOrdinal()})"
    }
}