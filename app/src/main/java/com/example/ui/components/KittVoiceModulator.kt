package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CruiseMode
import com.example.model.PodGlowColor
import com.example.model.VehicleSubsystemId
import com.example.ui.theme.AutoCruiseDim
import com.example.ui.theme.AutoCruiseOrange
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CockpitInk
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.CockpitSilver
import com.example.ui.theme.KittAmberDim
import com.example.ui.theme.KittAmberYellow
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.KittCrimsonDim
import com.example.ui.theme.KittCrimsonGlow
import com.example.ui.theme.NormalCruiseDim
import com.example.ui.theme.NormalCruiseGreen
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PursuitBlue
import com.example.ui.theme.PursuitDim
import com.example.ui.theme.PursuitElectric
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import com.example.ui.theme.TeslaCyanDim
import kotlin.math.abs

/**
 * Faithful recreation of the iconic Knight Rider Voice Modulator, flanking AIR/OIL/S1/S2/P1..P4 pods,
 * and AUTO CRUISE / NORMAL CRUISE / PURSUIT mode stack, enhanced with Tesla glass-cockpit luminescence.
 */
@Composable
fun KittCenterConsole(
    cruiseMode: CruiseMode,
    activeSubsystems: Set<VehicleSubsystemId>,
    modulatorLevels: FloatArray,
    isSpeaking: Boolean,
    isListening: Boolean,
    onSelectCruiseMode: (CruiseMode) -> Unit,
    onToggleSubsystem: (VehicleSubsystemId) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CarbonConsole, CarbonPanel.copy(alpha = 0.92f), CarbonConsole)
                )
            )
            .border(1.dp, SteelBorder, RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper + Lower Pods Flanking the 3-Column Red LED Voice Box & Cruise Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Pod Column: AIR, OIL, P1, P2
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KittPillPod(
                    subsystem = VehicleSubsystemId.AIR,
                    isActive = VehicleSubsystemId.AIR in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.AIR) }
                )
                KittPillPod(
                    subsystem = VehicleSubsystemId.OIL,
                    isActive = VehicleSubsystemId.OIL in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.OIL) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                KittPillPod(
                    subsystem = VehicleSubsystemId.P1_TURBO_BOOST,
                    isActive = VehicleSubsystemId.P1_TURBO_BOOST in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.P1_TURBO_BOOST) }
                )
                KittPillPod(
                    subsystem = VehicleSubsystemId.P2_SKI_MODE,
                    isActive = VehicleSubsystemId.P2_SKI_MODE in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.P2_SKI_MODE) }
                )
            }

            // Center Stack: 3-Column Voice Box + AUTO CRUISE / NORMAL CRUISE / PURSUIT
            Column(
                modifier = Modifier.weight(1.45f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KittVoiceBarsEqualizer(
                    levels = modulatorLevels,
                    isSpeaking = isSpeaking,
                    isListening = isListening
                )

                Spacer(modifier = Modifier.height(2.dp))

                KittCruiseModeButton(
                    mode = CruiseMode.AUTO_CRUISE,
                    isSelected = cruiseMode == CruiseMode.AUTO_CRUISE,
                    activeColor = AutoCruiseOrange,
                    dimColor = AutoCruiseDim,
                    onClick = { onSelectCruiseMode(CruiseMode.AUTO_CRUISE) }
                )
                KittCruiseModeButton(
                    mode = CruiseMode.NORMAL_CRUISE,
                    isSelected = cruiseMode == CruiseMode.NORMAL_CRUISE,
                    activeColor = NormalCruiseGreen,
                    dimColor = NormalCruiseDim,
                    onClick = { onSelectCruiseMode(CruiseMode.NORMAL_CRUISE) }
                )
                KittCruiseModeButton(
                    mode = CruiseMode.PURSUIT,
                    isSelected = cruiseMode == CruiseMode.PURSUIT,
                    activeColor = PursuitElectric,
                    dimColor = PursuitDim,
                    onClick = { onSelectCruiseMode(CruiseMode.PURSUIT) }
                )
            }

            // Right Pod Column: S1, S2, P3, P4
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KittPillPod(
                    subsystem = VehicleSubsystemId.S1,
                    isActive = VehicleSubsystemId.S1 in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.S1) }
                )
                KittPillPod(
                    subsystem = VehicleSubsystemId.S2,
                    isActive = VehicleSubsystemId.S2 in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.S2) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                KittPillPod(
                    subsystem = VehicleSubsystemId.P3_MICRO_JAM,
                    isActive = VehicleSubsystemId.P3_MICRO_JAM in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.P3_MICRO_JAM) }
                )
                KittPillPod(
                    subsystem = VehicleSubsystemId.P4_SUPER_PURSUIT,
                    isActive = VehicleSubsystemId.P4_SUPER_PURSUIT in activeSubsystems,
                    onClick = { onToggleSubsystem(VehicleSubsystemId.P4_SUPER_PURSUIT) }
                )
            }
        }
    }
}

@Composable
fun KittVoiceBarsEqualizer(
    levels: FloatArray,
    isSpeaking: Boolean,
    isListening: Boolean,
    modifier: Modifier = Modifier
) {
    val leftTarget = levels.getOrElse(0) { 0.1f }
    val centerTarget = levels.getOrElse(1) { 0.15f }
    val rightTarget = levels.getOrElse(2) { 0.1f }

    val leftLevel by animateFloatAsState(
        targetValue = leftTarget,
        animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing),
        label = "leftMod"
    )
    val centerLevel by animateFloatAsState(
        targetValue = centerTarget,
        animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing),
        label = "centerMod"
    )
    val rightLevel by animateFloatAsState(
        targetValue = rightTarget,
        animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing),
        label = "rightMod"
    )

    val activeAccent = if (isListening && !isSpeaking) TeslaCyan else KittCrimson
    val activeGlow = if (isListening && !isSpeaking) TeslaCyan else KittCrimsonGlow
    val dimLed = if (isListening && !isSpeaking) TeslaCyanDim else KittCrimsonDim

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF040508))
            .border(
                width = 1.dp,
                color = if (isSpeaking || isListening) activeAccent.copy(alpha = 0.65f) else SteelBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .drawBehind {
                if (isSpeaking || isListening) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(activeGlow.copy(alpha = 0.28f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }

                val barGap = 2.5.dp.toPx()
                val colGap = 7.dp.toPx()
                val colWidth = ((size.width * 0.56f) - (colGap * 2f)) / 3f
                val totalColsWidth = colWidth * 3f + colGap * 2f
                val startX = (size.width - totalColsWidth) / 2f

                val maxSegments = 15
                val sideSegments = 9
                val segmentHeight = (size.height - 20.dp.toPx() - (maxSegments - 1) * barGap) / maxSegments
                val centerTop = 10.dp.toPx()

                fun drawColumn(colIndex: Int, segCount: Int, level: Float) {
                    val x = startX + colIndex * (colWidth + colGap)
                    val offsetSegs = (maxSegments - segCount) / 2f
                    val colTop = centerTop + offsetSegs * (segmentHeight + barGap)
                    val centerSeg = (segCount - 1) / 2f
                    val litHalfSpan = (level * (segCount / 2f)).coerceAtLeast(if (colIndex == 1) 0.6f else 0.3f)

                    for (i in 0 until segCount) {
                        val distFromCenter = abs(i - centerSeg)
                        val isLit = distFromCenter <= litHalfSpan
                        val y = colTop + i * (segmentHeight + barGap)

                        if (isLit) {
                            drawRoundRect(
                                color = activeGlow.copy(alpha = 0.34f),
                                topLeft = Offset(x - 2.dp.toPx(), y - 1.dp.toPx()),
                                size = Size(colWidth + 4.dp.toPx(), segmentHeight + 2.dp.toPx()),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }
                        drawRoundRect(
                            color = if (isLit) activeAccent else dimLed.copy(alpha = 0.45f),
                            topLeft = Offset(x, y),
                            size = Size(colWidth, segmentHeight),
                            cornerRadius = CornerRadius(2.dp.toPx())
                        )
                    }
                }

                drawColumn(colIndex = 0, segCount = sideSegments, level = leftLevel)
                drawColumn(colIndex = 1, segCount = maxSegments, level = centerLevel)
                drawColumn(colIndex = 2, segCount = sideSegments, level = rightLevel)
            }
    )
}

@Composable
fun KittPillPod(
    subsystem: VehicleSubsystemId,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
        targetValue = if (isActive) activeColor else dimBg.copy(alpha = 0.52f),
        animationSpec = spring(),
        label = "podBg_${subsystem.name}"
    )
    val textColor by animateColorAsState(
        targetValue = if (isActive) CockpitInk else CockpitSilver.copy(alpha = 0.7f),
        animationSpec = spring(),
        label = "podText_${subsystem.name}"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .drawBehind {
                if (isActive) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(activeColor.copy(alpha = 0.48f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.78f
                        ),
                        cornerRadius = CornerRadius(24.dp.toPx())
                    )
                }
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isActive) activeColor else SteelBorder.copy(alpha = 0.75f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("pod_${subsystem.name.lowercase()}")
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = subsystem.codeLabel,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = textColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun KittCruiseModeButton(
    mode: CruiseMode,
    isSelected: Boolean,
    activeColor: Color,
    dimColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else dimColor.copy(alpha = 0.55f),
        animationSpec = spring(),
        label = "modeBg_${mode.name}"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) CockpitInk else CockpitMuted,
        animationSpec = spring(),
        label = "modeText_${mode.name}"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .drawBehind {
                if (isSelected) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(activeColor.copy(alpha = 0.55f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.85f
                        ),
                        cornerRadius = CornerRadius(14.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) activeColor else SteelBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .testTag("mode_${mode.name.lowercase()}")
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mode.displayTitle,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            color = contentColor,
            textAlign = TextAlign.Center
        )
    }
}
