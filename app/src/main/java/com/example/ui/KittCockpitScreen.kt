package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.ChatMessage
import com.example.model.CruiseMode
import com.example.model.VehicleSubsystemId
import com.example.ui.components.KittCenterConsole
import com.example.ui.components.KittTopScannerBar
import com.example.ui.components.TelemetryPodsBank
import com.example.ui.components.TeslaVehicleCanvas
import com.example.ui.components.VoiceActionModulesGrid
import com.example.ui.components.VoiceSettingsSheet
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CockpitInk
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.CockpitSilver
import com.example.ui.theme.CockpitWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KittAmberYellow
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.KittCrimsonDim
import com.example.ui.theme.KittCrimsonGlow
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import com.example.ui.theme.TeslaCyanDim
import kotlin.math.sin

private val QUICK_VOICE_COMMANDS = listOf(
    "Módulo Segurança",
    "Módulo Limpeza",
    "Módulo Chuva",
    "Módulo Posto",
    "Módulo Policial",
    "Módulo Pédebreque",
    "Ativar modo Pursuit",
    "Engajar Auto Cruise",
    "Acionar Turbo Boost"
)

@Composable
fun KittCockpitScreen(
    viewModel: KittCockpitViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var commandDraft by remember { mutableStateOf("") }
    var micPermissionError by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = null
            viewModel.startVoiceInput()
        } else {
            micPermissionError = context.getString(R.string.mic_permission_rationale)
        }
    }

    val handleVoiceMicTap = {
        if (state.isListening) {
            viewModel.stopVoiceInput()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                micPermissionError = null
                viewModel.startVoiceInput()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            CockpitInputDock(
                commandDraft = commandDraft,
                onCommandChange = { commandDraft = it },
                onSendCommand = {
                    val toSend = commandDraft
                    commandDraft = ""
                    viewModel.submitDriverCommand(toSend)
                },
                isListening = state.isListening,
                isMuted = state.isMuted,
                isThemeMusicPlaying = state.isThemeMusicPlaying,
                selectedVoiceLabel = state.selectedVoiceProfile.displayName,
                onMicClick = handleVoiceMicTap,
                onOpenVoiceSheet = viewModel::openVoiceSheet,
                onToggleMute = viewModel::toggleMute,
                onToggleThemeMusic = viewModel::toggleThemeMusic,
                onTriggerTurbo = viewModel::triggerTurboBoost
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianVoid, Color(0xFF090C12), ObsidianVoid)
                    )
                )
        ) {
            val isLandscapeCockpit = maxWidth >= 720.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Top Tesla Status Strip with Animated 8-Cell KITT Surveillance Scanner
                TeslaTopScannerHeader(
                    cruiseMode = state.cruiseMode,
                    focusedSubsystem = state.focusedSubsystem,
                    focusedMetric = state.focusedSubsystem?.let {
                        viewModel.getLiveSubsystemMetric(it, state.telemetry)
                    },
                    isScannerActive = VehicleSubsystemId.S1 in state.activeSubsystems,
                    isSurveillanceLock = VehicleSubsystemId.S2 in state.activeSubsystems,
                    isTurboActive = state.telemetry.turboBoostTimerSec > 0,
                    isSpeaking = state.isSpeaking,
                    isListening = state.isListening,
                    onToggleScanner = { viewModel.toggleSubsystem(VehicleSubsystemId.S1) },
                    onOpenVoiceSheet = viewModel::openVoiceSheet
                )

                // Notices (Demo AI requirement notice + Speech/Voice status)
                AnimatedVisibility(visible = true) {
                    DemoAiNoticeBanner(
                        noticeText = state.voiceNotice ?: micPermissionError ?: state.speechError
                            ?: stringResource(R.string.demo_ai_notice),
                        isErrorOrWarning = state.voiceNotice != null || micPermissionError != null || state.speechError != null
                    )
                }

                if (isLandscapeCockpit) {
                    // Tesla Dual-Pane Cockpit (Tablets / Landscape)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Left Pane: Tesla Driving Radar + Classic Telemetry Bank
                        Column(
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TeslaVehicleCanvas(
                                cruiseMode = state.cruiseMode,
                                telemetry = state.telemetry,
                                activeSubsystems = state.activeSubsystems,
                                modifier = Modifier.height(275.dp)
                            )
                            TelemetryPodsBank(
                                cruiseMode = state.cruiseMode,
                                activeSubsystems = state.activeSubsystems,
                                telemetry = state.telemetry,
                                metricProvider = viewModel::getLiveSubsystemMetric,
                                onToggleSubsystem = viewModel::toggleSubsystem
                            )
                        }

                        // Right Pane: Iconic KITT Voice Box Console + AI Comms Feed
                        Column(
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KittCenterConsole(
                                cruiseMode = state.cruiseMode,
                                activeSubsystems = state.activeSubsystems,
                                modulatorLevels = state.modulatorLevels,
                                isSpeaking = state.isSpeaking,
                                isListening = state.isListening,
                                onSelectCruiseMode = { viewModel.selectCruiseMode(it, true) },
                                onToggleSubsystem = viewModel::toggleSubsystem
                            )
                            VoiceActionModulesGrid(
                                activeModule = state.activeAudioModule,
                                onActivateModule = viewModel::activateVoiceActionModule
                            )
                            QuickCommandChipsRow(onSelectCommand = viewModel::submitDriverCommand)
                            KittCommsFeed(
                                messages = state.messages,
                                isThinking = state.isThinking,
                                isSynthesizingAudio = state.isSynthesizingAudio,
                                isListening = state.isListening,
                                partialTranscript = state.partialTranscript,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    // Portrait Handheld Cockpit
                    val listState = rememberLazyListState()
                    LaunchedEffect(state.messages.size) {
                        if (state.messages.isNotEmpty()) {
                            listState.animateScrollToItem(state.messages.size - 1)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            KittCenterConsole(
                                cruiseMode = state.cruiseMode,
                                activeSubsystems = state.activeSubsystems,
                                modulatorLevels = state.modulatorLevels,
                                isSpeaking = state.isSpeaking,
                                isListening = state.isListening,
                                onSelectCruiseMode = { viewModel.selectCruiseMode(it, true) },
                                onToggleSubsystem = viewModel::toggleSubsystem
                            )
                        }

                        item {
                            VoiceActionModulesGrid(
                                activeModule = state.activeAudioModule,
                                onActivateModule = viewModel::activateVoiceActionModule
                            )
                        }

                        item {
                            TeslaVehicleCanvas(
                                cruiseMode = state.cruiseMode,
                                telemetry = state.telemetry,
                                activeSubsystems = state.activeSubsystems,
                                modifier = Modifier.height(220.dp)
                            )
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CarbonPanel)
                                        .clickable(onClick = viewModel::toggleDiagnosticsExpanded)
                                        .testTag("toggle_diagnostics_button")
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TELEMETRIA DE BORDO (ALT / EGT / RADAR / MPI)",
                                        fontFamily = OrbitronFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = CockpitSilver
                                    )
                                    Icon(
                                        imageVector = if (state.isDiagnosticsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Alternar painel de diagnóstico",
                                        tint = TeslaCyan
                                    )
                                }

                                AnimatedVisibility(visible = state.isDiagnosticsExpanded) {
                                    TelemetryPodsBank(
                                        cruiseMode = state.cruiseMode,
                                        activeSubsystems = state.activeSubsystems,
                                        telemetry = state.telemetry,
                                        metricProvider = viewModel::getLiveSubsystemMetric,
                                        onToggleSubsystem = viewModel::toggleSubsystem
                                    )
                                }
                            }
                        }

                        item {
                            QuickCommandChipsRow(onSelectCommand = viewModel::submitDriverCommand)
                        }

                        item {
                            KittCommsFeed(
                                messages = state.messages,
                                isThinking = state.isThinking,
                                isSynthesizingAudio = state.isSynthesizingAudio,
                                isListening = state.isListening,
                                partialTranscript = state.partialTranscript,
                                modifier = Modifier.heightIn(min = 170.dp, max = 260.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isVoiceSheetOpen) {
        VoiceSettingsSheet(
            selectedProfile = state.selectedVoiceProfile,
            customFishReferenceId = state.customFishReferenceId,
            fishAudioModel = state.fishAudioModel,
            selectedSystemVoiceName = state.selectedSystemVoiceName,
            availableSystemVoices = state.availableSystemVoices,
            isMuted = state.isMuted,
            isFishAudioKeyConfigured = state.isFishAudioKeyConfigured,
            onSelectProfile = viewModel::selectVoiceProfile,
            onUpdateCustomFishRefId = viewModel::updateCustomFishReferenceId,
            onUpdateFishAudioModel = viewModel::updateFishAudioModel,
            onRestoreDefaultFishVoice = viewModel::restoreDefaultFishVoice,
            onSelectSystemVoice = viewModel::selectSystemVoice,
            onToggleMute = viewModel::toggleMute,
            onAuditionVoice = viewModel::auditionSelectedVoice,
            onDismiss = viewModel::closeVoiceSheet
        )
    }
}

@Composable
private fun TeslaTopScannerHeader(
    cruiseMode: CruiseMode,
    focusedSubsystem: VehicleSubsystemId?,
    focusedMetric: String?,
    isScannerActive: Boolean,
    isSurveillanceLock: Boolean,
    isTurboActive: Boolean,
    isSpeaking: Boolean,
    isListening: Boolean,
    onToggleScanner: () -> Unit,
    onOpenVoiceSheet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CarbonConsole)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "K.I.T.T. • TESLA COCKPIT",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CockpitWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (focusedSubsystem != null && focusedMetric != null) {
                        "${focusedSubsystem.codeLabel}: ${focusedSubsystem.title} ($focusedMetric)"
                    } else {
                        "MODO ATIVO: ${cruiseMode.displayTitle}"
                    },
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TeslaCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CarbonElevated)
                    .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenVoiceSheet)
                    .testTag("header_voice_selector_button")
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = "Selecionar voz de IA",
                    tint = KittCrimsonGlow,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "VOZES",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = CockpitWhite
                )
            }
        }

        // Authentic 8-Cell Halogen Knight Rider Surveillance Scanner Bar
        KittTopScannerBar(
            cruiseMode = cruiseMode,
            isScannerActive = isScannerActive,
            isSurveillanceLock = isSurveillanceLock,
            isTurboActive = isTurboActive,
            isSpeaking = isSpeaking,
            isListening = isListening,
            onToggleScanner = onToggleScanner
        )
    }
}

@Composable
private fun DemoAiNoticeBanner(
    noticeText: String,
    isErrorOrWarning: Boolean
) {
    val accent = if (isErrorOrWarning) KittAmberYellow else TeslaCyan
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Aviso de sistema",
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = noticeText,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            color = CockpitSilver
        )
    }
}

@Composable
private fun QuickCommandChipsRow(onSelectCommand: (String) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(QUICK_VOICE_COMMANDS) { command ->
            AssistChip(
                onClick = { onSelectCommand(command) },
                label = {
                    Text(
                        text = command,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 11.sp
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = CarbonPanel,
                    labelColor = CockpitSilver
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = true,
                    borderColor = SteelBorder
                )
            )
        }
    }
}

@Composable
private fun KittCommsFeed(
    messages: List<ChatMessage>,
    isThinking: Boolean,
    isSynthesizingAudio: Boolean,
    isListening: Boolean,
    partialTranscript: String,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CarbonConsole)
            .border(1.dp, SteelBorder, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COMUNICAÇÃO DE VOZ & IA",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = CockpitSilver
            )
            Text(
                text = when {
                    isListening -> "ESCUTANDO..."
                    isSynthesizingAudio -> "SINTETIZANDO FISHAUDIO..."
                    isThinking -> "PROCESSANDO..."
                    else -> "CANAL ABERTO"
                },
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = when {
                    isListening -> TeslaCyan
                    isSynthesizingAudio -> KittAmberYellow
                    else -> KittCrimsonGlow
                }
            )
        }

        if (isListening && partialTranscript.isNotBlank()) {
            Text(
                text = "\"$partialTranscript\"",
                style = MaterialTheme.typography.bodyMedium,
                color = TeslaCyan
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val bg = if (msg.isDriver) TeslaCyanDim.copy(alpha = 0.45f) else CarbonPanel
                val border = if (msg.isDriver) TeslaCyan.copy(alpha = 0.5f) else KittCrimson.copy(alpha = 0.4f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (msg.isDriver) "MOTORISTA" else "K.I.T.T.",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (msg.isDriver) TeslaCyan else KittCrimsonGlow
                        )
                        msg.actionTag?.let { tag ->
                            Text(
                                text = tag,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 9.sp,
                                color = KittAmberYellow
                            )
                        }
                    }
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CockpitWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun CockpitInputDock(
    commandDraft: String,
    onCommandChange: (String) -> Unit,
    onSendCommand: () -> Unit,
    isListening: Boolean,
    isMuted: Boolean,
    isThemeMusicPlaying: Boolean,
    selectedVoiceLabel: String,
    onMicClick: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleThemeMusic: () -> Unit,
    onTriggerTurbo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CarbonConsole)
            .border(1.dp, SteelBorder)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mic Push-to-Talk Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isListening) TeslaCyan else KittCrimson)
                    .clickable(onClick = onMicClick)
                    .testTag("mic_ptt_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = if (isListening) "Parar escuta de voz" else "Falar com K.I.T.T.",
                    tint = if (isListening) CockpitInk else CockpitWhite
                )
            }

            OutlinedTextField(
                value = commandDraft,
                onValueChange = onCommandChange,
                placeholder = {
                    Text(
                        text = "Fale ou digite um comando para K.I.T.T...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSendCommand() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TeslaCyan,
                    unfocusedBorderColor = SteelBorder,
                    focusedTextColor = CockpitWhite,
                    unfocusedTextColor = CockpitWhite,
                    focusedContainerColor = CarbonPanel,
                    unfocusedContainerColor = CarbonPanel
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("command_text_input")
            )

            IconButton(
                onClick = onSendCommand,
                enabled = commandDraft.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (commandDraft.isNotBlank()) TeslaCyan else CarbonElevated)
                    .testTag("send_command_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar comando",
                    tint = if (commandDraft.isNotBlank()) CockpitInk else CockpitMuted
                )
            }
        }

        // Tesla Bottom Quick Dock: Voice Engine Selector + Turbo Boost + Mute
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CarbonPanel)
                    .border(1.dp, SteelBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenVoiceSheet)
                    .testTag("dock_voice_engine_button")
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "Motor de voz selecionado",
                    tint = TeslaCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = selectedVoiceLabel,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = CockpitSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isThemeMusicPlaying) KittAmberYellow.copy(alpha = 0.2f) else CarbonPanel)
                    .border(
                        width = 1.dp,
                        color = if (isThemeMusicPlaying) KittAmberYellow else SteelBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(onClick = onToggleThemeMusic)
                    .testTag("dock_theme_music_button")
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isThemeMusicPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    contentDescription = if (isThemeMusicPlaying) "Desativar música tema Knight Rider" else "Ativar música tema Knight Rider",
                    tint = if (isThemeMusicPlaying) KittAmberYellow else CockpitSilver,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isThemeMusicPlaying) "TEMA ON" else "TEMA",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (isThemeMusicPlaying) KittAmberYellow else CockpitSilver
                )
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KittCrimsonDim.copy(alpha = 0.65f))
                    .border(1.dp, KittCrimson, RoundedCornerShape(10.dp))
                    .clickable(onClick = onTriggerTurbo)
                    .testTag("dock_turbo_boost_button")
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Acionar Turbo Boost P1",
                    tint = KittAmberYellow,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "BOOST",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = CockpitWhite
                )
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CarbonPanel)
                    .border(1.dp, SteelBorder, RoundedCornerShape(10.dp))
                    .testTag("dock_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Ativar som" else "Silenciar K.I.T.T.",
                    tint = if (isMuted) KittCrimson else CockpitSilver
                )
            }
        }
    }
}
