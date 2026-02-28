package com.vraj.kaaditiri.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlin.math.roundToInt

class TextToSpeechHelper(context: Context) : TextToSpeech.OnInitListener {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var tts: TextToSpeech? = TextToSpeech(context, this)
    private var isReady = false

    private var volumeWasAdjusted = false
    private var originalStreamVolume: Int = 0

    init {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                restoreOriginalVolume()
                abandonAudioFocus()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                restoreOriginalVolume()
                abandonAudioFocus()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                restoreOriginalVolume()
                abandonAudioFocus()
            }
        })
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS)
            return
        val result = tts?.setLanguage(Locale.US)
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            isReady = true
        }
    }

    fun speak(text: String) {
        if (isReady.not() || text.isBlank())
            return
        requestAudioFocus()
        adjustVolumeForSpeech()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "comms_message")
    }

    private fun adjustVolumeForSpeech() {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        originalStreamVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val loudEnoughVolume = (maxVolume * 0.7).roundToInt()
        if (originalStreamVolume < loudEnoughVolume) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, loudEnoughVolume, 0)
            volumeWasAdjusted = true
        } else {
            volumeWasAdjusted = false
        }
    }

    private fun restoreOriginalVolume() {
        if (volumeWasAdjusted.not())
            return
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, originalStreamVolume, 0)
        volumeWasAdjusted = false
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
        restoreOriginalVolume()
        abandonAudioFocus()
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
