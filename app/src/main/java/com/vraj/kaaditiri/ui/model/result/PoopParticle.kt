package com.vraj.kaaditiri.ui.model.result

import kotlin.random.Random

data class PoopParticle(
    val x: Float = Random.nextFloat(),
    val initialY: Float = Random.nextFloat() * -0.4f - 0.05f,
    val size: Float = Random.nextFloat() * 12f + 20f,
    val speed: Float = Random.nextFloat() * 0.6f + 0.6f,
    val rotationAngle: Float = Random.nextFloat() * 30f - 15f
)
