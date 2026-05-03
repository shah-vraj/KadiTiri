package com.vraj.kaaditiri.ui.theme

import androidx.compose.ui.graphics.Color

// === Legacy tokens (still referenced by some screens; kept until migration completes) ===
val DarkBlue = Color(0xFF0A0A1A)
val Orange = Color(0xFFDD600B)
val LightGray = Color(0xFFF6F6F6)
val RegularBlue = Color(0xFF202244)
val Gold = Color(0xFFFFD700)
val TableBackgroundColor = Color(0xFF35654D)
val TableBorderColor = Color(0xFF1A3326)
val RedSuitColor = Color(0xFFE53935)

val LostRoomBackground = Color(0xFFFFCDD2)
val WonRoomBackground = Color(0xFFC8E6C9)

// === Redesign tokens (Kadi Tiri 2026) ===
// Surfaces / backgrounds — deep navy-black canvas with elevated layers
val KtBg = Color(0xFF0A0A14)            // --bg
val KtSurface = Color(0xFF16162A)       // --surface — cards, fields, sheets
val KtSurface2 = Color(0xFF1F1F38)      // --surface-2 — elevated, hover
val KtBorder = Color(0xFF2A2A45)        // --border — hairline dividers, field borders

// Brand / state
val KtAccent = Color(0xFFFF6A1F)        // --accent — primary brand orange
val KtAccentPressed = Color(0xFFE55A12) // --accent-pressed
val KtHighlight = Color(0xFFFFD66B)     // --highlight — "Your turn"
val KtSuccess = Color(0xFF5DD39E)       // --success — bidder team won
val KtDanger = Color(0xFFF25C54)        // --danger — lost team

// Foreground tokens — alpha-modulated white over dark canvas
val KtOnBg = Color(0xFFFFFFFF)                       // --on-bg
val KtOnBgMuted = Color(0xFFFFFFFF).copy(alpha = 0.6f)   // --on-bg-muted
val KtOnBgSubtle = Color(0xFFFFFFFF).copy(alpha = 0.4f)  // --on-bg-subtle

// Suits / cards / felt
val KtSuitRed = Color(0xFFE84545)       // --suit-red (♥ ♦)
val KtSuitBlack = Color(0xFF1A1A1A)     // --suit-black (♠ ♣) on white card face
val KtCardFace = Color(0xFFFFFFFF)      // --card-face
val KtFelt = Color(0xFF0F3D2E)          // --felt — game table

// Tinted card backgrounds for results screen (winner/loser variants)
val KtSuccessTint = Color(0xFF5DD39E).copy(alpha = 0.12f)
val KtDangerTint = Color(0xFFF25C54).copy(alpha = 0.10f)
