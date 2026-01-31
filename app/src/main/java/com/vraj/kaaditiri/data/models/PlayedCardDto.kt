package com.vraj.kaaditiri.data.models

import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.util.CardSerializer

data class PlayedCardDto(
    val player: String = "",
    val card: String = "" // Serialized card
) {
    fun toPlayedCard(): Pair<String, Card> {
        return player to CardSerializer.fromJson(card)
    }
}