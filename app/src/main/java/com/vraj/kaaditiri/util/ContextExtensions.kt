package com.vraj.kaaditiri.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

fun Context.updateLocale(languageCode: String): Context {
    val locale = when (languageCode) {
        "gu" -> Locale("gu", "IN")
        "hi" -> Locale("hi", "IN")
        "en-GB" -> Locale.UK
        else -> Locale.US
    }
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}
