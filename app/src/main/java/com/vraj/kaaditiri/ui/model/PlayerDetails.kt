package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.domain.model.Card as GameCard

data class PlayerDetails(
    val name: String,
    val score: Int,
    val cards: List<GameCard>
)