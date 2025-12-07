package com.example.voicetotext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class VoiceToTextParserState(
    val spokenText: String = "",
    val isSpeaking: Boolean = false,
    val error: String? = null
)

class VoiceToTextParser(
    private val context: Context
) : RecognitionListener {

    private val _state = MutableStateFlow(VoiceToTextParserState())
    val state: StateFlow<VoiceToTextParserState> = _state.asStateFlow()

    private val _speechResults = MutableSharedFlow<String>()
    val speechResults: SharedFlow<String> = _speechResults.asSharedFlow()

    private var currentLanguageCode: String = "en-US"
    private var isContinuous: Boolean = true // Default to true based on user request

    private val recognizer: SpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

    init {
        recognizer.setRecognitionListener(this)
    }

    fun startListening(languageCode: String = "en-US") {
        currentLanguageCode = languageCode
        
        // Ensure running on Main Thread
        CoroutineScope(Dispatchers.Main).launch {
            _state.update { it.copy(isSpeaking = true, error = null) }

            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _state.update { it.copy(error = "Speech recognition is not available on this device", isSpeaking = false) }
                return@launch
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                if (languageCode != "auto") {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                }
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                // "Infinite" silence timeout to capture long pauses/music
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1000000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1000000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 5000L)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5) // Capture more hypotheses for varied sounds
            }

            try {
                recognizer.startListening(intent)
            } catch (e: Exception) {
                _state.update { it.copy(isSpeaking = false, error = "Start failed: ${e.message}") }
            }
        }
    }

    override fun onRmsChanged(rmsdB: Float) {
        // Optional: Expose RMS for visualization if needed
    }

    override fun onBufferReceived(buffer: ByteArray?) {}

    override fun onEndOfSpeech() {
        // Do not set isSpeaking to false here for continuous mode, wait for results or error
        if (!isContinuous) {
             _state.update { it.copy(isSpeaking = false) }
        }
    }

    override fun onError(error: Int) {
        if (error == SpeechRecognizer.ERROR_CLIENT) {
            return
        }
        val errorMessage = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No match found"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
            SpeechRecognizer.ERROR_SERVER -> "Server error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Error code: $error"
        }
        
        // Critical errors that should stop continuous mode or show UI feedback
        val isCritical = error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS || 
                         error == SpeechRecognizer.ERROR_CLIENT

        if (isCritical) {
             _state.update { it.copy(error = errorMessage, isSpeaking = false) }
             isContinuous = false
        } else {
            // Non-critical errors (No Match, Timeout, Busy, Network) - Restart if continuous
            if (isContinuous) {
                // Don't show error to user, just restart
                 CoroutineScope(Dispatchers.Main).launch {
                     _state.update { it.copy(isSpeaking = true) } // Keep UI in speaking state
                     try {
                        startListening(currentLanguageCode)
                     } catch (e: Exception) {
                         // If restart fails, then stop
                         _state.update { it.copy(isSpeaking = false) }
                     }
                 }
            } else {
                _state.update { it.copy(error = errorMessage, isSpeaking = false) }
            }
        }
    }

    fun stopListening() {
        isContinuous = false // Stop continuous loop
        CoroutineScope(Dispatchers.Main).launch {
            _state.update { it.copy(isSpeaking = false) }
            try {
                recognizer.stopListening()
            } catch (e: Exception) {
                // Ignore stop errors
            }
        }
    }

    fun destroy() {
        isContinuous = false
        try {
            recognizer.destroy()
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun reset() {
        stopListening()
        // Small delay to ensure clean state before potential restart
        CoroutineScope(Dispatchers.Main).launch {
             kotlinx.coroutines.delay(200)
             _state.update { it.copy(error = null, spokenText = "") }
        }
    }

    fun startContinuousListening(languageCode: String) {
        isContinuous = true
        startListening(languageCode)
    }

    override fun onReadyForSpeech(params: Bundle?) {
        _state.update { it.copy(error = null) }
    }

    override fun onBeginningOfSpeech() {
        _state.update { it.copy(isSpeaking = true) }
    }

    override fun onResults(results: Bundle?) {
        results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.getOrNull(0)?.let { text ->
            // Emit finalized result
            CoroutineScope(Dispatchers.Main).launch {
                _speechResults.emit(text)
            }
        }
        if (isContinuous) {
            startListening(currentLanguageCode)
        } else {
            _state.update { it.copy(isSpeaking = false) }
        }
    }

    override fun onPartialResults(partialResults: Bundle?) {
        partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.getOrNull(0)?.let { text ->
            if (text.isNotEmpty()) {
                _state.update { it.copy(spokenText = text) }
            }
        }
    }

    override fun onEvent(eventType: Int, params: Bundle?) {}
}
