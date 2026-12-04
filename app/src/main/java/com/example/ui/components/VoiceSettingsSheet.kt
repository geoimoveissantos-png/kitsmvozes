package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.voice.SystemVoiceOption
import com.example.model.DefaultVoiceCatalog
import com.example.model.VoiceEngineType
import com.example.model.VoiceProfile
import com.example.ui.theme.AutoCruiseOrange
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
import com.example.ui.theme.NormalCruiseEmerald
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import com.example.ui.theme.TeslaCyanDim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsSheet(
    selectedProfile: VoiceProfile,
    customFishReferenceId: String,
    fishAudioModel: String,
    selectedSystemVoiceName: String?,
    availableSystemVoices: List<SystemVoiceOption>,
    isMuted: Boolean,
    isFishAudioKeyConfigured: Boolean,
    onSelectProfile: (VoiceProfile) -> Unit,
    onUpdateCustomFishRefId: (String) -> Unit,
    onUpdateFishAudioModel: (String) -> Unit,
    onRestoreDefaultFishVoice: () -> Unit,
    onSelectSystemVoice: (String?) -> Unit,
    onToggleMute: () -> Unit,
    onAuditionVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fishRefDraft by remember(customFishReferenceId) { mutableStateOf(customFishReferenceId) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CarbonConsole,
        contentColor = CockpitWhite
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ESTÚDIO DE VOZ • K.I.T.T.",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = CockpitWhite
                        )
                        Text(
                            text = "Escolha entre Voz Neural Local, FishAudio Cloud e Gemini TTS",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CockpitSilver
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_voice_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar seletor de voz",
                            tint = CockpitSilver
                        )
                    }
                }
            }

            // Mute + Audition Header Controls
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CarbonPanel)
                        .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Estado do áudio",
                            tint = if (isMuted) KittCrimson else TeslaCyan
                        )
                        Column {
                            Text(
                                text = if (isMuted) "Áudio Silenciado" else "Saída de Voz Ativa",
                                style = MaterialTheme.typography.titleSmall,
                                color = CockpitWhite
                            )
                            Text(
                                text = selectedProfile.displayName,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = CockpitMuted
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Switch(
                            checked = !isMuted,
                            onCheckedChange = { onToggleMute() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CockpitInk,
                                checkedTrackColor = TeslaCyan
                            ),
                            modifier = Modifier.testTag("voice_mute_switch")
                        )
                    }
                }
            }

            // Audition Button
            item {
                Button(
                    onClick = onAuditionVoice,
                    enabled = !isMuted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KittCrimson,
                        contentColor = CockpitWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("audition_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Testar voz",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TESTAR VOZ DE K.I.T.T.",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Group 1: FishAudio Cloud API (Default)
            item {
                EngineHeader(
                    title = VoiceEngineType.FISH_AUDIO.label,
                    badge = if (isFishAudioKeyConfigured) "CHAVE ATIVA" else "REQUER FISHAUDIO_API_KEY",
                    badgeColor = if (isFishAudioKeyConfigured) TeslaCyan else KittAmberYellow
                )
            }
            items(
                items = DefaultVoiceCatalog.profiles.filter { it.engine == VoiceEngineType.FISH_AUDIO },
                key = { it.id }
            ) { profile ->
                VoiceProfileCard(
                    profile = profile,
                    isSelected = profile.id == selectedProfile.id,
                    onClick = { onSelectProfile(profile) }
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CarbonPanel)
                        .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isFishAudioKeyConfigured) {
                            "FishAudio API conectada via Secrets. Opcional: informe um Reference ID personalizado:"
                        } else {
                            "Para ativar FishAudio em tempo real, adicione FISHAUDIO_API_KEY no painel Secrets do AI Studio. Sem a chave, o app usa voz neural local."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isFishAudioKeyConfigured) CockpitSilver else KittAmberYellow
                    )
                    OutlinedTextField(
                        value = fishRefDraft,
                        onValueChange = {
                            fishRefDraft = it
                            onUpdateCustomFishRefId(it)
                        },
                        label = { Text("FishAudio Reference ID (opcional)") },
                        placeholder = { Text("Padrão: 901b47fa732440ada8237fabbe25b3f7") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TeslaCyan,
                            unfocusedBorderColor = SteelBorder,
                            focusedTextColor = CockpitWhite,
                            unfocusedTextColor = CockpitWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fishaudio_reference_input")
                    )

                    Text(
                        text = "MOTOR DE SÍNTESE FISHAUDIO",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CockpitMuted
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "s3-pro" to "s3-pro (Padrão)",
                            "s2.1-pro" to "s2.1-pro"
                        ).forEach { (modelId, label) ->
                            item {
                                FilterChip(
                                    selected = fishAudioModel == modelId,
                                    onClick = { onUpdateFishAudioModel(modelId) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TeslaCyanDim,
                                        selectedLabelColor = TeslaCyan
                                    )
                                )
                            }
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    fishRefDraft = ""
                                    onRestoreDefaultFishVoice()
                                },
                                label = { Text("Usar Padrão 901b47fa") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = KittCrimsonDim.copy(alpha = 0.45f),
                                    labelColor = CockpitWhite
                                )
                            )
                        }
                    }
                }
            }

            // Group 2: Android Neural Local Profiles
            item {
                Spacer(modifier = Modifier.height(4.dp))
                EngineHeader(
                    title = VoiceEngineType.ANDROID_NEURAL.label,
                    badge = VoiceEngineType.ANDROID_NEURAL.badge,
                    badgeColor = NormalCruiseEmerald
                )
            }
            items(
                items = DefaultVoiceCatalog.profiles.filter { it.engine == VoiceEngineType.ANDROID_NEURAL },
                key = { it.id }
            ) { profile ->
                VoiceProfileCard(
                    profile = profile,
                    isSelected = profile.id == selectedProfile.id,
                    onClick = { onSelectProfile(profile) }
                )
            }

            // System Voice selector when Local TTS is available
            if (availableSystemVoices.isNotEmpty() && selectedProfile.engine == VoiceEngineType.ANDROID_NEURAL) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "TIMBRE INSTALADO NO DISPOSITIVO",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = CockpitMuted
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedSystemVoiceName == null,
                                    onClick = { onSelectSystemVoice(null) },
                                    label = { Text("Padrão PT-BR") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TeslaCyanDim,
                                        selectedLabelColor = TeslaCyan
                                    )
                                )
                            }
                            items(availableSystemVoices, key = { it.name }) { sysVoice ->
                                FilterChip(
                                    selected = selectedSystemVoiceName == sysVoice.name,
                                    onClick = { onSelectSystemVoice(sysVoice.name) },
                                    label = { Text(sysVoice.label, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TeslaCyanDim,
                                        selectedLabelColor = TeslaCyan
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Group 3: Gemini AI Voice (Requires Firebase)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                EngineHeader(
                    title = VoiceEngineType.GEMINI_TTS.label,
                    badge = VoiceEngineType.GEMINI_TTS.badge,
                    badgeColor = AutoCruiseOrange
                )
            }
            items(
                items = DefaultVoiceCatalog.profiles.filter { it.engine == VoiceEngineType.GEMINI_TTS },
                key = { it.id }
            ) { profile ->
                VoiceProfileCard(
                    profile = profile,
                    isSelected = profile.id == selectedProfile.id,
                    onClick = { onSelectProfile(profile) }
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(KittCrimsonDim.copy(alpha = 0.4f))
                        .border(1.dp, KittCrimson.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Nota: Vozes nativas da API Gemini (gemini-3.1-flash-tts-preview) e raciocínio Gemini exigem o Firebase AI Logic habilitado no projeto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CockpitSilver
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun EngineHeader(
    title: String,
    badge: String,
    badgeColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = CockpitSilver
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .border(1.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badge,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = badgeColor
            )
        }
    }
}

@Composable
private fun VoiceProfileCard(
    profile: VoiceProfile,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (profile.engine) {
        VoiceEngineType.ANDROID_NEURAL -> Icons.Default.RecordVoiceOver
        VoiceEngineType.FISH_AUDIO -> Icons.Default.GraphicEq
        VoiceEngineType.GEMINI_TTS -> Icons.Default.AutoAwesome
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CarbonElevated else CarbonPanel)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) TeslaCyan else SteelBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag("voice_profile_${profile.id}")
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = profile.displayName,
            tint = if (isSelected) TeslaCyan else CockpitSilver
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = CockpitWhite
            )
            Text(
                text = profile.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CockpitMuted
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Voz selecionada",
                tint = TeslaCyan
            )
        }
    }
}
