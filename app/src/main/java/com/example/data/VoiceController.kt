package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.model.SathiLanguage
import com.example.model.SathiMood
import com.example.model.SathiVoiceProfile
import com.example.overlay.SathiScreenShareService
import com.example.overlay.SathiWakeWordService
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class VoiceEngineState(
    val listening: Boolean = false,
    val speaking: Boolean = false,
    val liveSessionActive: Boolean = false,
    val autoVoiceEnabled: Boolean = true,
    val muted: Boolean = false,
    val partialTranscript: String = "",
    val ttsReady: Boolean = false,
    val speechErrorMessage: String? = null,
    val micConflictDetected: Boolean = false
)

private data class PendingSpeakRequest(
    val text: String,
    val language: SathiLanguage,
    val voiceProfile: SathiVoiceProfile,
    val mood: SathiMood,
    val autoResumeLiveAfter: Boolean,
    val allowCustomVoice: Boolean = true
)

class VoiceController(
    context: Context,
    private val onFinalTranscript: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _state = MutableStateFlow(VoiceEngineState())
    val state: StateFlow<VoiceEngineState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsInitializing: Boolean = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeLanguage: SathiLanguage = SathiLanguage.BN
    private var preferOfflineRecognition: Boolean = false
    private var retriedOfflineAfterNetError: Boolean = false
    private var liveAutoListenAfterTts: Boolean = false
    private var consecutiveLiveSilenceCount: Int = 0
    private var busyRetryCount: Int = 0
    private var consecutiveAudioBusyCount: Int = 0
    private var listeningGeneration: Long = 0L
    private var pendingRetryRunnable: Runnable? = null
    private var readyWatchdogRunnable: Runnable? = null
    private var partialRescueRunnable: Runnable? = null
    private var maxListenWatchdogRunnable: Runnable? = null
    private var ttsSafetyWatchdogRunnable: Runnable? = null
    private var pendingSpeakRunnable: Runnable? = null
    private var lastPartialTranscript: String = ""
    private var pendingSpeakRequest: PendingSpeakRequest? = null
    private var activeUtteranceRequest: PendingSpeakRequest? = null
    private var activeUtteranceStartMs: Long = 0L
    private var activeUtteranceId: String? = null
    private var currentAudioFocusRequest: AudioFocusRequest? = null

    @Volatile
    private var startEndSoundsEnabled: Boolean = false

    @Volatile
    private var elevenLabsApiKey: String = ""

    @Volatile
    private var elevenLabsBackupApiKey: String = ""

    @Volatile
    private var elevenLabsVoiceId: String = ""

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    @Volatile
    private var activeElevenLabsJobId: String? = null

    private val elevenLabsExecutor = Executors.newSingleThreadExecutor()
    private val ttsHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(16, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    // Real-time barge-in voice activity monitor while TTS speaks
    private val bargeInMonitorRunning = AtomicBoolean(false)
    @Volatile
    private var bargeInThread: Thread? = null

    fun setElevenLabsApiKey(rawKey: String) {
        elevenLabsApiKey = SathiAiService.sanitizeElevenLabsKeyInput(rawKey)
    }

    fun setElevenLabsBackupApiKey(rawKey: String) {
        elevenLabsBackupApiKey = SathiAiService.sanitizeElevenLabsKeyInput(rawKey)
    }

    fun setElevenLabsVoiceId(rawVoiceId: String) {
        elevenLabsVoiceId = rawVoiceId.trim().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(48)
    }

    private val speechAudioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }

    init {
        initTts()
    }

    private fun initTts() {
        if (ttsInitializing) return
        ttsInitializing = true
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                ttsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    runCatching { tts?.setAudioAttributes(speechAudioAttributes) }
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            activeUtteranceStartMs = System.currentTimeMillis()
                            _state.value = _state.value.copy(speaking = true)
                            if (_state.value.liveSessionActive &&
                                _state.value.autoVoiceEnabled &&
                                !_state.value.muted &&
                                canSafelyRunBargeInMonitor()
                            ) {
                                startBargeInMonitor()
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != null && activeUtteranceId != null && utteranceId != activeUtteranceId) {
                                return
                            }
                            clearTtsSafetyWatchdog()
                            stopBargeInMonitor()
                            abandonTtsAudioFocus()
                            activeUtteranceRequest = null
                            activeUtteranceId = null
                            _state.value = _state.value.copy(speaking = false)
                            consecutiveLiveSilenceCount = 0
                            busyRetryCount = 0
                            scheduleAutoResumeAfterSpeech()
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            handleTtsUtteranceError(utteranceId)
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            handleTtsUtteranceError(utteranceId)
                        }
                    })
                    _state.value = _state.value.copy(ttsReady = true)
                    val queued = pendingSpeakRequest
                    if (queued != null) {
                        pendingSpeakRequest = null
                        speakInternal(queued)
                    }
                } else {
                    Log.w(TAG, "TextToSpeech initialization returned status=$status")
                    val queued = pendingSpeakRequest
                    pendingSpeakRequest = null
                    tts = null
                    _state.value = _state.value.copy(ttsReady = false, speaking = false)
                    if (queued?.autoResumeLiveAfter == true) {
                        liveAutoListenAfterTts = true
                        scheduleAutoResumeAfterSpeech()
                    }
                }
            }
        }.onFailure {
            ttsInitializing = false
            val queued = pendingSpeakRequest
            pendingSpeakRequest = null
            tts = null
            _state.value = _state.value.copy(ttsReady = false, speaking = false)
            if (queued?.autoResumeLiveAfter == true) {
                liveAutoListenAfterTts = true
                scheduleAutoResumeAfterSpeech()
            }
        }
    }

    private fun handleTtsUtteranceError(utteranceId: String?) {
        if (utteranceId != null && activeUtteranceId != null && utteranceId != activeUtteranceId) {
            return
        }
        clearTtsSafetyWatchdog()
        stopBargeInMonitor()
        val failedReq = activeUtteranceRequest
        val quickFail = (System.currentTimeMillis() - activeUtteranceStartMs) < 900L
        if (failedReq != null && failedReq.allowCustomVoice && quickFail) {
            // Selected voice object failed on device TTS engine — retry immediately with system default voice
            activeUtteranceRequest = null
            activeUtteranceId = null
            mainHandler.post {
                speakInternal(failedReq.copy(allowCustomVoice = false))
            }
            return
        }
        abandonTtsAudioFocus()
        activeUtteranceRequest = null
        activeUtteranceId = null
        _state.value = _state.value.copy(speaking = false)
        scheduleAutoResumeAfterSpeech()
    }

    private fun canSafelyRunBargeInMonitor(): Boolean {
        // Avoid opening concurrent AudioRecord during screen sharing/recording, background music/video playback,
        // or on devices lacking hardware AcousticEchoCanceler (where speaker audio cuts off Sathi's own TTS).
        if (SathiScreenShareService.isSharing.value) return false
        if (_state.value.micConflictDetected) return false
        if (audioManager?.isMusicActive == true) return false
        return runCatching { AcousticEchoCanceler.isAvailable() }.getOrDefault(false)
    }

    private fun requestTtsAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = currentAudioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(speechAudioAttributes)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener {}
                    .build()
                    .also { currentAudioFocusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonTtsAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                currentAudioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun clearPendingRetry() {
        pendingRetryRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRetryRunnable = null
    }

    private fun clearSpeechWatchdogs() {
        readyWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        readyWatchdogRunnable = null
        partialRescueRunnable?.let { mainHandler.removeCallbacks(it) }
        partialRescueRunnable = null
        maxListenWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        maxListenWatchdogRunnable = null
    }

    private fun clearTtsSafetyWatchdog() {
        ttsSafetyWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        ttsSafetyWatchdogRunnable = null
    }

    private fun scheduleRetry(delayMs: Long, action: () -> Unit) {
        clearPendingRetry()
        val runnable = Runnable {
            pendingRetryRunnable = null
            action()
        }
        pendingRetryRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun releaseRecognizerImmediately() {
        clearSpeechWatchdogs()
        val existing = speechRecognizer
        speechRecognizer = null
        if (existing != null) {
            runCatching { existing.cancel() }
            runCatching { existing.destroy() }
        }
    }

    private fun scheduleAutoResumeAfterSpeech() {
        if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && liveAutoListenAfterTts && !_state.value.muted) {
            liveAutoListenAfterTts = false
            scheduleRetry(450L) {
                if (_state.value.liveSessionActive &&
                    _state.value.autoVoiceEnabled &&
                    !_state.value.muted &&
                    !_state.value.listening &&
                    !_state.value.speaking
                ) {
                    startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                }
            }
        }
    }

    fun resumeLiveListeningIfActive(language: SathiLanguage = activeLanguage, preferOffline: Boolean = preferOfflineRecognition) {
        activeLanguage = language
        preferOfflineRecognition = preferOffline
        scheduleRetry(450L) {
            if (_state.value.liveSessionActive &&
                _state.value.autoVoiceEnabled &&
                !_state.value.muted &&
                !_state.value.listening &&
                !_state.value.speaking
            ) {
                startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
            }
        }
    }

    fun setAutoVoiceEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(autoVoiceEnabled = enabled)
        if (!enabled) {
            liveAutoListenAfterTts = false
            clearPendingRetry()
            stopBargeInMonitor()
            _state.value = _state.value.copy(liveSessionActive = false, micConflictDetected = false)
            if (!_state.value.listening && !_state.value.speaking) {
                SathiWakeWordService.setPausedForActiveVoice(appContext, false)
            }
        }
    }

    fun setStartEndSoundsEnabled(enabled: Boolean) {
        startEndSoundsEnabled = enabled
    }

    private fun playListeningCueSound(isStart: Boolean) {
        if (!startEndSoundsEnabled) return
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 42)
            val toneType = if (isStart) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK
            tone.startTone(toneType, 110)
            mainHandler.postDelayed({
                runCatching { tone.release() }
            }, 180L)
        }
    }

    fun startListeningAfterWake(language: SathiLanguage, preferOffline: Boolean = false) {
        activeLanguage = language
        preferOfflineRecognition = preferOffline
        consecutiveLiveSilenceCount = 0
        busyRetryCount = 0
        consecutiveAudioBusyCount = 0
        retriedOfflineAfterNetError = false
        _state.value = _state.value.copy(
            liveSessionActive = _state.value.autoVoiceEnabled,
            muted = false,
            speechErrorMessage = null,
            micConflictDetected = false
        )
        startListeningInternal(language, preferOffline || !isNetworkConnected())
    }

    fun startLiveSession(language: SathiLanguage, preferOffline: Boolean = false) {
        activeLanguage = language
        preferOfflineRecognition = preferOffline
        consecutiveLiveSilenceCount = 0
        busyRetryCount = 0
        consecutiveAudioBusyCount = 0
        retriedOfflineAfterNetError = false
        _state.value = _state.value.copy(
            liveSessionActive = _state.value.autoVoiceEnabled,
            muted = false,
            speechErrorMessage = null,
            micConflictDetected = false
        )
        startListeningInternal(language, preferOffline || !isNetworkConnected())
    }

    fun stopLiveSession() {
        listeningGeneration++
        liveAutoListenAfterTts = false
        consecutiveLiveSilenceCount = 0
        busyRetryCount = 0
        consecutiveAudioBusyCount = 0
        lastPartialTranscript = ""
        clearPendingRetry()
        clearSpeechWatchdogs()
        stopBargeInMonitor()
        _state.value = _state.value.copy(liveSessionActive = false, muted = false, micConflictDetected = false)
        stopListening()
        stopSpeaking()
        SathiWakeWordService.setPausedForActiveVoice(appContext, false)
    }

    fun toggleMute() {
        setMuted(!_state.value.muted)
    }

    fun setMuted(muted: Boolean) {
        _state.value = _state.value.copy(muted = muted, micConflictDetected = false)
        if (muted) {
            liveAutoListenAfterTts = false
            clearPendingRetry()
            clearSpeechWatchdogs()
            stopBargeInMonitor()
            stopListening()
            SathiWakeWordService.setPausedForActiveVoice(appContext, false)
        } else if (!_state.value.speaking && !_state.value.listening) {
            _state.value = _state.value.copy(liveSessionActive = _state.value.autoVoiceEnabled)
            startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
        }
    }

    fun setLiveSessionEnabled(enabled: Boolean) {
        if (!enabled) {
            liveAutoListenAfterTts = false
            clearPendingRetry()
            stopBargeInMonitor()
            SathiWakeWordService.setPausedForActiveVoice(appContext, false)
        }
        _state.value = _state.value.copy(liveSessionActive = enabled)
    }

    fun startListening(language: SathiLanguage, preferOffline: Boolean = false) {
        activeLanguage = language
        preferOfflineRecognition = preferOffline
        consecutiveLiveSilenceCount = 0
        busyRetryCount = 0
        consecutiveAudioBusyCount = 0
        retriedOfflineAfterNetError = false
        startListeningInternal(language, preferOffline || !isNetworkConnected())
    }

    /**
     * When the user taps the mic while already listening:
     * - If a partial transcript has already been captured, commit it immediately.
     * - If in Live mode and nothing was heard yet, refresh/restart the recognizer cleanly instead of turning off the mic.
     */
    fun commitPartialOrRestartListening(language: SathiLanguage, preferOffline: Boolean = false) {
        val rescued = lastPartialTranscript.trim()
        if (rescued.length >= 2) {
            listeningGeneration++
            lastPartialTranscript = ""
            clearPendingRetry()
            releaseRecognizerImmediately()
            _state.value = _state.value.copy(
                listening = false,
                partialTranscript = rescued,
                micConflictDetected = false
            )
            onFinalTranscript(rescued)
            return
        }
        if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled) {
            _state.value = _state.value.copy(muted = false, speechErrorMessage = null)
            startListeningInternal(language, preferOffline || !isNetworkConnected())
        } else {
            stopListening()
        }
    }

    private fun startListeningInternal(
        language: SathiLanguage,
        preferOffline: Boolean,
        forceOfflineOnce: Boolean = false
    ) {
        activeLanguage = language
        val useOffline = forceOfflineOnce || preferOffline || !isNetworkConnected()
        mainHandler.post {
            clearPendingRetry()
            clearSpeechWatchdogs()
            pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
            pendingSpeakRunnable = null
            val bargeInWasActive = bargeInThread?.isAlive == true
            val hadExistingRecognizer = speechRecognizer != null
            liveAutoListenAfterTts = false
            lastPartialTranscript = ""
            stopBargeInMonitor()
            stopSpeakingInternal()
            SathiWakeWordService.setPausedForActiveVoice(appContext, true)
            _state.value = _state.value.copy(speechErrorMessage = null, partialTranscript = "")

            if (hadExistingRecognizer) {
                releaseRecognizerImmediately()
            }

            if (bargeInWasActive || hadExistingRecognizer) {
                // Give AudioRecord / SpeechRecognizer HAL ~150ms to finish releasing MIC cleanly
                scheduleRetry(150L) {
                    if (!_state.value.muted && !_state.value.speaking) {
                        startListeningInternal(language, preferOffline, forceOfflineOnce)
                    }
                }
                return@post
            }

            val myGen = ++listeningGeneration

            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                _state.value = _state.value.copy(
                    listening = false,
                    liveSessionActive = false,
                    speechErrorMessage = if (language == SathiLanguage.BN) {
                        "এই ডিভাইসে ভয়েস রেকগনিশন পাওয়া যায়নি। নিচে লিখে কথা বলতে পারেন।"
                    } else {
                        "Speech recognition is not available on this device. You can type below."
                    }
                )
                return@post
            }

            try {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            if (myGen != listeningGeneration) return
                            readyWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
                            readyWatchdogRunnable = null
                            busyRetryCount = 0
                            consecutiveAudioBusyCount = 0
                            _state.value = _state.value.copy(
                                listening = true,
                                speechErrorMessage = null,
                                micConflictDetected = false
                            )
                            playListeningCueSound(isStart = true)
                            armMaxListenWatchdog(myGen)
                        }

                        override fun onBeginningOfSpeech() {
                            if (myGen != listeningGeneration) return
                            consecutiveLiveSilenceCount = 0
                            consecutiveAudioBusyCount = 0
                            armMaxListenWatchdog(myGen)
                        }

                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            if (myGen != listeningGeneration) return
                            _state.value = _state.value.copy(listening = false)
                            playListeningCueSound(isStart = false)
                        }

                        override fun onError(error: Int) {
                            if (myGen != listeningGeneration) return
                            clearSpeechWatchdogs()
                            releaseRecognizerImmediately()
                            val rescued = lastPartialTranscript.trim()
                            lastPartialTranscript = ""
                            val isTimeoutOrNoMatch = error == SpeechRecognizer.ERROR_NO_MATCH ||
                                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT

                            if ((isTimeoutOrNoMatch || error == SpeechRecognizer.ERROR_CLIENT) && rescued.length >= 2) {
                                consecutiveLiveSilenceCount = 0
                                busyRetryCount = 0
                                consecutiveAudioBusyCount = 0
                                _state.value = _state.value.copy(
                                    listening = false,
                                    partialTranscript = rescued,
                                    micConflictDetected = false
                                )
                                onFinalTranscript(rescued)
                                return
                            }

                            // Automatic single fallback retry with EXTRA_PREFER_OFFLINE when network speech fails
                            val isNetworkErr = error == SpeechRecognizer.ERROR_NETWORK ||
                                error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                            if (isNetworkErr && !retriedOfflineAfterNetError) {
                                retriedOfflineAfterNetError = true
                                scheduleRetry(260L) {
                                    if (!_state.value.muted && !_state.value.speaking) {
                                        startListeningInternal(activeLanguage, preferOfflineRecognition, forceOfflineOnce = true)
                                    }
                                }
                                return
                            }

                            val isAudioOrBusy = error == SpeechRecognizer.ERROR_AUDIO ||
                                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                            if (isAudioOrBusy) {
                                consecutiveAudioBusyCount++
                            } else if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                                consecutiveAudioBusyCount = 0
                            }

                            val micConflict = consecutiveAudioBusyCount >= 2

                            // Recover seamlessly when recognizer is busy or Screen Recorder holds mic
                            if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY &&
                                _state.value.liveSessionActive &&
                                _state.value.autoVoiceEnabled &&
                                !_state.value.muted
                            ) {
                                busyRetryCount++
                                _state.value = _state.value.copy(
                                    listening = false,
                                    speechErrorMessage = null,
                                    micConflictDetected = micConflict
                                )
                                val retryDelay = when {
                                    busyRetryCount <= 3 -> 550L
                                    busyRetryCount <= 8 -> 1000L
                                    else -> 1500L
                                }
                                scheduleRetry(retryDelay) {
                                    if (_state.value.liveSessionActive && !_state.value.muted && !_state.value.speaking) {
                                        startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                                    }
                                }
                                return
                            }

                            // Keep hands-free live session alive across silence, audio focus glitches, Screen Recorder mic conflicts, and Android 12-14 transient errors (10..15)
                            val isRecoverableLiveError = isTimeoutOrNoMatch ||
                                error == SpeechRecognizer.ERROR_CLIENT ||
                                error == SpeechRecognizer.ERROR_AUDIO ||
                                error == SpeechRecognizer.ERROR_SERVER ||
                                error == SpeechRecognizer.ERROR_NETWORK ||
                                error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT ||
                                error in 10..15
                            if (_state.value.liveSessionActive &&
                                _state.value.autoVoiceEnabled &&
                                !_state.value.muted &&
                                isRecoverableLiveError
                            ) {
                                consecutiveLiveSilenceCount++
                                // If offline attempt failed with language unavailable while online, try online on next cycle
                                val retryOffline = if (error in 12..13 && isNetworkConnected()) {
                                    false
                                } else {
                                    preferOfflineRecognition || !isNetworkConnected()
                                }
                                _state.value = _state.value.copy(
                                    listening = false,
                                    speechErrorMessage = null,
                                    micConflictDetected = micConflict
                                )
                                val delayMs = when {
                                    error == SpeechRecognizer.ERROR_AUDIO -> if (micConflict) 1300L else 650L
                                    error in 10..15 -> 900L
                                    consecutiveLiveSilenceCount < 10 -> 360L
                                    else -> 700L
                                }
                                scheduleRetry(delayMs) {
                                    if (_state.value.liveSessionActive &&
                                        _state.value.autoVoiceEnabled &&
                                        !_state.value.muted &&
                                        !_state.value.speaking &&
                                        !_state.value.listening
                                    ) {
                                        startListeningInternal(activeLanguage, retryOffline)
                                    }
                                }
                                return
                            }

                            if (_state.value.muted) {
                                _state.value = _state.value.copy(listening = false, speechErrorMessage = null)
                                return
                            }

                            val msg = mapSpeechError(error, activeLanguage)
                            _state.value = _state.value.copy(
                                listening = false,
                                liveSessionActive = false,
                                speechErrorMessage = msg,
                                micConflictDetected = error == SpeechRecognizer.ERROR_AUDIO || error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                            )
                            SathiWakeWordService.setPausedForActiveVoice(appContext, false)
                        }

                        override fun onResults(results: Bundle?) {
                            if (myGen != listeningGeneration) return
                            clearSpeechWatchdogs()
                            releaseRecognizerImmediately()
                            consecutiveLiveSilenceCount = 0
                            busyRetryCount = 0
                            consecutiveAudioBusyCount = 0
                            retriedOfflineAfterNetError = false
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val spoken = matches?.firstOrNull()?.trim().orEmpty()
                                .ifBlank { lastPartialTranscript.trim() }
                            lastPartialTranscript = ""
                            _state.value = _state.value.copy(
                                listening = false,
                                partialTranscript = spoken,
                                micConflictDetected = false
                            )
                            if (spoken.isNotEmpty()) {
                                onFinalTranscript(spoken)
                            } else if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                                scheduleRetry(360L) {
                                    if (_state.value.liveSessionActive && !_state.value.muted && !_state.value.speaking) {
                                        startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                                    }
                                }
                            } else {
                                SathiWakeWordService.setPausedForActiveVoice(appContext, false)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            if (myGen != listeningGeneration) return
                            val partial = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (partial.isNotBlank()) {
                                consecutiveAudioBusyCount = 0
                                lastPartialTranscript = partial
                                _state.value = _state.value.copy(
                                    partialTranscript = partial,
                                    micConflictDetected = false
                                )
                                // Rescue partial if continuous background video/noise delays Google Speech's silence commit
                                armPartialRescueWatchdog(myGen)
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }

                val localeTag = if (language == SathiLanguage.BN) "bn-BD" else "en-US"
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1300L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 950L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 280L)
                    if (useOffline) {
                        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    }
                }
                speechRecognizer?.startListening(intent)
                _state.value = _state.value.copy(listening = true)
                armReadyWatchdog(myGen)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start listening", e)
                releaseRecognizerImmediately()
                if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                    _state.value = _state.value.copy(listening = false, micConflictDetected = true)
                    scheduleRetry(1100L) {
                        if (_state.value.liveSessionActive && !_state.value.muted && !_state.value.speaking) {
                            startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                        }
                    }
                } else {
                    _state.value = _state.value.copy(
                        listening = false,
                        liveSessionActive = false,
                        speechErrorMessage = if (language == SathiLanguage.BN) {
                            "মাইক্রোফোন চালু করতে সমস্যা হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                        } else {
                            "Could not start microphone. Please try again."
                        }
                    )
                    SathiWakeWordService.setPausedForActiveVoice(appContext, false)
                }
            }
        }
    }

    private fun armReadyWatchdog(gen: Long) {
        readyWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            if (gen != listeningGeneration) return@Runnable
            if (!_state.value.listening || _state.value.muted || _state.value.speaking) return@Runnable
            // Recognizer never fired onReadyForSpeech within 2.8s (often Screen Recorder mic contention)
            consecutiveAudioBusyCount++
            releaseRecognizerImmediately()
            val micConflict = consecutiveAudioBusyCount >= 2
            _state.value = _state.value.copy(
                listening = false,
                micConflictDetected = micConflict
            )
            if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                scheduleRetry(if (micConflict) 1100L else 550L) {
                    if (_state.value.liveSessionActive && !_state.value.muted && !_state.value.speaking) {
                        startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                    }
                }
            }
        }
        readyWatchdogRunnable = r
        mainHandler.postDelayed(r, 2800L)
    }

    private fun armPartialRescueWatchdog(gen: Long) {
        partialRescueRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            if (gen != listeningGeneration) return@Runnable
            val rescued = lastPartialTranscript.trim()
            if (rescued.length >= 2) {
                listeningGeneration++
                lastPartialTranscript = ""
                clearSpeechWatchdogs()
                releaseRecognizerImmediately()
                _state.value = _state.value.copy(
                    listening = false,
                    partialTranscript = rescued,
                    micConflictDetected = false
                )
                onFinalTranscript(rescued)
            }
        }
        partialRescueRunnable = r
        mainHandler.postDelayed(r, 2400L)
    }

    private fun armMaxListenWatchdog(gen: Long) {
        maxListenWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            if (gen != listeningGeneration) return@Runnable
            val rescued = lastPartialTranscript.trim()
            lastPartialTranscript = ""
            clearSpeechWatchdogs()
            releaseRecognizerImmediately()
            _state.value = _state.value.copy(listening = false)
            if (rescued.length >= 2) {
                listeningGeneration++
                _state.value = _state.value.copy(partialTranscript = rescued, micConflictDetected = false)
                onFinalTranscript(rescued)
            } else if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted && !_state.value.speaking) {
                // Recycle silent/stalled SpeechRecognizer cleanly so it never stays frozen
                scheduleRetry(300L) {
                    if (_state.value.liveSessionActive && !_state.value.muted && !_state.value.speaking) {
                        startListeningInternal(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                    }
                }
            }
        }
        maxListenWatchdogRunnable = r
        mainHandler.postDelayed(r, 11000L)
    }

    /**
     * Monitors microphone input via AcousticEchoCanceler while Sathi is speaking.
     * Only active when hardware AEC is present and no background media/screen-share is holding audio,
     * preventing Sathi's own TTS speaker output from prematurely killing playback.
     */
    private fun startBargeInMonitor() {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        if (!canSafelyRunBargeInMonitor()) return
        if (!bargeInMonitorRunning.compareAndSet(false, true)) return

        val thread = Thread {
            var recorder: AudioRecord? = null
            var aec: AcousticEchoCanceler? = null
            var ns: NoiseSuppressor? = null
            try {
                val sampleRate = 16000
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) return@Thread

                val frameSize = 1280 // 80ms @ 16kHz mono
                val bufferSize = maxOf(minBuf * 2, frameSize * 4)
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) return@Thread

                if (AcousticEchoCanceler.isAvailable()) {
                    aec = runCatching {
                        AcousticEchoCanceler.create(recorder.audioSessionId)?.apply { enabled = true }
                    }.getOrNull()
                }
                if (NoiseSuppressor.isAvailable()) {
                    ns = runCatching {
                        NoiseSuppressor.create(recorder.audioSessionId)?.apply { enabled = true }
                    }.getOrNull()
                }

                recorder.startRecording()
                val pcm = ShortArray(frameSize)
                val startMs = System.currentTimeMillis()
                var baselineRms = 1400.0
                val calibrationSamples = mutableListOf<Double>()
                val recentWindows = ArrayDeque<Double>()

                while (bargeInMonitorRunning.get() &&
                    _state.value.speaking &&
                    _state.value.liveSessionActive &&
                    _state.value.autoVoiceEnabled &&
                    !_state.value.muted
                ) {
                    val read = recorder.read(pcm, 0, pcm.size)
                    if (read <= 0) {
                        Thread.sleep(40L)
                        continue
                    }

                    var sumSq = 0.0
                    for (i in 0 until read) {
                        val s = pcm[i].toDouble()
                        sumSq += s * s
                    }
                    val rms = sqrt(sumSq / read)
                    val elapsed = System.currentTimeMillis() - startMs

                    // Allow 1100ms TTS ramp-up calibration window so Bengali TTS startup audio doesn't trigger self-barge-in
                    if (elapsed < 1100L) {
                        calibrationSamples.add(rms)
                        if (calibrationSamples.isNotEmpty()) {
                            baselineRms = (calibrationSamples.average() * 1.25).coerceIn(900.0, 5600.0)
                        }
                        continue
                    }

                    if (recentWindows.size >= 3) {
                        recentWindows.removeFirst()
                    }
                    recentWindows.addLast(rms)

                    if (shouldTriggerVoiceBargeIn(recentWindows.toList(), baselineRms)) {
                        bargeInMonitorRunning.set(false)
                        mainHandler.post {
                            if (_state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                                interruptAndListen(activeLanguage, preferOfflineRecognition || !isNetworkConnected())
                            }
                        }
                        break
                    } else if (rms < baselineRms * 1.35) {
                        baselineRms = (baselineRms * 0.90 + rms * 0.10).coerceIn(900.0, 5600.0)
                    }
                }
            } catch (_: Throwable) {
                // Non-fatal on emulators/environments without physical mic HAL
            } finally {
                bargeInMonitorRunning.set(false)
                runCatching { aec?.release() }
                runCatching { ns?.release() }
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
            }
        }.apply {
            name = "SathiBargeInMonitor"
            isDaemon = true
        }
        bargeInThread = thread
        thread.start()
    }

    private fun stopBargeInMonitor() {
        bargeInMonitorRunning.set(false)
        bargeInThread = null
    }

    fun stopListening() {
        listeningGeneration++
        clearPendingRetry()
        clearSpeechWatchdogs()
        mainHandler.post {
            val wasListening = _state.value.listening
            releaseRecognizerImmediately()
            _state.value = _state.value.copy(listening = false)
            if (wasListening) {
                playListeningCueSound(isStart = false)
            }
            if (!_state.value.liveSessionActive && !_state.value.speaking) {
                SathiWakeWordService.setPausedForActiveVoice(appContext, false)
            }
        }
    }

    fun interruptAndListen(language: SathiLanguage, preferOffline: Boolean = false) {
        stopBargeInMonitor()
        stopSpeaking()
        consecutiveLiveSilenceCount = 0
        busyRetryCount = 0
        _state.value = _state.value.copy(
            liveSessionActive = _state.value.autoVoiceEnabled,
            muted = false,
            speechErrorMessage = null
        )
        startListening(language, preferOffline)
    }

    fun speak(
        text: String,
        language: SathiLanguage,
        voiceProfile: SathiVoiceProfile,
        mood: SathiMood,
        autoResumeLiveAfter: Boolean = _state.value.liveSessionActive && _state.value.autoVoiceEnabled
    ) {
        val cleanText = text.trim()
        val sanitized = sanitizeForSpeech(cleanText)
        if (sanitized.isEmpty()) {
            if (autoResumeLiveAfter && _state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                liveAutoListenAfterTts = true
                scheduleAutoResumeAfterSpeech()
            }
            return
        }
        val req = PendingSpeakRequest(
            text = sanitized,
            language = language,
            voiceProfile = voiceProfile,
            mood = mood,
            autoResumeLiveAfter = autoResumeLiveAfter,
            allowCustomVoice = true
        )
        val useElevenLabs = (elevenLabsApiKey.isNotBlank() || elevenLabsBackupApiKey.isNotBlank()) && isNetworkConnected()
        val engine = tts
        if (!useElevenLabs && (engine == null || !_state.value.ttsReady)) {
            pendingSpeakRequest = req
            if (engine == null) {
                initTts()
            }
            mainHandler.postDelayed({
                if (pendingSpeakRequest === req && !_state.value.ttsReady) {
                    pendingSpeakRequest = null
                    if (req.autoResumeLiveAfter && _state.value.liveSessionActive && _state.value.autoVoiceEnabled && !_state.value.muted) {
                        liveAutoListenAfterTts = true
                        scheduleAutoResumeAfterSpeech()
                    }
                }
            }, 2200L)
            return
        }

        mainHandler.post {
            pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
            pendingSpeakRunnable = null
            val needsMicReleaseDelay = speechRecognizer != null || _state.value.listening
            if (needsMicReleaseDelay) {
                listeningGeneration++
                releaseRecognizerImmediately()
                _state.value = _state.value.copy(listening = false)
                val r = Runnable {
                    pendingSpeakRunnable = null
                    speakInternal(req)
                }
                pendingSpeakRunnable = r
                mainHandler.postDelayed(r, 140L)
            } else {
                speakInternal(req)
            }
        }
    }

    private fun speakInternal(req: PendingSpeakRequest) {
        val keys = listOf(elevenLabsApiKey, elevenLabsBackupApiKey)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        if (keys.isNotEmpty() && isNetworkConnected()) {
            speakWithElevenLabsAsync(req, keys)
            return
        }
        speakWithAndroidTts(req)
    }

    private fun speakWithElevenLabsAsync(req: PendingSpeakRequest, apiKeys: List<String>) {
        clearTtsSafetyWatchdog()
        stopMediaPlayerOnly()
        liveAutoListenAfterTts = req.autoResumeLiveAfter && _state.value.liveSessionActive && _state.value.autoVoiceEnabled
        val jobId = UUID.randomUUID().toString()
        activeElevenLabsJobId = jobId
        activeUtteranceId = jobId
        activeUtteranceRequest = req
        activeUtteranceStartMs = System.currentTimeMillis()
        _state.value = _state.value.copy(speaking = true)

        val defaultVoiceId = if (req.voiceProfile == SathiVoiceProfile.FEMALE) {
            "EXAVITQu4vr4xnSDxMaL" // Sarah — natural expressive female voice
        } else {
            "pNInz6obpgDQGcFmaJgB" // Adam — warm clear male voice
        }
        val customVoice = elevenLabsVoiceId.takeIf { it.length >= 10 }
        val voiceCandidates = listOfNotNull(customVoice, defaultVoiceId).distinct()

        elevenLabsExecutor.execute {
            try {
                if (activeElevenLabsJobId != jobId) return@execute
                val payload = JSONObject().apply {
                    put("text", req.text.take(1600))
                    put("model_id", "eleven_multilingual_v2")
                    put(
                        "voice_settings",
                        JSONObject().apply {
                            put("stability", 0.5)
                            put("similarity_boost", 0.75)
                        }
                    )
                }.toString()

                var audioBytes: ByteArray? = null
                keyLoop@ for (apiKey in apiKeys) {
                    if (activeElevenLabsJobId != jobId) return@execute
                    for (voiceId in voiceCandidates) {
                        val httpReq = Request.Builder()
                            .url("https://api.elevenlabs.io/v1/text-to-speech/$voiceId")
                            .addHeader("xi-api-key", apiKey)
                            .addHeader("Accept", "audio/mpeg")
                            .post(payload.toRequestBody("application/json".toMediaType()))
                            .build()
                        val outcome = runCatching {
                            ttsHttpClient.newCall(httpReq).execute().use { resp ->
                                if (resp.isSuccessful) {
                                    resp.code to resp.body?.bytes()
                                } else {
                                    resp.code to null
                                }
                            }
                        }.getOrNull()
                        val bytes = outcome?.second
                        if (bytes != null && bytes.size >= 256) {
                            audioBytes = bytes
                            break@keyLoop
                        }
                        val code = outcome?.first ?: 0
                        // If key itself is unauthorized/exhausted (401/402/403/429), immediately fail over to next key
                        if (code in setOf(401, 402, 403, 429)) {
                            break
                        }
                        // If custom voice returned 400/404, try default voiceId on the same key
                    }
                }
                if (activeElevenLabsJobId != jobId) return@execute

                if (audioBytes == null || audioBytes.size < 256) {
                    mainHandler.post {
                        if (activeElevenLabsJobId == jobId) {
                            activeElevenLabsJobId = null
                            speakWithAndroidTts(req)
                        }
                    }
                    return@execute
                }

                val outFile = File(appContext.cacheDir, "sathi_el_tts_$jobId.mp3")
                outFile.writeBytes(audioBytes)
                mainHandler.post {
                    if (activeElevenLabsJobId != jobId) {
                        runCatching { outFile.delete() }
                        return@post
                    }
                    try {
                        requestTtsAudioFocus()
                        val mp = MediaPlayer().apply {
                            setAudioAttributes(speechAudioAttributes)
                            setDataSource(outFile.absolutePath)
                            setOnCompletionListener {
                                runCatching { outFile.delete() }
                                if (activeElevenLabsJobId == jobId) {
                                    activeElevenLabsJobId = null
                                    stopMediaPlayerOnly()
                                    stopBargeInMonitor()
                                    clearTtsSafetyWatchdog()
                                    abandonTtsAudioFocus()
                                    activeUtteranceId = null
                                    activeUtteranceRequest = null
                                    _state.value = _state.value.copy(speaking = false)
                                    scheduleAutoResumeAfterSpeech()
                                }
                            }
                            setOnErrorListener { _, _, _ ->
                                runCatching { outFile.delete() }
                                if (activeElevenLabsJobId == jobId) {
                                    activeElevenLabsJobId = null
                                    stopMediaPlayerOnly()
                                    speakWithAndroidTts(req)
                                }
                                true
                            }
                            prepare()
                            start()
                        }
                        mediaPlayer = mp
                        startBargeInMonitor()
                        val timeoutMs = (req.text.length * 140L).coerceIn(8000L, 50000L)
                        val watchdog = Runnable {
                            if (activeElevenLabsJobId == jobId && _state.value.speaking) {
                                activeElevenLabsJobId = null
                                stopMediaPlayerOnly()
                                stopBargeInMonitor()
                                abandonTtsAudioFocus()
                                activeUtteranceId = null
                                activeUtteranceRequest = null
                                _state.value = _state.value.copy(speaking = false)
                                scheduleAutoResumeAfterSpeech()
                            }
                        }
                        ttsSafetyWatchdogRunnable = watchdog
                        mainHandler.postDelayed(watchdog, timeoutMs)
                    } catch (_: Exception) {
                        runCatching { outFile.delete() }
                        if (activeElevenLabsJobId == jobId) {
                            activeElevenLabsJobId = null
                            stopMediaPlayerOnly()
                            speakWithAndroidTts(req)
                        }
                    }
                }
            } catch (_: Exception) {
                mainHandler.post {
                    if (activeElevenLabsJobId == jobId) {
                        activeElevenLabsJobId = null
                        speakWithAndroidTts(req)
                    }
                }
            }
        }
    }

    private fun stopMediaPlayerOnly() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
    }

    private fun speakWithAndroidTts(req: PendingSpeakRequest) {
        val engine = tts
        if (engine == null || !_state.value.ttsReady) {
            pendingSpeakRequest = req
            if (engine == null) initTts()
            return
        }
        try {
            clearTtsSafetyWatchdog()
            liveAutoListenAfterTts = req.autoResumeLiveAfter && _state.value.liveSessionActive && _state.value.autoVoiceEnabled

            val hasBanglaChars = req.text.any { it in '\u0980'..'\u09FF' }
            var effectiveLocale = if (req.language == SathiLanguage.BN || hasBanglaChars) {
                Locale("bn", "BD")
            } else {
                Locale.US
            }

            var langResult = engine.setLanguage(effectiveLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val fallbackIn = Locale("bn", "IN")
                val inRes = engine.setLanguage(fallbackIn)
                if (inRes != TextToSpeech.LANG_MISSING_DATA && inRes != TextToSpeech.LANG_NOT_SUPPORTED) {
                    effectiveLocale = fallbackIn
                    langResult = inRes
                } else {
                    val genericBn = Locale("bn")
                    val bnRes = engine.setLanguage(genericBn)
                    if (bnRes != TextToSpeech.LANG_MISSING_DATA && bnRes != TextToSpeech.LANG_NOT_SUPPORTED) {
                        effectiveLocale = genericBn
                    } else if (!hasBanglaChars) {
                        effectiveLocale = Locale.US
                        engine.setLanguage(Locale.US)
                    } else {
                        effectiveLocale = Locale.getDefault()
                        engine.setLanguage(effectiveLocale)
                    }
                }
            }

            val offlineOnly = preferOfflineRecognition || !isNetworkConnected()
            val matchedDistinctVoice = if (req.allowCustomVoice) {
                selectSyntheticVoice(engine, effectiveLocale, req.voiceProfile, offlineOnly)
            } else {
                false
            }

            val basePitch = if (req.voiceProfile == SathiVoiceProfile.FEMALE) {
                if (matchedDistinctVoice) 1.24f else 1.32f
            } else {
                if (matchedDistinctVoice) 0.82f else 0.78f
            }
            val moodPitchDelta = when (req.mood) {
                SathiMood.HAPPY, SathiMood.PLAYFUL -> 0.04f
                SathiMood.COMFORTING -> -0.03f
                SathiMood.SERIOUS -> -0.01f
                SathiMood.WARM -> 0.01f
            }
            val moodRate = when (req.mood) {
                SathiMood.HAPPY, SathiMood.PLAYFUL -> 1.01f
                SathiMood.COMFORTING -> 0.92f
                SathiMood.SERIOUS -> 0.96f
                SathiMood.WARM -> 0.98f
            }

            engine.setPitch((basePitch + moodPitchDelta).coerceIn(0.68f, 1.48f))
            engine.setSpeechRate(moodRate)

            requestTtsAudioFocus()
            val utteranceId = UUID.randomUUID().toString()
            activeUtteranceId = utteranceId
            activeUtteranceRequest = req
            activeUtteranceStartMs = System.currentTimeMillis()
            _state.value = _state.value.copy(speaking = true)

            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val res = engine.speak(req.text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (res != TextToSpeech.SUCCESS) {
                abandonTtsAudioFocus()
                activeUtteranceId = null
                activeUtteranceRequest = null
                _state.value = _state.value.copy(speaking = false)
                scheduleAutoResumeAfterSpeech()
            } else {
                val timeoutMs = (req.text.length * 125L).coerceIn(6500L, 45000L)
                val watchdog = Runnable {
                    if (activeUtteranceId == utteranceId && _state.value.speaking) {
                        stopBargeInMonitor()
                        abandonTtsAudioFocus()
                        activeUtteranceId = null
                        activeUtteranceRequest = null
                        _state.value = _state.value.copy(speaking = false)
                        scheduleAutoResumeAfterSpeech()
                    }
                }
                ttsSafetyWatchdogRunnable = watchdog
                mainHandler.postDelayed(watchdog, timeoutMs)
            }
        } catch (e: Exception) {
            Log.e(TAG, "TTS speak failed", e)
            clearTtsSafetyWatchdog()
            abandonTtsAudioFocus()
            activeUtteranceId = null
            activeUtteranceRequest = null
            _state.value = _state.value.copy(speaking = false)
            scheduleAutoResumeAfterSpeech()
        }
    }

    fun stopSpeaking() {
        liveAutoListenAfterTts = false
        pendingSpeakRequest = null
        pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeakRunnable = null
        stopBargeInMonitor()
        mainHandler.post { stopSpeakingInternal() }
    }

    private fun stopSpeakingInternal() {
        clearTtsSafetyWatchdog()
        stopBargeInMonitor()
        activeElevenLabsJobId = null
        stopMediaPlayerOnly()
        abandonTtsAudioFocus()
        activeUtteranceId = null
        activeUtteranceRequest = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(speaking = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(speechErrorMessage = null)
    }

    fun isBengaliTtsAvailable(): Boolean {
        val engine = tts ?: return false
        return try {
            val res = engine.isLanguageAvailable(Locale("bn", "BD"))
            res >= TextToSpeech.LANG_AVAILABLE ||
                engine.isLanguageAvailable(Locale("bn", "IN")) >= TextToSpeech.LANG_AVAILABLE
        } catch (_: Exception) {
            false
        }
    }

    fun openOfflineSpeechRecognitionSettings() {
        val candidates = listOf(
            Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
            Intent("com.google.android.googlequicksearchbox.action.PRIVACY_SETTINGS"),
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                appContext.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        liveAutoListenAfterTts = false
        pendingSpeakRequest = null
        activeElevenLabsJobId = null
        clearPendingRetry()
        clearSpeechWatchdogs()
        clearTtsSafetyWatchdog()
        pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeakRunnable = null
        stopBargeInMonitor()
        runCatching { elevenLabsExecutor.shutdownNow() }
        mainHandler.post {
            try {
                releaseRecognizerImmediately()
                stopMediaPlayerOnly()
                abandonTtsAudioFocus()
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (_: Exception) {
            }
        }
    }

    private fun isNetworkConnected(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    private fun selectSyntheticVoice(
        engine: TextToSpeech,
        locale: Locale,
        profile: SathiVoiceProfile,
        preferOffline: Boolean
    ): Boolean {
        return try {
            val voices = engine.voices ?: return false
            val installedLocaleVoices = voices
                .filter { v ->
                    v.locale.language.equals(locale.language, ignoreCase = true) &&
                        v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
                }
                .sortedBy { it.name }
            if (installedLocaleVoices.isEmpty()) return false

            val offlineVoices = installedLocaleVoices.filter { !it.isNetworkConnectionRequired }
            val matchingLocale = if (offlineVoices.isNotEmpty()) {
                offlineVoices
            } else if (!preferOffline) {
                installedLocaleVoices
            } else {
                emptyList()
            }
            if (matchingLocale.isEmpty()) return false

            val femaleTokens = listOf(
                "female", "woman", "ban", "bnf", "bnd", "bin", "sfg", "kalpana", "tanisha",
                "kanta", "sabina", "f00", "-a-", "-c-", "-e-", "-g-", "x-sfg",
                "wavenet-a", "wavenet-c", "standard-a", "standard-c"
            )
            val maleTokens = listOf(
                "male", "man", "bfu", "bnm", "rishi", "bashkar", "pradeep", "tanmay",
                "m00", "-b-", "-d-", "-f-", "wavenet-b", "wavenet-d", "standard-b", "standard-d"
            )

            val explicitFemale = matchingLocale.firstOrNull { v ->
                val n = v.name.lowercase()
                femaleTokens.any { n.contains(it) } && maleTokens.none { n.contains(it) }
            }
            val explicitMale = matchingLocale.firstOrNull { v ->
                val n = v.name.lowercase()
                maleTokens.any { n.contains(it) }
            }

            val chosen: Voice? = if (profile == SathiVoiceProfile.FEMALE) {
                explicitFemale
                    ?: matchingLocale.firstOrNull { it != explicitMale && !it.isNetworkConnectionRequired }
                    ?: matchingLocale.firstOrNull { it != explicitMale }
            } else {
                explicitMale ?: matchingLocale.lastOrNull { it != explicitFemale }
            }

            if (chosen != null) {
                engine.voice = chosen
                (profile == SathiVoiceProfile.FEMALE && explicitFemale != null) ||
                    (profile == SathiVoiceProfile.MALE && explicitMale != null)
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun mapSpeechError(error: Int, language: SathiLanguage): String? {
        return when (error) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                if (language == SathiLanguage.BN) "কথা স্পষ্ট শোনা যায়নি, আবার বলুন বা গোল মাইক্রোফোন চাপুন।"
                else "I didn't catch that clearly. Please speak again or tap the mic."
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                if (language == SathiLanguage.BN) "অফলাইনে কথা চিনতে সেটিংস থেকে বাংলা অফলাইন ভয়েস ইনস্টল করুন, অথবা নিচে লিখে বলুন।"
                else "Offline speech data is not installed yet on this device. Install it in Settings or type below."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                if (language == SathiLanguage.BN) "কথা শোনার জন্য মাইক্রোফোন অনুমতি প্রয়োজন।"
                else "Microphone permission is needed to listen."
            SpeechRecognizer.ERROR_CLIENT -> null
            else ->
                if (language == SathiLanguage.BN) "মাইক্রোফোনে সাময়িক সমস্যা হয়েছে, আবার চেষ্টা করুন।"
                else "Microphone had a brief issue. Please tap again."
        }
    }

    private fun sanitizeForSpeech(raw: String): String {
        val cleaned = raw
            .replace(Regex("[*_`~#]+"), " ")
            .replace(Regex("https?://\\S+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val maxLen = runCatching { TextToSpeech.getMaxSpeechInputLength() }.getOrDefault(3800).coerceIn(500, 3800)
        return if (cleaned.length > maxLen) cleaned.take(maxLen) else cleaned
    }

    companion object {
        private const val TAG = "VoiceController"

        /**
         * Returns true only when 3 consecutive 80ms windows (~240ms) sustain RMS speech energy
         * clearly above the calibrated echo/ambient baseline, rejecting brief clicks or TTS leakage.
         */
        fun shouldTriggerVoiceBargeIn(recentWindowRms: List<Double>, baselineRms: Double): Boolean {
            if (recentWindowRms.size < 3) return false
            val threshold = maxOf(2150.0, baselineRms * 2.35)
            return recentWindowRms.takeLast(3).all { it >= threshold }
        }
    }
}
