package com.vraj.kaaditiri.data.models

data class Communication(
    val senderId: String = "",
    val message: String = "",
    val voiceLanguage: String = "",
    val voiceName: String = "",
    val languageCode: String = "",
    val countryCode: String = ""
)
