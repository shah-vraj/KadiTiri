package com.vraj.kaaditiri.ui.model

data class TeamDetails(
    val name: String,
    val score: Int,
    val players: List<PlayerDetails>
)