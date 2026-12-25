package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.Locale

/**
 * Android SpeechRecognizer helper with multilingual support (English, Hindi, Urdu)
 * and real-time RMS/amplitude feedback for the HUD visualizer.
 */
class SpeechRecognizerHelper(
    private val context: Context,
    private val onPartialResult: (String) -> Unit,
    private val onFinalResult: (String) -> Unit,
    private val onAmplitudeChanged: (Float) -> Unit,
    private val onListeningStateChanged: (Boolean) -> Unit,
    private val onError: (String) -> Unit,
    private val onNoiseFiltered: ((String) -> Unit)? = null
) {
    private val tag = "SpeechRecognizerHelper"
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private var selectedLanguageCode = "en"
    var isContinuousMode: Boolean = true
    private var peakRmsThisUtterance: Float = 0f
    private var restartRunnable: Runnable? = null

    // Background noise suppression settings (calibrated defaults)
    var isNoiseSuppressionEnabled: Boolean = true
    var noiseSuppressionLevel: Float = 0.72f // 0.1 to 1.0

    // Voice Isolation (Primary speaker focus / Near-field vocal gate)
    var isVoiceIsolationEnabled: Boolean = true
    var voiceIsolationLevel: Float = 0.65f // 0.2 to 1.0 (Balanced: ignores faint background hum, keeps real speech)

    private var lastPartialText: String = ""
    private var hasDeliveredCurrentUtterance = false
    private var suppressIdleStateDuringRetry = false
    private var endpointWatchdogRunnable: Runnable? = null
    private var forceFinalizeFallbackRunnable: Runnable? = null
    private var errorRetryCount = 0

    fun setLanguage(langCode: String) {
        selectedLanguageCode = langCode
    }

    fun setNoiseSuppression(enabled: Boolean, level: Float = noiseSuppressionLevel) {
        isNoiseSuppressionEnabled = enabled
        noiseSuppressionLevel = level.coerceIn(0.1f, 1.0f)
    }

    fun setVoiceIsolation(enabled: Boolean, level: Float = voiceIsolationLevel) {
        isVoiceIsolationEnabled = enabled
        voiceIsolationLevel = level.coerceIn(0.2f, 1.0f)
    }

    fun restartListeningWithDelay(delayMs: Long = 350L) {
        if (!isContinuousMode) return
        restartRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            if (isContinuousMode && !isListening) {
                startListening(isInternalRetry = true)
            }
        }
        restartRunnable = r
        mainHandler.postDelayed(r, delayMs)
    }

    fun startListening(isInternalRetry: Boolean = false) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { startListening(isInternalRetry) }
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service is not available on this device.")
            return
        }

        // Clean up any prior recognizer without flashing UI back to READY during retries
        suppressIdleStateDuringRetry = isInternalRetry || isContinuousMode
        stopInternal(notifyIdle = !isInternalRetry)

        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(createListener())
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)

                // Balanced silence thresholds so the user isn't cut off mid-sentence
                // while still finalizing cleanly in noisy rooms.
                val completeSilence = if (isNoiseSuppressionEnabled) 1500L else 2000L
                val possibleSilence = if (isNoiseSuppressionEnabled) 1200L else 1500L
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, completeSilence)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, possibleSilence)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1000L)

                // Note: Avoid undocumented EXTRA AUDIO_SOURCE here because it causes silent
                // ERROR_NO_MATCH/ERROR_AUDIO loops on emulators and many Android devices.
                // Hardware noise suppression is handled cleanly in AudioRecorder DSP.
                when (selectedLanguageCode.lowercase(Locale.ROOT)) {
                    "hi", "hindi" -> {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                    }
                    "ur", "urdu" -> {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
                    }
                    "pa", "punjabi" -> {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pa-IN")
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pa-IN")
                    }
                    else -> {
                        val defaultTag = Locale.getDefault().toLanguageTag()
                        val preferred = if (selectedLanguageCode.equals("auto", true) && defaultTag.isNotBlank()) {
                            defaultTag
                        } else {
                            "en-US"
                        }
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, preferred)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, preferred)
                    }
                }
            }

            hasDeliveredCurrentUtterance = false
            peakRmsThisUtterance = 0f
            lastPartialText = ""
            speechRecognizer?.startListening(intent)
            isListening = true
            suppressIdleStateDuringRetry = false
            onListeningStateChanged(true)
        } catch (e: Exception) {
            suppressIdleStateDuringRetry = false
            Log.e(tag, "Failed to start speech recognition: ${e.message}", e)
            onError("Recognition start error: ${e.message}")
            stopListening()
        }
    }

    fun stopListening() {
        restartRunnable?.let { mainHandler.removeCallbacks(it) }
        restartRunnable = null
        endpointWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        endpointWatchdogRunnable = null
        forceFinalizeFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        forceFinalizeFallbackRunnable = null
        suppressIdleStateDuringRetry = false

        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { stopListening() }
            return
        }

        stopInternal(notifyIdle = true)
    }

    private fun stopInternal(notifyIdle: Boolean) {
        isListening = false
        if (notifyIdle) {
            onListeningStateChanged(false)
        }
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.e(tag, "Error destroying speech recognizer: ${e.message}")
        } finally {
            speechRecognizer = null
            if (notifyIdle) {
                onAmplitudeChanged(0f)
            }
        }
    }

    fun isCurrentlyListening(): Boolean = isListening

    /**
     * Actively commands SpeechRecognizer to stop listening and finalize the utterance.
     * Prevents hanging forever when room background noise / TV is constantly playing.
     */
    private fun triggerSmartEndpoint() {
        if (!isListening || hasDeliveredCurrentUtterance) return
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.w(tag, "stopListening during smart endpointing: ${e.message}")
        }

        // Fallback safeguard: if OS recognizer hangs and doesn't fire onResults within 950ms:
        forceFinalizeFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        val textToDispatch = lastPartialText
        val r = Runnable {
            if (!hasDeliveredCurrentUtterance && textToDispatch.isNotBlank()) {
                Log.w(tag, "Fallback watchdog: finalizing with cached utterance '$textToDispatch'")
                lastPartialText = ""
                stopInternal(notifyIdle = !isContinuousMode)
                deliverRecognizedResult(textToDispatch)
            }
        }
        forceFinalizeFallbackRunnable = r
        mainHandler.postDelayed(r, 950L)
    }

    private fun deliverRecognizedResult(candidate: String) {
        if (hasDeliveredCurrentUtterance) return
        val cleanCandidate = candidate.trim()
        if (cleanCandidate.isBlank()) {
            if (isContinuousMode) restartListeningWithDelay(350L)
            return
        }

        // 1. Voice Isolation: Calibrated near-field energy gate.
        // Normal speech on phones/headsets/emulators typically peaks at 0.12..0.90 normalized RMS.
        // Only reject ultra-faint ambient hum (< ~0.09 at default 0.65 level) so real user speech is NEVER dropped.
        if (isVoiceIsolationEnabled) {
            val requiredSpeakerThreshold = 0.04f + (voiceIsolationLevel * 0.08f) // ~0.092 at 0.65
            if (peakRmsThisUtterance > 0f && peakRmsThisUtterance < requiredSpeakerThreshold) {
                Log.i(tag, "Voice Isolation Gate: Filtered faint noise '$cleanCandidate' (Peak RMS $peakRmsThisUtterance < $requiredSpeakerThreshold)")
                onNoiseFiltered?.invoke("Background noise filtered — speak clearly near the mic.")
                if (isContinuousMode) {
                    restartListeningWithDelay(350L)
                }
                return
            }

            // 2. Reject common single-syllable background noise hallucination tokens
            if (isNoiseHallucination(cleanCandidate)) {
                Log.d(tag, "Voice Isolation: Rejected noise artifact '$cleanCandidate'")
                if (isContinuousMode) {
                    restartListeningWithDelay(350L)
                }
                return
            }
        }

        hasDeliveredCurrentUtterance = true
        errorRetryCount = 0
        onFinalResult(cleanCandidate)
    }

    private fun isNoiseHallucination(text: String): Boolean {
        val clean = text.trim().lowercase(Locale.ROOT)
        if (clean.length == 1) return true
        val noiseWords = setOf(
            "uh", "um", "ah", "hmm", "huh", "shh", "oh", "mmm", "ha", "eh", "er",
            "اوہ", "اہ", "ہمم", "ہوں"
        )
        return clean in noiseWords
    }

    private fun createListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            isListening = true
            errorRetryCount = 0
            onListeningStateChanged(true)
        }

        override fun onBeginningOfSpeech() {
            isListening = true
            onListeningStateChanged(true)
        }

        override fun onRmsChanged(rmsdB: Float) {
            // Convert rmsdB (-2 to 10) to 0.0 .. 1.0 range
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            if (normalized > peakRmsThisUtterance) {
                peakRmsThisUtterance = normalized
            }
            onAmplitudeChanged(normalized)
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            if (!isContinuousMode) {
                onListeningStateChanged(false)
            }
        }

        override fun onError(error: Int) {
            endpointWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
            endpointWatchdogRunnable = null
            forceFinalizeFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
            forceFinalizeFallbackRunnable = null

            // Recover cached partial speech if recognizer timed out or returned NO_MATCH after hearing words!
            val cachedPartial = lastPartialText.trim()
            lastPartialText = ""
            if ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) &&
                cachedPartial.isNotBlank() && !hasDeliveredCurrentUtterance
            ) {
                Log.i(tag, "Recovering partial speech on transient error ($error): '$cachedPartial'")
                isListening = false
                deliverRecognizedResult(cachedPartial)
                return
            }

            isListening = false
            onAmplitudeChanged(0f)

            val isRecoverable = error == 11 ||
                error == SpeechRecognizer.ERROR_SERVER ||
                error == SpeechRecognizer.ERROR_NO_MATCH ||
                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                error == SpeechRecognizer.ERROR_CLIENT ||
                error == SpeechRecognizer.ERROR_AUDIO

            if (isRecoverable && isContinuousMode) {
                errorRetryCount++
                Log.d(tag, "Speech recognition transient condition ($error, retry #$errorRetryCount). Recovering seamlessly.")
                if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_AUDIO) {
                    try {
                        speechRecognizer?.cancel()
                        speechRecognizer?.destroy()
                    } catch (_: Exception) {
                    } finally {
                        speechRecognizer = null
                    }
                }
                // Keep UI cleanly in LISTENING during normal continuous listening retries (no green/blue flashing!)
                val retryDelay = when {
                    error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> 650L
                    errorRetryCount >= 4 -> 1200L
                    else -> 450L
                }
                restartListeningWithDelay(retryDelay)
                return
            }

            onListeningStateChanged(false)
            val errorMsg = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                SpeechRecognizer.ERROR_NETWORK -> "Network error during speech recognition"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer is busy"
                SpeechRecognizer.ERROR_SERVER -> "Server error"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                else -> "Recognition error ($error)"
            }
            Log.w(tag, "Speech recognition error: $errorMsg ($error)")
            if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                onError(errorMsg)
            }
        }

        override fun onResults(results: Bundle?) {
            endpointWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
            endpointWatchdogRunnable = null
            forceFinalizeFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
            forceFinalizeFallbackRunnable = null

            isListening = false
            onAmplitudeChanged(0f)

            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val candidate = matches?.firstOrNull()?.trim().orEmpty().ifBlank { lastPartialText.trim() }
            lastPartialText = ""

            if (candidate.isNotBlank()) {
                onListeningStateChanged(false)
                deliverRecognizedResult(candidate)
            } else if (isContinuousMode) {
                restartListeningWithDelay(350L)
            } else {
                onListeningStateChanged(false)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val partialText = matches?.firstOrNull()?.trim()
            if (!partialText.isNullOrBlank()) {
                lastPartialText = partialText
                onPartialResult(partialText)

                // Smart endpoint watchdog: finalize after a natural pause post-speech
                endpointWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
                val silenceEndpointDelay = if (isNoiseSuppressionEnabled) {
                    (1350L - (noiseSuppressionLevel * 350L)).toLong().coerceIn(950L, 1400L)
                } else {
                    1600L
                }
                val r = Runnable {
                    if (isListening && lastPartialText.isNotBlank() && !hasDeliveredCurrentUtterance) {
                        Log.d(tag, "Smart endpoint timer triggered (${silenceEndpointDelay}ms post-speech).")
                        triggerSmartEndpoint()
                    }
                }
                endpointWatchdogRunnable = r
                mainHandler.postDelayed(r, silenceEndpointDelay)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
