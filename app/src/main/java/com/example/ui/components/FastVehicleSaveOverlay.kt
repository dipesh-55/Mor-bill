package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun FastVehicleSaveOverlay(
    vehicleInfoText: String = "",
    onFinished: () -> Unit
) {
    // High-speed vehicle animation: Rushes from -250f to +650f in 900ms with fast acceleration
    val speedCarX = remember { Animatable(-240f) }
    var showSuccessBadge by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Vehicle zooms across in high speed
        speedCarX.animateTo(
            targetValue = 680f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
        showSuccessBadge = true
        delay(400) // Brief pause to view success badge
        onFinished()
    }

    val badgeAlpha by animateFloatAsState(
        targetValue = if (showSuccessBadge) 1f else 0f,
        animationSpec = tween(250),
        label = "badge_alpha"
    )

    // Road speed motion lines animation
    val infiniteTransition = rememberInfiniteTransition(label = "speed_lines")
    val roadOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "road_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6050B17))
            .clickable { onFinished() } // Tap anywhere to dismiss instantly
    ) {
        // Wind speed lines & particles rushing in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Horizontal speed streaks
            val streakYPositions = listOf(0.42f, 0.48f, 0.54f, 0.60f, 0.68f)
            streakYPositions.forEachIndexed { i, factor ->
                val streakStartX = (w * ((i * 0.22f + roadOffset * 0.01f) % 1f))
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0x8838BDF8), Color.Transparent)
                    ),
                    start = Offset(streakStartX, h * factor),
                    end = Offset(streakStartX + 180f, h * factor),
                    strokeWidth = 2.5f
                )
            }
        }

        // Central Success Card
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .alpha(badgeAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = EmeraldSuccess,
                modifier = Modifier
                    .size(60.dp)
                    .shadow(16.dp, CircleShape, spotColor = EmeraldSuccess)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = PureWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                modifier = Modifier.shadow(14.dp, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "बिल सफलतापूर्वक सहेजा गया!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )

                    if (vehicleInfoText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = vehicleInfoText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "डेटा स्थानीय व क्लाउड स्टोरेज में सुरक्षित है",
                        fontSize = 11.sp,
                        color = Slate400,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Road Track & Speeding Vehicle
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .offset(y = 120.dp)
                .height(90.dp)
        ) {
            // Speed Road Surface
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset.Zero,
                    size = size
                )
                // Center dashed road lines moving at high speed
                val dashWidth = 50f
                val dashGap = 35f
                var startX = roadOffset % (dashWidth + dashGap)
                while (startX < size.width + dashWidth) {
                    drawLine(
                        color = Color(0xFFFBBF24),
                        start = Offset(startX, size.height * 0.5f),
                        end = Offset(startX + dashWidth, size.height * 0.5f),
                        strokeWidth = 3f
                    )
                    startX += dashWidth + dashGap
                }
            }

            // High-Speed Pickup Truck passing by with slight forward tilt
            Box(
                modifier = Modifier
                    .offset(x = speedCarX.value.dp, y = (-8).dp)
                    .align(Alignment.BottomStart)
                    .rotate(-1.5f) // Subtle aerodynamic forward tilt under heavy acceleration
            ) {
                SpeedingPickupGraphic()
            }
        }
    }
}

/**
 * Visual graphic of CSPDCL pickup truck with motion blur speed trails and dust puffs
 */
@Composable
private fun SpeedingPickupGraphic() {
    Canvas(modifier = Modifier.size(140.dp, 60.dp)) {
        val w = size.width
        val h = size.height

        // Exhaust smoke / dust puff trail behind rear wheels
        drawCircle(
            color = Color(0x44CBD5E1),
            radius = h * 0.16f,
            center = Offset(w * 0.02f, h * 0.76f)
        )
        drawCircle(
            color = Color(0x3394A3B8),
            radius = h * 0.24f,
            center = Offset(-w * 0.10f, h * 0.72f)
        )

        // Forward headlight high beam
        val beamPath = Path().apply {
            moveTo(w * 0.96f, h * 0.55f)
            lineTo(w * 1.80f, h * 0.35f)
            lineTo(w * 1.80f, h * 0.90f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xCCFDE047), Color.Transparent)
            )
        )

        // Main Truck Body (Aerodynamic White)
        val bodyPath = Path().apply {
            moveTo(w * 0.95f, h * 0.72f)
            lineTo(w * 0.95f, h * 0.52f)
            lineTo(w * 0.74f, h * 0.50f)
            lineTo(w * 0.60f, h * 0.28f)
            lineTo(w * 0.35f, h * 0.28f)
            lineTo(w * 0.35f, h * 0.44f)
            lineTo(w * 0.05f, h * 0.44f)
            lineTo(w * 0.05f, h * 0.72f)
            close()
        }
        drawPath(path = bodyPath, color = Color(0xFFF8FAFC))

        // Blue speed stripe
        drawRect(
            color = Color(0xFF1D4ED8),
            topLeft = Offset(w * 0.05f, h * 0.54f),
            size = Size(w * 0.90f, h * 0.07f)
        )

        // Tinted Windshield
        val windowPath = Path().apply {
            moveTo(w * 0.58f, h * 0.32f)
            lineTo(w * 0.71f, h * 0.49f)
            lineTo(w * 0.40f, h * 0.49f)
            lineTo(w * 0.40f, h * 0.32f)
            close()
        }
        drawPath(path = windowPath, color = Color(0xFF38BDF8))

        // Ladder on rear rack
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.08f, h * 0.24f),
            end = Offset(w * 0.55f, h * 0.24f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.08f, h * 0.30f),
            end = Offset(w * 0.55f, h * 0.30f),
            strokeWidth = 3f
        )

        // Blazing yellow headlight
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = h * 0.07f,
            center = Offset(w * 0.94f, h * 0.56f)
        )

        // Red tail light
        drawRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.05f, h * 0.52f),
            size = Size(w * 0.03f, h * 0.10f)
        )

        // High-speed spinning wheels
        drawFastWheel(Offset(w * 0.24f, h * 0.73f), h * 0.16f)
        drawFastWheel(Offset(w * 0.78f, h * 0.73f), h * 0.16f)
    }
}

private fun DrawScope.drawFastWheel(center: Offset, radius: Float) {
    drawCircle(color = Color(0xFF0F172A), radius = radius, center = center)
    // Motion blur spinning rim
    drawCircle(color = Color(0xFFE2E8F0), radius = radius * 0.62f, center = center)
    drawCircle(color = Color(0xFF334155), radius = radius * 0.30f, center = center)
}
