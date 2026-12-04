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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CruiseMode
import com.example.model.PodGlowColor
import com.example.model.PodGroup
import com.example.model.VehicleSubsystemId
import com.example.model.VehicleTelemetry
import com.example.ui.theme.AutoCruiseOrange
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CockpitInk
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.CockpitSilver
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KittAmberDim
import com.example.ui.theme.KittAmberYellow
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.KittCrimsonDim
import com.example.ui.theme.NormalCruiseEmerald
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PursuitElectric
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import com.example.ui.theme.TeslaCyanDim

/**
 * Classic Season 1/2 KITT Telemetry Console (ALT, OIL PRESS, OIL TEMP, EGT, FUEL / AUX, SAT COMM, ACC, RADAR, MPI)
 * paired with the vertical 3-segment mode power meter.
 */
@Composable
fun TelemetryPodsBank(
    cruiseMode: CruiseMode,
    activeSubsystems: Set<VehicleSubsystemId>,
    telemetry: VehicleTelemetry,
    metricProvider: (VehicleSubsystemId, VehicleTelemetry) -> String,
    onToggleSubsystem: (VehicleSubsystemId) -> Unit,
    modifier: Modifier = Modifier
) {
    val leftBank = VehicleSubsystemId.entries.filter { it.group == PodGroup.DIAG_LEFT }
    val rightBank = VehicleSubsystemId.entries.filter { it.group == PodGroup.DIAG_RIGHT }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CarbonConsole)
            .border(1.dp, SteelBorder, RoundedCornerShape(18.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leftBank.forEach { sub ->
                DiagnosticLedPod(
                    subsystem = sub,
                    metricText = metricProvider(sub, telemetry),
                    isActive = sub in activeSubsystems,
                    onClick = { onToggleSubsystem(sub) }
                )
            }
        }

        // Center 3-tier vertical power meter (faithful to GIF #3)
        VerticalPowerMeterBar(
            cruiseMode = cruiseMode,
            turboActive = telemetry.turboBoostTimerSec > 0
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rightBank.forEach { sub ->
                DiagnosticLedPod(
                    subsystem = sub,
                    metricText = metricProvider(sub, telemetry),
                    isActive = sub in activeSubsystems,
                    onClick = { onToggleSubsystem(sub) }
                )
            }
        }
    }
}

@Composable
private fun DiagnosticLedPod(
    subsystem: VehicleSubsystemId,
    metricText: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val activeColor = when (subsystem.glowColor) {
        PodGlowColor.AMBER_YELLOW -> KittAmberYellow
        PodGlowColor.CRIMSON_RED -> KittCrimson
        PodGlowColor.ELECTRIC_CYAN -> TeslaCyan
    }
    val dimBg = when (subsystem.glowColor) {
        PodGlowColor.AMBER_YELLOW -> KittAmberDim
        PodGlowColor.CRIMSON_RED -> KittCrimsonDim
        PodGlowColor.ELECTRIC_CYAN -> TeslaCyanDim
    }

    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeColor else dimBg.copy(alpha = 0.45f),
        animationSpec = spring(),
        label = "diagBg_${subsystem.name}"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isActive) CockpitInk else CockpitMuted,
        animationSpec = spring(),
        label = "diagTxt_${subsystem.name}"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .drawBehind {
                if (isActive) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(activeColor.copy(alpha = 0.35f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.7f
                        ),
                        cornerRadius = CornerRadius(10.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isActive) activeColor else SteelBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .testTag("diag_${subsystem.name.lowercase()}")
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = subsystem.codeLabel,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = metricText,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = if (isActive) CockpitInk.copy(alpha = 0.85f) else CockpitSilver.copy(alpha = 0.65f),
            maxLines = 1,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun VerticalPowerMeterBar(
    cruiseMode: CruiseMode,
    turboActive: Boolean
) {
    val normalLit = true
    val autoLit = cruiseMode == CruiseMode.AUTO_CRUISE || cruiseMode == CruiseMode.PURSUIT || turboActive
    val pursuitLit = cruiseMode == CruiseMode.PURSUIT || turboActive

    Column(
        modifier = Modifier
            .width(18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(CarbonPanel)
            .border(1.dp, SteelBorder, RoundedCornerShape(8.dp))
            .padding(3.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top tier (Normal)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (normalLit) NormalCruiseEmerald else Color(0xFF1A2220))
        )
        // Middle tier (Auto)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (autoLit) AutoCruiseOrange else Color(0xFF231B14))
        )
        // Bottom tier (Pursuit / Turbo)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (pursuitLit) PursuitElectric else Color(0xFF161C2C))
        )
    }
}
