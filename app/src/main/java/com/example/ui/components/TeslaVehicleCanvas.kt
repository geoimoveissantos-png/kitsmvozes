package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CruiseMode
import com.example.model.VehicleSubsystemId
import com.example.model.VehicleTelemetry
import com.example.ui.theme.AutoCruiseOrange
import com.example.ui.theme.CarbonConsole
import com.example.ui.theme.CockpitMuted
import com.example.ui.theme.CockpitSilver
import com.example.ui.theme.CockpitWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KittAmberYellow
import com.example.ui.theme.KittCrimson
import com.example.ui.theme.KittCrimsonDim
import com.example.ui.theme.KittCrimsonGlow
import com.example.ui.theme.NormalCruiseGreen
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PursuitElectric
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TeslaCyan
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Tesla Autopilot Driving Visualization fused with K.I.T.T. top-down Pontiac Trans Am silhouette,
 * sweeping crimson front Cylon scanner, radar perimeter arcs, Turbo Boost thrusters, and Ski Mode tilt.
 */
@Composable
fun TeslaVehicleCanvas(
    cruiseMode: CruiseMode,
    telemetry: VehicleTelemetry,
    activeSubsystems: Set<VehicleSubsystemId>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "kittCanvas")

    val scannerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (cruiseMode == CruiseMode.PURSUIT) 900 else 1700,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "scannerPhase"
    )

    val roadDashOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    telemetry.turboBoostTimerSec > 0 -> 210
                    cruiseMode == CruiseMode.PURSUIT -> 320
                    cruiseMode == CruiseMode.AUTO_CRUISE -> 550
                    else -> 820
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "roadDash"
    )

    val skiTiltAnimated by animateFloatAsState(
        targetValue = telemetry.skiModeTiltDeg,
        animationSpec = spring(),
        label = "skiTilt"
    )

    val radarActive = VehicleSubsystemId.RADAR in activeSubsystems || VehicleSubsystemId.S2 in activeSubsystems
    val microJamActive = VehicleSubsystemId.P3_MICRO_JAM in activeSubsystems
    val turboActive = telemetry.turboBoostTimerSec > 0
    val superPursuitActive = VehicleSubsystemId.P4_SUPER_PURSUIT in activeSubsystems

    val modeAccent = when (cruiseMode) {
        CruiseMode.NORMAL_CRUISE -> NormalCruiseGreen
        CruiseMode.AUTO_CRUISE -> AutoCruiseOrange
        CruiseMode.PURSUIT -> PursuitElectric
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070A10), CarbonConsole, Color(0xFF07090E))
                )
            )
            .border(1.dp, SteelBorder, RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Perspective Tesla Highway Lane Lines
            val horizonY = h * 0.08f
            val laneHalfTop = w * 0.11f
            val laneHalfBottom = w * 0.34f
            val outerHalfTop = w * 0.24f
            val outerHalfBottom = w * 0.56f

            val laneColor = if (cruiseMode == CruiseMode.AUTO_CRUISE) TeslaCyan else modeAccent.copy(alpha = 0.55f)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 22f), -roadDashOffset)

            // Left & right inner lane markers
            drawLine(
                color = laneColor,
                start = Offset(cx - laneHalfTop, horizonY),
                end = Offset(cx - laneHalfBottom, h),
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = dashEffect
            )
            drawLine(
                color = laneColor,
                start = Offset(cx + laneHalfTop, horizonY),
                end = Offset(cx + laneHalfBottom, h),
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = dashEffect
            )

            // Outer road boundaries
            drawLine(
                color = SteelBorder.copy(alpha = 0.7f),
                start = Offset(cx - outerHalfTop, horizonY),
                end = Offset(cx - outerHalfBottom, h),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = SteelBorder.copy(alpha = 0.7f),
                start = Offset(cx + outerHalfTop, horizonY),
                end = Offset(cx + outerHalfBottom, h),
                strokeWidth = 1.5.dp.toPx()
            )

            // Tesla Autopilot blue/cyan center path ribbon when AUTO_CRUISE is active
            if (cruiseMode == CruiseMode.AUTO_CRUISE || cruiseMode == CruiseMode.PURSUIT) {
                val pathRibbon = Path().apply {
                    moveTo(cx - laneHalfTop * 0.38f, horizonY + 12.dp.toPx())
                    lineTo(cx + laneHalfTop * 0.38f, horizonY + 12.dp.toPx())
                    lineTo(cx + laneHalfBottom * 0.32f, h * 0.72f)
                    lineTo(cx - laneHalfBottom * 0.32f, h * 0.72f)
                    close()
                }
                drawPath(
                    path = pathRibbon,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, laneColor.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
            }

            // Radar Blips (Adjacent Traffic)
            if (radarActive) {
                telemetry.radarBlips.forEach { blip ->
                    val progress = blip.distanceProgress.coerceIn(0f, 1f)
                    val yPos = horizonY + (h * 0.78f - horizonY) * progress
                    val laneSpread = laneHalfTop + (laneHalfBottom - laneHalfTop) * progress
                    val xPos = cx + blip.laneOffset * laneSpread * 1.15f
                    val carW = 16.dp.toPx() + progress * 14.dp.toPx()
                    val carH = 26.dp.toPx() + progress * 20.dp.toPx()
                    val blipColor = if (blip.isThreat) KittCrimson else TeslaCyan.copy(alpha = 0.65f)

                    drawRoundRect(
                        color = blipColor.copy(alpha = 0.28f),
                        topLeft = Offset(xPos - carW / 2f, yPos - carH / 2f),
                        size = Size(carW, carH),
                        cornerRadius = CornerRadius(5.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = blipColor,
                        radius = 3.dp.toPx(),
                        center = Offset(xPos, yPos)
                    )
                }
            }

            // K.I.T.T. Car Center Coordinates
            val carW = (w * 0.25f).coerceIn(72.dp.toPx(), 116.dp.toPx())
            val carH = carW * 1.92f
            val carCy = h * 0.62f
            val carTop = carCy - carH / 2f
            val carLeft = cx - carW / 2f

            // Radar Sweep Arc Ahead of KITT
            if (radarActive) {
                val sweepColor = if (cruiseMode == CruiseMode.PURSUIT) KittCrimson else TeslaCyan
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(sweepColor.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(cx, carTop),
                        radius = carH * 1.15f
                    ),
                    startAngle = 225f,
                    sweepAngle = 90f,
                    useCenter = true,
                    topLeft = Offset(cx - carH * 0.85f, carTop - carH * 0.85f),
                    size = Size(carH * 1.7f, carH * 1.7f)
                )
            }

            // Micro-Jam ECM Pulsing Perimeter Ring
            if (microJamActive) {
                val jamRadius = carH * (0.62f + 0.08f * sin(scannerPhase))
                drawCircle(
                    color = KittAmberYellow.copy(alpha = 0.35f),
                    radius = jamRadius,
                    center = Offset(cx, carCy),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                )
            }

            rotate(degrees = skiTiltAnimated, pivot = Offset(cx, carCy)) {
                // Car Chassis Silhouette (Trans Am inspired wedge nose & flared fenders)
                val bodyPath = Path().apply {
                    moveTo(cx - carW * 0.36f, carTop + carH * 0.04f)
                    lineTo(cx + carW * 0.36f, carTop + carH * 0.04f)
                    lineTo(cx + carW * 0.50f, carTop + carH * 0.24f)
                    lineTo(cx + carW * 0.48f, carTop + carH * 0.82f)
                    lineTo(cx + carW * 0.40f, carTop + carH * 0.98f)
                    lineTo(cx - carW * 0.40f, carTop + carH * 0.98f)
                    lineTo(cx - carW * 0.48f, carTop + carH * 0.82f)
                    lineTo(cx - carW * 0.50f, carTop + carH * 0.24f)
                    close()
                }

                // Chassis fill & metallic outline
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1D2432), Color(0xFF0B0E14), Color(0xFF161C26))
                    )
                )
                drawPath(
                    path = bodyPath,
                    color = if (superPursuitActive) PursuitElectric else CockpitSilver.copy(alpha = 0.7f),
                    style = Stroke(width = 1.6.dp.toPx())
                )

                // T-Top Glass Roof & Windshield
                drawRoundRect(
                    color = Color(0xFF070A10),
                    topLeft = Offset(cx - carW * 0.33f, carTop + carH * 0.34f),
                    size = Size(carW * 0.66f, carH * 0.36f),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                drawLine(
                    color = TeslaCyan.copy(alpha = 0.35f),
                    start = Offset(cx, carTop + carH * 0.44f),
                    end = Offset(cx, carTop + carH * 0.64f),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Super Pursuit Aero-Fins when P4 is active
                if (superPursuitActive) {
                    drawLine(
                        color = PursuitElectric,
                        start = Offset(carLeft - 4.dp.toPx(), carTop + carH * 0.78f),
                        end = Offset(carLeft + 4.dp.toPx(), carTop + carH * 0.96f),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawLine(
                        color = PursuitElectric,
                        start = Offset(carLeft + carW + 4.dp.toPx(), carTop + carH * 0.78f),
                        end = Offset(carLeft + carW - 4.dp.toPx(), carTop + carH * 0.96f),
                        strokeWidth = 3.dp.toPx()
                    )
                }

                // Iconic K.I.T.T. Front Sweeping Red Scanner Bar
                val scannerWidth = carW * 0.62f
                val scannerY = carTop + carH * 0.07f
                val normSweep = (sin(scannerPhase) + 1f) / 2f
                val dotX = (cx - scannerWidth / 2f) + scannerWidth * normSweep

                drawLine(
                    color = KittCrimsonDim,
                    start = Offset(cx - scannerWidth / 2f, scannerY),
                    end = Offset(cx + scannerWidth / 2f, scannerY),
                    strokeWidth = 4.dp.toPx()
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(KittCrimsonGlow, KittCrimson, Color.Transparent),
                        center = Offset(dotX, scannerY),
                        radius = 18.dp.toPx()
                    ),
                    radius = 18.dp.toPx(),
                    center = Offset(dotX, scannerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.6.dp.toPx(),
                    center = Offset(dotX, scannerY)
                )

                // Rear Taillights
                drawLine(
                    color = KittCrimson,
                    start = Offset(cx - carW * 0.36f, carTop + carH * 0.96f),
                    end = Offset(cx + carW * 0.36f, carTop + carH * 0.96f),
                    strokeWidth = 3.dp.toPx()
                )

                // Turbo Boost Rear Exhaust Flames when P1 fires!
                if (turboActive) {
                    val flameLen = 28.dp.toPx() + 12.dp.toPx() * abs(sin(scannerPhase * 2f))
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(KittAmberYellow, KittCrimson, Color.Transparent),
                            startY = carTop + carH * 0.97f,
                            endY = carTop + carH * 0.97f + flameLen
                        ),
                        topLeft = Offset(cx - carW * 0.28f, carTop + carH * 0.97f),
                        size = Size(carW * 0.22f, flameLen)
                    )
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(KittAmberYellow, KittCrimson, Color.Transparent),
                            startY = carTop + carH * 0.97f,
                            endY = carTop + carH * 0.97f + flameLen
                        ),
                        topLeft = Offset(cx + carW * 0.06f, carTop + carH * 0.97f),
                        size = Size(carW * 0.22f, flameLen)
                    )
                }
            }
        }

        // Top-Left Tesla Speedometer + Gear Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${telemetry.speedKmh}",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = CockpitWhite
                    )
                    Text(
                        text = "KM/H",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = CockpitMuted,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = "RPM ${telemetry.rpm} • ${telemetry.boostBar} BAR",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = modeAccent
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("P", "R", "N", "D").forEach { gear ->
                        val isActiveGear = gear == telemetry.gear
                        Text(
                            text = gear,
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isActiveGear) CockpitWhite else CockpitMuted.copy(alpha = 0.5f)
                        )
                    }
                }
                Text(
                    text = if (turboActive) "TURBO BOOST!" else cruiseMode.shortTitle,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (turboActive) KittCrimsonGlow else modeAccent
                )
                Text(
                    text = "BAT ${telemetry.batteryPercent}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = CockpitSilver
                )
            }
        }
    }
}
