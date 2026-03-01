package com.vraj.kaaditiri.data.models

import androidx.compose.ui.graphics.Color
import com.vraj.kaaditiri.ui.theme.RedSuitColor

enum class Suit {
    HEARTS,
    DIAMONDS,
    CLUBS,
    SPADES;

    fun symbol(): String = when (this) {
        HEARTS -> "♥"
        DIAMONDS -> "♦"
        CLUBS -> "♣"
        SPADES -> "♠"
    }

    fun color(): Color = when(this) {
        HEARTS, DIAMONDS -> RedSuitColor
        CLUBS, SPADES -> Color.Companion.Black
    }
}