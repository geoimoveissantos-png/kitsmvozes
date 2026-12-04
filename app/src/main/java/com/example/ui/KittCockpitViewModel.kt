package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderKittAiRepository
import com.example.data.voice.KittVoiceController
import com.example.data.voice.SystemVoiceOption
import com.example.data.voice.VoicePreferencesRepository
import com.example.model.ChatMessage
import com.example.model.CruiseMode
import com.example.model.DefaultVoiceCatalog
import com.example.model.RadarBlip
import com.example.model.VehicleSubsystemId
import com.example.model.VehicleTelemetry
import com.example.model.VoiceActionModule
import com.example.model.VoiceProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class KittCockpitUiState(
    val cruiseMode: CruiseMode = CruiseMode.NORMAL_CRUISE,
    val activeSubsystems: Set<VehicleSubsystemId> = setOf(
        VehicleSubsystemId.AIR,
        VehicleSubsystemId.OIL,
        VehicleSubsystemId.S1,
        VehicleSubsystemId.ALT,
        VehicleSubsystemId.OIL_PRESS,
        VehicleSubsystemId.FUEL,
        VehicleSubsystemId.SAT_COMM,
        VehicleSubsystemId.RADAR,
        VehicleSubsystemId.MPI
    ),
    val focusedSubsystem: VehicleSubsystemId? = null,
    val activeAudioModule: VoiceActionModule? = null,
    val telemetry: VehicleTelemetry = VehicleTelemetry(),
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = 1L,
            isDriver = false,
            text = "[Exemplo Demo] Sistemas K.I.T.T. inicializados. Painel Tesla-Knight sincronizado. Diga um comando ou toque em qualquer módulo para iluminar e consultar.",
            isDemoPlaceholder = true,
            actionTag = "SYSTEM ONLINE"
        )
    ),
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val isSynthesizingAudio: Boolean = false,
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val modulatorLevels: FloatArray = floatArrayOf(0.08f, 0.14f, 0.08f),
    val selectedVoiceProfile: VoiceProfile = DefaultVoiceCatalog.profiles.first(),
    val customFishReferenceId: String = "",
    val fishAudioModel: String = "s3-pro",
    val selectedSystemVoiceName: String? = null,
    val availableSystemVoices: List<SystemVoiceOption> = emptyList(),
    val isMuted: Boolean = false,
    val isThemeMusicPlaying: Boolean = false,
    val isFishAudioKeyConfigured: Boolean = false,
    val voiceNotice: String? = null,
    val speechError: String? = null,
    val isVoiceSheetOpen: Boolean = false,
    val isDiagnosticsExpanded: Boolean = true
)

class KittCockpitViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository: AiRepository = PlaceholderKittAiRepository()
    private val voicePrefs = VoicePreferencesRepository(application.applicationContext)
    private val voiceController = KittVoiceController(application.applicationContext, viewModelScope)

    private val _uiState = MutableStateFlow(
        KittCockpitUiState(
            isFishAudioKeyConfigured = voiceController.isFishAudioKeyConfigured
        )
    )
    val uiState: StateFlow<KittCockpitUiState> = _uiState.asStateFlow()

    private var messageCounter = 2L

    init {
        observeVoiceController()
        observeVoicePreferences()
        startTelemetrySimulation()
    }

    private fun observeVoiceController() {
        viewModelScope.launch {
            voiceController.isSpeaking.collectLatest { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }
        viewModelScope.launch {
            voiceController.isThemeMusicPlaying.collectLatest { playing ->
                _uiState.update { it.copy(isThemeMusicPlaying = playing) }
            }
        }
        viewModelScope.launch {
            voiceController.isSynthesizingAudio.collectLatest { synthesizing ->
                _uiState.update { it.copy(isSynthesizingAudio = synthesizing) }
            }
        }
        viewModelScope.launch {
            voiceController.isListening.collectLatest { listening ->
                _uiState.update { it.copy(isListening = listening) }
            }
        }
        viewModelScope.launch {
            voiceController.partialTranscript.collectLatest { partial ->
                _uiState.update { it.copy(partialTranscript = partial) }
            }
        }
        viewModelScope.launch {
            voiceController.modulatorLevels.collectLatest { levels ->
                _uiState.update { it.copy(modulatorLevels = levels) }
            }
        }
        viewModelScope.launch {
            voiceController.availableSystemVoices.collectLatest { voices ->
                _uiState.update { it.copy(availableSystemVoices = voices) }
            }
        }
        viewModelScope.launch {
            voiceController.voiceStatusNotice.collectLatest { notice ->
                _uiState.update { it.copy(voiceNotice = notice) }
            }
        }
    }

    private fun observeVoicePreferences() {
        viewModelScope.launch {
            voicePrefs.settingsFlow.collectLatest { stored ->
                val matchedProfile = DefaultVoiceCatalog.profiles
                    .firstOrNull { it.id == stored.selectedProfileId }
                    ?: DefaultVoiceCatalog.profiles.first()
                _uiState.update {
                    it.copy(
                        selectedVoiceProfile = matchedProfile,
                        customFishReferenceId = stored.customFishReferenceId,
                        fishAudioModel = stored.fishAudioModel,
                        selectedSystemVoiceName = stored.selectedSystemVoiceName,
                        isMuted = stored.isMuted
                    )
                }
            }
        }
    }

    private fun startTelemetrySimulation() {
        viewModelScope.launch {
            var tick = 0
            while (isActive) {
                tick++
                _uiState.update { state ->
                    val current = state.telemetry
                    val turboActive = current.turboBoostTimerSec > 0
                    val nextTurboTimer = (current.turboBoostTimerSec - 1).coerceAtLeast(0)
                    val targetSpeed = if (turboActive) {
                        312
                    } else {
                        state.cruiseMode.targetSpeedKmh
                    }
                    val speedDelta = (targetSpeed - current.speedKmh)
                    val nextSpeed = when {
                        speedDelta > 8 -> current.speedKmh + 8
                        speedDelta < -8 -> current.speedKmh - 8
                        else -> targetSpeed + if (tick % 3 == 0) 1 else -1
                    }.coerceAtLeast(0)

                    val nextRpm = when (state.cruiseMode) {
                        CruiseMode.NORMAL_CRUISE -> 2100 + (nextSpeed * 18)
                        CruiseMode.AUTO_CRUISE -> 2600 + (nextSpeed * 21)
                        CruiseMode.PURSUIT -> 4800 + (nextSpeed * 24)
                    }.coerceAtMost(8900)

                    val nextBoost = when {
                        turboActive -> 2.15f
                        state.cruiseMode == CruiseMode.PURSUIT -> 1.45f
                        state.cruiseMode == CruiseMode.AUTO_CRUISE -> 0.55f
                        else -> 0.25f
                    }

                    val nextEgt = when {
                        turboActive -> 790
                        state.cruiseMode == CruiseMode.PURSUIT -> 695
                        state.cruiseMode == CruiseMode.AUTO_CRUISE -> 580
                        else -> 535
                    }

                    val nextOilTemp = when (state.cruiseMode) {
                        CruiseMode.PURSUIT -> 104
                        CruiseMode.AUTO_CRUISE -> 96
                        CruiseMode.NORMAL_CRUISE -> 91
                    }

                    val nextBlips = current.radarBlips.map { blip ->
                        val step = if (state.cruiseMode == CruiseMode.PURSUIT) 0.065f else 0.032f
                        var updatedY = blip.distanceProgress + step
                        if (updatedY > 1.05f) {
                            updatedY = 0.05f
                        }
                        RadarBlip(
                            id = blip.id,
                            laneOffset = blip.laneOffset,
                            distanceProgress = updatedY,
                            isThreat = state.cruiseMode == CruiseMode.PURSUIT && updatedY > 0.65f
                        )
                    }

                    val skiTilt = if (VehicleSubsystemId.P2_SKI_MODE in state.activeSubsystems) 26f else 0f

                    val updatedActive = if (turboActive) {
                        state.activeSubsystems + VehicleSubsystemId.P1_TURBO_BOOST
                    } else if (current.turboBoostTimerSec == 1 && nextTurboTimer == 0) {
                        state.activeSubsystems - VehicleSubsystemId.P1_TURBO_BOOST
                    } else {
                        state.activeSubsystems
                    }

                    state.copy(
                        activeSubsystems = updatedActive,
                        telemetry = current.copy(
                            speedKmh = nextSpeed,
                            rpm = nextRpm,
                            boostBar = nextBoost,
                            egtTempC = nextEgt,
                            oilTempC = nextOilTemp,
                            turboBoostTimerSec = nextTurboTimer,
                            skiModeTiltDeg = skiTilt,
                            radarBlips = nextBlips
                        )
                    )
                }
                delay(280L)
            }
        }
    }

    fun selectCruiseMode(mode: CruiseMode, announceByVoice: Boolean = true) {
        _uiState.update { state ->
            val updatedSubsystems = state.activeSubsystems.toMutableSet()
            when (mode) {
                CruiseMode.AUTO_CRUISE -> {
                    updatedSubsystems.add(VehicleSubsystemId.S2)
                    updatedSubsystems.add(VehicleSubsystemId.RADAR)
                    updatedSubsystems.remove(VehicleSubsystemId.P4_SUPER_PURSUIT)
                }
                CruiseMode.PURSUIT -> {
                    updatedSubsystems.add(VehicleSubsystemId.P4_SUPER_PURSUIT)
                    updatedSubsystems.add(VehicleSubsystemId.RADAR)
                    updatedSubsystems.add(VehicleSubsystemId.S1)
                }
                CruiseMode.NORMAL_CRUISE -> {
                    updatedSubsystems.remove(VehicleSubsystemId.P4_SUPER_PURSUIT)
                }
            }
            state.copy(
                cruiseMode = mode,
                activeSubsystems = updatedSubsystems
            )
        }

        if (announceByVoice) {
            val reply = when (mode) {
                CruiseMode.NORMAL_CRUISE -> "Modo Normal Cruise ativado. Controle manual assistido pronto."
                CruiseMode.AUTO_CRUISE -> "Auto Cruise engajado. Assumindo leitura autônoma da rodovia."
                CruiseMode.PURSUIT -> "Modo Pursuit ativado! Propulsão de alta performance pronta."
            }
            appendKittMessage(reply, isDemo = false, actionTag = mode.displayTitle)
            speakText(reply)
        }
    }

    fun toggleSubsystem(id: VehicleSubsystemId) {
        if (id == VehicleSubsystemId.P1_TURBO_BOOST) {
            triggerTurboBoost()
            return
        }

        var turnedOn = false
        _uiState.update { state ->
            val mutable = state.activeSubsystems.toMutableSet()
            turnedOn = if (id in mutable) {
                mutable.remove(id)
                false
            } else {
                mutable.add(id)
                true
            }
            state.copy(
                activeSubsystems = mutable,
                focusedSubsystem = id
            )
        }

        val stateWord = if (turnedOn) "iluminado e ativo" else "em modo espera"
        val metric = getLiveSubsystemMetric(id, _uiState.value.telemetry)
        val message = "${id.codeLabel} — ${id.title} $stateWord ($metric)."
        appendKittMessage(message, isDemo = false, actionTag = "${id.codeLabel} ${if (turnedOn) "ON" else "OFF"}")
        speakText(message)
    }

    fun triggerTurboBoost() {
        _uiState.update { state ->
            state.copy(
                activeSubsystems = state.activeSubsystems + VehicleSubsystemId.P1_TURBO_BOOST,
                focusedSubsystem = VehicleSubsystemId.P1_TURBO_BOOST,
                telemetry = state.telemetry.copy(turboBoostTimerSec = 10)
            )
        }
        val text = "Turbo Boost P1 ativado! Pressão máxima de descarga por 3 segundos."
        appendKittMessage(text, isDemo = false, actionTag = "P1 TURBO BOOST")
        speakText(text)
    }

    fun activateVoiceActionModule(module: VoiceActionModule) {
        val currentPlaying = _uiState.value.activeAudioModule
        if (currentPlaying == module && _uiState.value.isSpeaking) {
            voiceController.stopSpeaking()
            _uiState.update { it.copy(activeAudioModule = null) }
            return
        }

        _uiState.update { state ->
            val updatedSubsystems = state.activeSubsystems.toMutableSet().apply {
                when (module) {
                    VoiceActionModule.SEGURANCA -> {
                        add(VehicleSubsystemId.SAT_COMM)
                        add(VehicleSubsystemId.S2)
                    }
                    VoiceActionModule.POLICIAL -> add(VehicleSubsystemId.RADAR)
                    VoiceActionModule.CHUVA -> add(VehicleSubsystemId.S1)
                    else -> Unit
                }
            }
            state.copy(
                activeAudioModule = module,
                activeSubsystems = updatedSubsystems
            )
        }

        appendKittMessage(
            text = module.transcript,
            isDemo = false,
            actionTag = "${module.code} • ${module.title.uppercase()}"
        )

        voiceController.playRawModuleAudio(
            rawResId = module.audioResId,
            isMuted = _uiState.value.isMuted
        ) {
            _uiState.update { state ->
                if (state.activeAudioModule == module) {
                    state.copy(activeAudioModule = null)
                } else {
                    state
                }
            }
        }
    }

    fun submitDriverCommand(rawCommand: String) {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return

        _uiState.update { state ->
            val driverMsg = ChatMessage(
                id = messageCounter++,
                isDriver = true,
                text = trimmed
            )
            state.copy(
                messages = (state.messages + driverMsg).takeLast(20),
                isThinking = true,
                speechError = null
            )
        }

        val matchedModule = VoiceActionModule.findMatch(trimmed)
        if (matchedModule != null) {
            _uiState.update { it.copy(isThinking = false) }
            activateVoiceActionModule(matchedModule)
            return
        }

        viewModelScope.launch {
            val currentState = _uiState.value
            val reply = aiRepository.askKitt(
                prompt = trimmed,
                currentMode = currentState.cruiseMode,
                telemetry = currentState.telemetry,
                activeSubsystems = currentState.activeSubsystems
            )

            reply.requestedMode?.let { mode ->
                selectCruiseMode(mode, announceByVoice = false)
            }
            if (reply.activateTurboBoost) {
                _uiState.update { st ->
                    st.copy(
                        activeSubsystems = st.activeSubsystems + VehicleSubsystemId.P1_TURBO_BOOST,
                        focusedSubsystem = VehicleSubsystemId.P1_TURBO_BOOST,
                        telemetry = st.telemetry.copy(turboBoostTimerSec = 10)
                    )
                }
            } else {
                reply.toggleSubsystem?.let { subId ->
                    _uiState.update { st ->
                        val updated = st.activeSubsystems.toMutableSet()
                        if (subId == VehicleSubsystemId.P2_SKI_MODE && subId in updated) {
                            updated.remove(subId)
                        } else {
                            updated.add(subId)
                        }
                        st.copy(
                            activeSubsystems = updated,
                            focusedSubsystem = subId
                        )
                    }
                }
            }

            val tag = buildString {
                reply.requestedMode?.let { append(it.shortTitle) }
                reply.toggleSubsystem?.let {
                    if (isNotEmpty()) append(" • ")
                    append(it.codeLabel)
                }
            }.ifBlank { "K.I.T.T. IA" }

            _uiState.update { it.copy(isThinking = false) }
            appendKittMessage(reply.replyText, isDemo = reply.isDemoMode, actionTag = tag)
            speakText(reply.replyText)
        }
    }

    fun startVoiceInput() {
        _uiState.update { it.copy(speechError = null) }
        voiceController.startVoiceRecognition(
            onResult = { recognizedText ->
                submitDriverCommand(recognizedText)
            },
            onError = { err ->
                _uiState.update { it.copy(speechError = err) }
            }
        )
    }

    fun stopVoiceInput() {
        voiceController.stopListening()
    }

    fun openVoiceSheet() {
        _uiState.update { it.copy(isVoiceSheetOpen = true) }
    }

    fun closeVoiceSheet() {
        _uiState.update { it.copy(isVoiceSheetOpen = false) }
    }

    fun toggleDiagnosticsExpanded() {
        _uiState.update { it.copy(isDiagnosticsExpanded = !it.isDiagnosticsExpanded) }
    }

    fun selectVoiceProfile(profile: VoiceProfile) {
        viewModelScope.launch {
            voicePrefs.saveProfileId(profile.id)
        }
    }

    fun updateCustomFishReferenceId(referenceId: String) {
        viewModelScope.launch {
            voicePrefs.saveCustomFishReferenceId(referenceId)
        }
    }

    fun updateFishAudioModel(model: String) {
        viewModelScope.launch {
            voicePrefs.saveFishAudioModel(model)
        }
    }

    fun restoreDefaultFishVoice() {
        viewModelScope.launch {
            voicePrefs.saveProfileId(DefaultVoiceCatalog.profiles.first().id)
            voicePrefs.saveCustomFishReferenceId("")
            voicePrefs.saveFishAudioModel("s3-pro")
        }
    }

    fun selectSystemVoice(voiceName: String?) {
        viewModelScope.launch {
            voicePrefs.saveSystemVoiceName(voiceName)
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        if (nextMuted) {
            voiceController.stopSpeaking()
        }
        viewModelScope.launch {
            voicePrefs.setMuted(nextMuted)
        }
    }

    fun toggleThemeMusic() {
        voiceController.toggleThemeMusic()
    }

    fun auditionSelectedVoice() {
        val sample = "Olá motorista. Aqui é K.I.T.T., sistema de bordo da Knight Industries pronto para operar."
        speakText(sample)
    }

    fun clearSpeechError() {
        _uiState.update { it.copy(speechError = null) }
    }

    fun clearVoiceNotice() {
        voiceController.clearNotice()
    }

    private fun speakText(text: String) {
        val state = _uiState.value
        voiceController.speak(
            rawText = text,
            profile = state.selectedVoiceProfile,
            customFishReferenceId = state.customFishReferenceId,
            fishAudioModel = state.fishAudioModel,
            selectedSystemVoiceName = state.selectedSystemVoiceName,
            isMuted = state.isMuted
        )
    }

    private fun appendKittMessage(text: String, isDemo: Boolean, actionTag: String?) {
        _uiState.update { state ->
            val msg = ChatMessage(
                id = messageCounter++,
                isDriver = false,
                text = text,
                isDemoPlaceholder = isDemo,
                actionTag = actionTag
            )
            state.copy(messages = (state.messages + msg).takeLast(20))
        }
    }

    fun getLiveSubsystemMetric(id: VehicleSubsystemId, telemetry: VehicleTelemetry): String {
        return when (id) {
            VehicleSubsystemId.AIR -> "${((telemetry.airPsi * 10).roundToInt() / 10f)} PSI"
            VehicleSubsystemId.OIL, VehicleSubsystemId.OIL_TEMP -> "${telemetry.oilTempC} °C"
            VehicleSubsystemId.OIL_PRESS -> "${telemetry.oilPressPsi} PSI"
            VehicleSubsystemId.EGT -> "${telemetry.egtTempC} °C"
            VehicleSubsystemId.FUEL -> "${telemetry.batteryPercent}%"
            VehicleSubsystemId.ACC -> "${telemetry.cabinTempC} °C"
            VehicleSubsystemId.P1_TURBO_BOOST -> if (telemetry.turboBoostTimerSec > 0) "ATIVO!" else "${telemetry.boostBar} BAR"
            VehicleSubsystemId.P2_SKI_MODE -> if (telemetry.skiModeTiltDeg > 0f) "26° TILT" else "NIVELADO"
            VehicleSubsystemId.RADAR -> "${telemetry.radarBlips.size} ALVOS"
            else -> id.defaultMetric
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
    }
}
