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
        // Redesign palette: accent / highlight / success / danger / white.
        private val confettiColors = listOf(
            Color(0xFFFF6A1F), // KtAccent
            Color(0xFFFFD66B), // KtHighlight
            Color(0xFF5DD39E), // KtSuccess
            Color(0xFFF25C54), // KtDanger
            Color(0xFFFFFFFF)
        )
    }
}
