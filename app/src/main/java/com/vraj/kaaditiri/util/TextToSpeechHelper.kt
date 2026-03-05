package com.vraj.kaaditiri.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

class TextToSpeechHelper(context: Context) : TextToSpeech.OnInitListener {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var tts: TextToSpeech? = TextToSpeech(context, this)
    private var isReady = false
    private val initListeners: MutableList<() -> Unit> = mutableListOf()

    init {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                abandonAudioFocus()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                abandonAudioFocus()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                abandonAudioFocus()
            }
        })
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS)
            return
        setLanguage("en")
        isReady = true
        initListeners.onEach { it.invoke() }
    }

    fun addInitListener(listener: () -> Unit) {
        initListeners.add(listener)
    }

    fun setLanguage(languageCode: String) {
        val locale = when (languageCode) {
            "gu" -> Locale("gu", "IN")
            "hi" -> Locale("hi", "IN")
            "en-GB" -> Locale.UK
            else -> Locale.US
        }
        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.US
        }
    }

    fun getVoices(languageCode: String, countryCode: String): List<Voice> = tts?.voices
        ?.filter { it.locale.language == languageCode }
        ?.filter { it.locale.country == countryCode }
        ?.sortedBy { it.name }
        ?: emptyList()

    fun setVoice(voice: Voice) {
        tts?.voice = voice
    }

    fun speak(text: String) {
        if (isReady.not() || text.isBlank())
            return
        requestAudioFocus()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "comms_message")
    }

    private fun requestAudioFocus() {
        val focusRequest =
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .build()
        audioManager.requestAudioFocus(focusRequest)
    }

    private fun abandonAudioFocus() {
        val focusRequest =
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).build()
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    fun release() {
        abandonAudioFocus()
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
