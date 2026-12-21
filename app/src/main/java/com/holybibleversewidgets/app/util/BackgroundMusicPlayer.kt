package com.holybibleversewidgets.app.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import com.holybibleversewidgets.app.R

/**
 * Lightweight, zero-dependency looping background music player with full AudioFocus support.
 * Pauses automatically on phone calls, voice notes, other media playback, or app backgrounding.
 */
object BackgroundMusicPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var shouldPlay: Boolean = false

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pauseOnly()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                runCatching { mediaPlayer?.setVolume(0.12f, 0.12f) }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching {
                    mediaPlayer?.setVolume(0.38f, 0.38f)
                    if (shouldPlay && mediaPlayer?.isPlaying == false) {
                        mediaPlayer?.start()
                    }
                }
            }
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        shouldPlay = enabled
        if (enabled) {
            startIfNeeded(context)
        } else {
            pauseAndAbandonFocus()
        }
    }

    fun onAppForeground(context: Context) {
        if (shouldPlay) {
            startIfNeeded(context)
        }
    }

    fun onAppBackground() {
        pauseAndAbandonFocus()
    }

    fun release() {
        pauseAndAbandonFocus()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun startIfNeeded(context: Context) {
        runCatching {
            val appContext = context.applicationContext
            val manager = audioManager ?: (appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                .also { audioManager = it }

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }

            if (manager.requestAudioFocus(req) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                return
            }

            val player = mediaPlayer ?: MediaPlayer.create(appContext, R.raw.bg_peaceful_sanctuary)?.apply {
                setAudioAttributes(attrs)
                isLooping = true
                setVolume(0.38f, 0.38f)
            }.also { mediaPlayer = it }

            if (player != null && !player.isPlaying) {
                player.setVolume(0.38f, 0.38f)
                player.start()
            }
        }
    }

    private fun pauseOnly() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    private fun pauseAndAbandonFocus() {
        pauseOnly()
        runCatching {
            focusRequest?.let { req -> audioManager?.abandonAudioFocusRequest(req) }
        }
    }
}
