package com.example.data.voice

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.annotation.RawRes
import com.example.BuildConfig
import com.example.R
import com.example.model.VoiceEngineType
import com.example.model.VoiceProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.sin
import kotlin.random.Random

private const val TAG = "KittVoiceController"
private const val MAX_CACHED_CLIPS = 16

data class SystemVoiceOption(
    val name: String,
    val label: String,
    val localeTag: String
)

class KittVoiceController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var rawModulePlayer: MediaPlayer? = null
    private var themeMusicPlayer: MediaPlayer? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var modulatorJob: Job? = null
    private var fishAudioJob: Job? = null

    private val fishAudioCache = object : LinkedHashMap<String, ByteArray>(MAX_CACHED_CLIPS, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ByteArray>?): Boolean {
            return size > MAX_CACHED_CLIPS
        }
    }

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isThemeMusicPlaying = MutableStateFlow(false)
    val isThemeMusicPlaying: StateFlow<Boolean> = _isThemeMusicPlaying.asStateFlow()

    private val _isSynthesizingAudio = MutableStateFlow(false)
    val isSynthesizingAudio: StateFlow<Boolean> = _isSynthesizingAudio.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _voiceStatusNotice = MutableStateFlow<String?>(null)
    val voiceStatusNotice: StateFlow<String?> = _voiceStatusNotice.asStateFlow()

    private val _availableSystemVoices = MutableStateFlow<List<SystemVoiceOption>>(emptyList())
    val availableSystemVoices: StateFlow<List<SystemVoiceOption>> = _availableSystemVoices.asStateFlow()

    // 3-column levels [left, center, right] normalized 0f..1f for the KITT Voice Modulator
    private val _modulatorLevels = MutableStateFlow(floatArrayOf(0.08f, 0.14f, 0.08f))
    val modulatorLevels: StateFlow<FloatArray> = _modulatorLevels.asStateFlow()

    val isFishAudioKeyConfigured: Boolean
        get() {
            val key = BuildConfig.FISHAUDIO_API_KEY
            return key.isNotBlank() && key != "MY_FISHAUDIO_API_KEY"
        }

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val ptBr = Locale("pt", "BR")
                val res = engine.setLanguage(ptBr)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
                ttsReady = true
                refreshSystemVoices(engine)

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        startModulatorAnimation(isDriverListening = false)
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        stopModulatorAnimation()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        stopModulatorAnimation()
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                        stopModulatorAnimation()
                    }
                })
            } else {
                Log.w(TAG, "Android TextToSpeech initialization failed with status=$status")
            }
        }
    }

    private fun refreshSystemVoices(engine: TextToSpeech) {
        runCatching {
            val voices = engine.voices.orEmpty()
                .filter { !it.isNetworkConnectionRequired || it.locale.language in listOf("pt", "en", "es") }
                .sortedWith(
                    compareBy<Voice>(
                        { if (it.locale.language == "pt") 0 else 1 },
                        { it.name }
                    )
                )
                .take(12)
                .map { voice ->
                    val shortName = voice.name.substringAfterLast("#").take(24)
                    SystemVoiceOption(
                        name = voice.name,
                        label = "${voice.locale.displayLanguage.replaceFirstChar { it.uppercase() }} • $shortName",
                        localeTag = voice.locale.toLanguageTag()
                    )
                }
            _availableSystemVoices.value = voices
        }.onFailure {
            Log.w(TAG, "Could not enumerate TTS voices", it)
        }
    }

    fun speak(
        rawText: String,
        profile: VoiceProfile,
        customFishReferenceId: String,
        fishAudioModel: String,
        selectedSystemVoiceName: String?,
        isMuted: Boolean
    ) {
        if (isMuted) return

        // Strip internal demo prefix from spoken audio so KITT sounds natural while UI shows demo badge
        val spokenText = rawText
            .removePrefix("[Exemplo Demo]")
            .trim()
            .ifBlank { rawText }

        stopSpeaking()
        _voiceStatusNotice.value = null

        when (profile.engine) {
            VoiceEngineType.FISH_AUDIO -> {
                if (!isFishAudioKeyConfigured) {
                    _voiceStatusNotice.value =
                        "FISHAUDIO_API_KEY não configurada no painel Secrets do AI Studio. Reproduzindo com voz neural local."
                    speakWithAndroidTts(spokenText, profile.copy(pitch = 0.82f, speechRate = 0.98f), selectedSystemVoiceName)
                } else {
                    speakWithFishAudio(
                        text = spokenText,
                        profile = profile,
                        customFishReferenceId = customFishReferenceId,
                        fishAudioModel = fishAudioModel,
                        selectedSystemVoiceName = selectedSystemVoiceName
                    )
                }
            }

            VoiceEngineType.ANDROID_NEURAL -> {
                speakWithAndroidTts(spokenText, profile, selectedSystemVoiceName)
            }

            VoiceEngineType.GEMINI_TTS -> {
                _voiceStatusNotice.value =
                    "Voz Gemini (${profile.geminiVoiceName}) requer Firebase AI Logic ativo. Reproduzindo via motor local."
                speakWithAndroidTts(spokenText, profile.copy(pitch = 0.85f, speechRate = 1.0f), selectedSystemVoiceName)
            }
        }
    }

    private fun speakWithAndroidTts(
        text: String,
        profile: VoiceProfile,
        selectedSystemVoiceName: String?
    ) {
        val engine = tts
        if (engine == null || !ttsReady) {
            simulateVoiceModulation(durationMs = (text.length * 45L).coerceIn(1200L, 4200L))
            return
        }

        if (!selectedSystemVoiceName.isNullOrBlank()) {
            engine.voices?.firstOrNull { it.name == selectedSystemVoiceName }?.let { chosen ->
                engine.voice = chosen
            }
        }
        engine.setPitch(profile.pitch.coerceIn(0.5f, 1.5f))
        engine.setSpeechRate(profile.speechRate.coerceIn(0.6f, 1.5f))

        val utteranceId = UUID.randomUUID().toString()
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            Log.w(TAG, "TTS speak returned ERROR; simulating modulator cadence")
            simulateVoiceModulation(durationMs = 2000L)
        }
    }

    private fun speakWithFishAudio(
        text: String,
        profile: VoiceProfile,
        customFishReferenceId: String,
        fishAudioModel: String,
        selectedSystemVoiceName: String?
    ) {
        fishAudioJob?.cancel()
        fishAudioJob = scope.launch {
            val refId = customFishReferenceId.ifBlank { profile.fishReferenceId }.ifBlank { null }
            val cacheKey = "${fishAudioModel}|${refId.orEmpty()}|$text"

            val cachedBytes = synchronized(fishAudioCache) { fishAudioCache[cacheKey] }
            if (cachedBytes != null) {
                playMp3Bytes(cachedBytes)
                return@launch
            }

            _isSynthesizingAudio.value = true
            try {
                val response = withContext(Dispatchers.IO) {
                    FishAudioClient.api.synthesizeSpeech(
                        authorization = "Bearer ${BuildConfig.FISHAUDIO_API_KEY}",
                        model = fishAudioModel,
                        request = FishAudioTtsRequest(
                            text = text,
                            referenceId = refId,
                            format = "mp3"
                        )
                    )
                }

                if (response.isSuccessful) {
                    val bytes = withContext(Dispatchers.IO) { response.body()?.bytes() }
                    if (bytes != null && bytes.isNotEmpty()) {
                        synchronized(fishAudioCache) {
                            fishAudioCache[cacheKey] = bytes
                        }
                        _isSynthesizingAudio.value = false
                        playMp3Bytes(bytes)
                        return@launch
                    }
                }

                val code = response.code()
                val errBody = withContext(Dispatchers.IO) {
                    response.errorBody()?.string()?.take(120)
                }.orEmpty()
                Log.w(TAG, "FishAudio API returned HTTP $code ($errBody); falling back to local neural voice")
                _isSynthesizingAudio.value = false
                _voiceStatusNotice.value = if (errBody.isNotBlank()) {
                    "FishAudio HTTP $code: $errBody. Usando voz local."
                } else {
                    "FishAudio retornou HTTP $code. Usando voz neural local."
                }
                speakWithAndroidTts(text, profile.copy(pitch = 0.82f, speechRate = 0.98f), selectedSystemVoiceName)
            } catch (e: CancellationException) {
                _isSynthesizingAudio.value = false
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "FishAudio synthesis failed", e)
                _isSynthesizingAudio.value = false
                _voiceStatusNotice.value = "Falha ao conectar ao FishAudio (${e.localizedMessage ?: "erro de rede"}). Usando voz local."
                speakWithAndroidTts(text, profile.copy(pitch = 0.82f, speechRate = 0.98f), selectedSystemVoiceName)
            }
        }
    }

    private fun playMp3Bytes(bytes: ByteArray) {
        val tempFile = File(context.cacheDir, "kitt_fish_audio.mp3")
        tempFile.writeBytes(bytes)

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(tempFile.absolutePath)
            setOnPreparedListener { player ->
                _isSpeaking.value = true
                startModulatorAnimation(isDriverListening = false)
                player.start()
            }
            setOnCompletionListener {
                _isSpeaking.value = false
                stopModulatorAnimation()
            }
            setOnErrorListener { _, _, _ ->
                _isSpeaking.value = false
                stopModulatorAnimation()
                true
            }
            prepareAsync()
        }
    }

    fun startVoiceRecognition(
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Reconhecimento de voz não disponível neste dispositivo. Use o campo de comando abaixo.")
            return
        }

        stopSpeaking()
        _partialTranscript.value = ""
        _isListening.value = true
        startModulatorAnimation(isDriverListening = true)

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.12f, 1.0f)
                    _modulatorLevels.value = floatArrayOf(
                        (normalized * 0.78f).coerceIn(0.1f, 1f),
                        normalized,
                        (normalized * 0.78f).coerceIn(0.1f, 1f)
                    )
                }

                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    stopModulatorAnimation()
                    val reason = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Não captei um comando claro. Tente novamente."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tempo de escuta esgotado."
                        SpeechRecognizer.ERROR_AUDIO -> "Erro ao capturar áudio do microfone."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissão de microfone necessária."
                        else -> "Falha no reconhecimento de voz (código $error)."
                    }
                    onError(reason)
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    stopModulatorAnimation()
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty().trim()
                    _partialTranscript.value = ""
                    if (best.isNotEmpty()) {
                        onResult(best)
                    } else {
                        onError("Nenhum comando reconhecido.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _partialTranscript.value = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        speechRecognizer?.stopListening()
        stopModulatorAnimation()
    }

    fun playRawModuleAudio(
        @RawRes rawResId: Int,
        isMuted: Boolean,
        onCompleted: () -> Unit
    ) {
        stopSpeaking()
        _voiceStatusNotice.value = null
        if (isMuted) {
            onCompleted()
            return
        }

        runCatching {
            val player = MediaPlayer.create(context.applicationContext, rawResId)
            if (player == null) {
                _voiceStatusNotice.value = "Não foi possível carregar o áudio do módulo."
                onCompleted()
                return
            }
            rawModulePlayer = player
            player.setOnCompletionListener {
                _isSpeaking.value = false
                stopModulatorAnimation()
                runCatching { it.release() }
                if (rawModulePlayer === it) {
                    rawModulePlayer = null
                }
                onCompleted()
            }
            player.setOnErrorListener { mp, _, _ ->
                _isSpeaking.value = false
                stopModulatorAnimation()
                runCatching { mp.release() }
                if (rawModulePlayer === mp) {
                    rawModulePlayer = null
                }
                onCompleted()
                true
            }
            _isSpeaking.value = true
            startModulatorAnimation(isDriverListening = false)
            player.start()
        }.onFailure {
            Log.e(TAG, "Failed to play raw module audio", it)
            _isSpeaking.value = false
            stopModulatorAnimation()
            _voiceStatusNotice.value = "Erro ao reproduzir áudio do módulo."
            onCompleted()
        }
    }

    fun stopSpeaking() {
        fishAudioJob?.cancel()
        _isSynthesizingAudio.value = false
        tts?.stop()
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
        }
        runCatching {
            rawModulePlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
            rawModulePlayer = null
        }
        _isSpeaking.value = false
        stopModulatorAnimation()
    }

    fun clearNotice() {
        _voiceStatusNotice.value = null
    }

    private fun simulateVoiceModulation(durationMs: Long) {
        scope.launch {
            _isSpeaking.value = true
            startModulatorAnimation(isDriverListening = false)
            delay(durationMs)
            _isSpeaking.value = false
            stopModulatorAnimation()
        }
    }

    fun toggleThemeMusic() {
        val current = themeMusicPlayer
        if (current != null) {
            runCatching {
                if (current.isPlaying) {
                    current.pause()
                    _isThemeMusicPlaying.value = false
                } else {
                    updateThemeMusicDucking()
                    current.start()
                    _isThemeMusicPlaying.value = true
                }
            }.onFailure {
                Log.w(TAG, "Failed to toggle existing themeMusicPlayer; recreating", it)
                themeMusicPlayer?.release()
                themeMusicPlayer = null
                startFreshThemeMusic()
            }
        } else {
            startFreshThemeMusic()
        }
    }

    private fun startFreshThemeMusic() {
        runCatching {
            val player = MediaPlayer.create(context.applicationContext, R.raw.kitt_theme)
            if (player != null) {
                player.isLooping = true
                themeMusicPlayer = player
                updateThemeMusicDucking()
                player.start()
                _isThemeMusicPlaying.value = true
            } else {
                _voiceStatusNotice.value = "Não foi possível carregar o áudio tema do K.I.T.T."
            }
        }.onFailure {
            Log.e(TAG, "Error creating themeMusicPlayer", it)
            _voiceStatusNotice.value = "Erro ao reproduzir música tema: ${it.localizedMessage ?: "falha de áudio"}"
        }
    }

    private fun updateThemeMusicDucking() {
        val vol = if (_isSpeaking.value || _isListening.value) 0.18f else 0.65f
        runCatching {
            themeMusicPlayer?.setVolume(vol, vol)
        }
    }

    private fun startModulatorAnimation(isDriverListening: Boolean) {
        updateThemeMusicDucking()
        modulatorJob?.cancel()
        modulatorJob = scope.launch {
            var phase = 0f
            while (isActive) {
                phase += 0.45f
                if (isDriverListening) {
                    val pulse = (0.35f + 0.35f * sin(phase)).coerceIn(0.15f, 0.85f)
                    _modulatorLevels.value = floatArrayOf(pulse * 0.7f, pulse, pulse * 0.7f)
                } else {
                    val center = (0.48f + 0.45f * sin(phase) + Random.nextFloat() * 0.18f).coerceIn(0.18f, 1.0f)
                    val side = (center * 0.74f + Random.nextFloat() * 0.14f).coerceIn(0.12f, 0.92f)
                    _modulatorLevels.value = floatArrayOf(side, center, side * 0.95f)
                }
                delay(65L)
            }
        }
    }

    private fun stopModulatorAnimation() {
        modulatorJob?.cancel()
        _modulatorLevels.value = floatArrayOf(0.08f, 0.14f, 0.08f)
        updateThemeMusicDucking()
    }

    fun release() {
        fishAudioJob?.cancel()
        modulatorJob?.cancel()
        tts?.stop()
        tts?.shutdown()
        mediaPlayer?.release()
        rawModulePlayer?.release()
        rawModulePlayer = null
        themeMusicPlayer?.release()
        themeMusicPlayer = null
        speechRecognizer?.destroy()
    }
}
