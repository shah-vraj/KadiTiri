package com.vraj.kaaditiri.ui.model.result

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class ConfettiParticle(
    val x: Float = Random.nextFloat(),
    val initialY: Float = Random.nextFloat() * -0.3f - 0.05f,
    val size: Float = Random.nextFloat() * 8f + 8f,
    val color: Color = confettiColors.random(),
    val speed: Float = Random.nextFloat() * 1f + 0.5f,
    val rotationSpeed: Float = Random.nextFloat() * 6f - 3f,
    val wobbleAmplitude: Float = Random.nextFloat() * 30f + 10f,
    val wobbleFrequency: Float = Random.nextFloat() * 0.04f + 0.02f,
    val isCircle: Boolean = Random.nextBoolean()
) {
    companion object {
        private val confettiColors = listOf(
            Color(0xFFDD600B),
            Color(0xFFFFD700),
            Color(0xFFE53935),
            Color(0xFF4CAF50),
            Color(0xFF2196F3),
            Color(0xFFFF9800),
            Color(0xFFE91E63)
        )
    }
}
