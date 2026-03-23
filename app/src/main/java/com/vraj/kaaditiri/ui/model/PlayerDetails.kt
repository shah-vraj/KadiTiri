package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.data.models.Card as GameCard

data class PlayerDetails(
    val user: User,
    val score: Int,
    val cards: List<GameCard>
)