package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VoiceActionModule
import com.example.ui.theme.AutoCruiseOrange
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CockpitInk
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.CockpitSilver
import com.example.ui.theme.CockpitWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KittAmberYellow
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.NormalCruiseEmerald
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PursuitElectric
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan

/**
 * 6 illuminated voice & touch action module buttons:
 * 01 Módulo Segurança, 02 Módulo Limpeza, 03 Módulo Chuva,
 * 04 Módulo Posto, 05 Módulo Policial, 06 Módulo Pédebreque.
 */
@Composable
fun VoiceActionModulesGrid(
    activeModule: VoiceActionModule?,
    onActivateModule: (VoiceActionModule) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = VoiceActionModule.entries.chunked(2)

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
                text = "MÓDULOS DE COMANDO & ÁUDIO",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = CockpitSilver
            )
            Text(
                text = activeModule?.let { "TOCANDO ${it.code}" } ?: "TOQUE OU FALE",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = if (activeModule != null) KittAmberYellow else TeslaCyan
            )
        }

        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { module ->
                    VoiceActionModuleButton(
                        module = module,
                        isPlaying = activeModule == module,
                        onClick = { onActivateModule(module) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceActionModuleButton(
    module: VoiceActionModule,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (module) {
        VoiceActionModule.SEGURANCA -> KittCrimson
        VoiceActionModule.LIMPEZA -> KittAmberYellow
        VoiceActionModule.CHUVA -> TeslaCyan
        VoiceActionModule.POSTO -> NormalCruiseEmerald
        VoiceActionModule.POLICIAL -> PursuitElectric
        VoiceActionModule.PEDEBREQUE -> AutoCruiseOrange
    }

    val icon = when (module) {
        VoiceActionModule.SEGURANCA -> Icons.Default.Security
        VoiceActionModule.LIMPEZA -> Icons.Default.CleaningServices
        VoiceActionModule.CHUVA -> Icons.Default.WaterDrop
        VoiceActionModule.POSTO -> Icons.Default.LocalGasStation
        VoiceActionModule.POLICIAL -> Icons.Default.LocalPolice
        VoiceActionModule.PEDEBREQUE -> Icons.Default.Warning
    }

    val containerBg by animateColorAsState(
        targetValue = if (isPlaying) accentColor else CarbonPanel,
        animationSpec = spring(),
        label = "modBg_${module.name}"
    )
    val primaryText by animateColorAsState(
        targetValue = if (isPlaying) CockpitInk else CockpitWhite,
        animationSpec = spring(),
        label = "modTxt_${module.name}"
    )
    val secondaryText by animateColorAsState(
        targetValue = if (isPlaying) CockpitInk.copy(alpha = 0.85f) else CockpitMuted,
        animationSpec = spring(),
        label = "modSub_${module.name}"
    )

    Row(
        modifier = modifier
            .heightIn(min = 58.dp)
            .drawBehind {
                if (isPlaying) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.45f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.72f
                        ),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(12.dp))
            .background(containerBg)
            .border(
                width = if (isPlaying) 1.5.dp else 1.dp,
                color = if (isPlaying) accentColor else accentColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag("action_module_${module.name.lowercase()}")
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isPlaying) CockpitInk.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = module.title,
                tint = if (isPlaying) CockpitInk else accentColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${module.code} • ${module.title}",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isPlaying) "TOCANDO ÁUDIO..." else module.subtitle,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.5.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
