package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CruiseMode
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KittAmberWarm
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.KittCrimsonDim
import com.example.ui.theme.KittCrimsonGlow
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import kotlin.math.abs
import kotlin.math.pow

private const val SCANNER_CELL_COUNT = 8

/**
 * Authentic 8-cell halogen Knight Rider Anamorphic Equalizer / Surveillance Scanner Bar.
 * Models constant-velocity left-right sweeping with directional incandescent filament persistence,
 * smoked-acrylic lens housing, and dynamic speed/glow response to Pursuit, S1/S2, and voice state.
 */
@Composable
fun KittTopScannerBar(
    cruiseMode: CruiseMode,
    isScannerActive: Boolean,
    isSurveillanceLock: Boolean,
    isTurboActive: Boolean,
    isSpeaking: Boolean,
    isListening: Boolean,
    onToggleScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val halfCycleDurationMs = when {
        isTurboActive -> 440
        cruiseMode == CruiseMode.PURSUIT -> 560
        isSurveillanceLock || isSpeaking -> 760
        cruiseMode == CruiseMode.AUTO_CRUISE -> 920
        else -> 1120
    }

    val infiniteTransition = rememberInfiniteTransition(label = "kittHalogenScanner")
    // 0f -> 1f -> 0f linear sweep matches the classic mechanical/electronic timing relay in the 1982 Trans Am
    val sweepCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = halfCycleDurationMs * 2, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scannerSweepCycle"
    )

    val movingRight = sweepCycle <= 1f
    val normalizedPos = if (movingRight) sweepCycle else 2f - sweepCycle
    val headIndex = normalizedPos * (SCANNER_CELL_COUNT - 1)

    val coreColor = if (isListening && !isSpeaking) TeslaCyan else KittCrimson
    val glowColor = if (isListening && !isSpeaking) TeslaCyan else KittCrimsonGlow
    val filamentWarmColor = if (isListening && !isSpeaking) Color.White else KittAmberWarm

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clickable(onClick = onToggleScanner)
            .testTag("top_surveillance_scanner_bar"),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    isTurboActive -> "VARREDURA CRÍTICA • TURBO"
                    isSurveillanceLock -> "VIGILÂNCIA 360° • S2 LOCK"
                    isScannerActive -> "SCANNER DE VIGILÂNCIA • S1 ATIVO"
                    else -> "SCANNER DE VIGILÂNCIA • STANDBY"
                },
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = if (isScannerActive || isSurveillanceLock) glowColor else CockpitMuted
            )
            Text(
                text = "CÉLULA ${(headIndex.toInt() + 1)}/8",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                color = if (isScannerActive || isSurveillanceLock) glowColor.copy(alpha = 0.85f) else CockpitMuted
            )
        }

        // Smoked Acrylic Scanner Hood Bezel + 8 Halogen Cells + Bloom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .drawBehind {
                    if (isScannerActive || isSurveillanceLock || isTurboActive) {
                        val centerX = (size.width * 0.06f) + (size.width * 0.88f) * normalizedPos
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = 0.42f), Color.Transparent),
                                center = Offset(centerX, size.height / 2f),
                                radius = size.width * 0.24f
                            )
                        )
                    }
                }
                .clip(RoundedCornerShape(8.dp))
                .background(ObsidianVoid)
                .border(
                    width = 1.dp,
                    color = if (isScannerActive || isSurveillanceLock) coreColor.copy(alpha = 0.55f) else SteelBorder,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 5.dp, vertical = 4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gap = 4.dp.toPx()
                val totalGap = gap * (SCANNER_CELL_COUNT - 1)
                val cellW = (size.width - totalGap) / SCANNER_CELL_COUNT
                val cellH = size.height
                val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                val baseIntensity = if (isScannerActive || isSurveillanceLock || isTurboActive) 1.0f else 0.35f

                for (i in 0 until SCANNER_CELL_COUNT) {
                    val x = i * (cellW + gap)
                    val signedDelta = i.toFloat() - headIndex
                    val dist = abs(signedDelta)

                    // Directional halogen persistence: trailing cells behind the sweep keep warm afterglow
                    val isTrailingCell = if (movingRight) signedDelta < 0f else signedDelta > 0f
                    val trailReach = if (isTrailingCell) 3.1f else 0.95f
                    val normalizedGlow = (1f - (dist / trailReach)).coerceIn(0f, 1f).pow(1.65f) * baseIntensity

                    // Unlit smoked lens base
                    drawRoundRect(
                        color = KittCrimsonDim.copy(alpha = 0.36f),
                        topLeft = Offset(x, 0f),
                        size = Size(cellW, cellH),
                        cornerRadius = corner
                    )

                    if (normalizedGlow > 0.02f) {
                        // Outer lens crimson saturation
                        drawRoundRect(
                            color = coreColor.copy(alpha = (normalizedGlow * 0.96f).coerceIn(0f, 1f)),
                            topLeft = Offset(x, 0f),
                            size = Size(cellW, cellH),
                            cornerRadius = corner
                        )

                        // Inner incandescent halogen filament hot spot on leading cell(s)
                        if (normalizedGlow > 0.45f) {
                            val hotAlpha = ((normalizedGlow - 0.45f) / 0.55f).coerceIn(0f, 1f)
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = hotAlpha * 0.88f),
                                        filamentWarmColor.copy(alpha = hotAlpha * 0.72f),
                                        glowColor.copy(alpha = hotAlpha * 0.5f),
                                        Color.Transparent
                                    ),
                                    center = Offset(x + cellW / 2f, cellH / 2f),
                                    radius = cellW * 0.75f
                                ),
                                topLeft = Offset(x, 0f),
                                size = Size(cellW, cellH),
                                cornerRadius = corner
                            )
                        }
                    }

                    // Subtle glossy upper bezel reflection line on each optical lens
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f + normalizedGlow * 0.18f),
                        start = Offset(x + 2.dp.toPx(), 1.5.dp.toPx()),
                        end = Offset(x + cellW - 2.dp.toPx(), 1.5.dp.toPx()),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
            }
        }
    }
}
