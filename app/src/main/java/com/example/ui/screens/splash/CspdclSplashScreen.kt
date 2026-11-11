package com.example.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun CspdclSplashScreen(
    onFinished: () -> Unit
) {
    // Auto-dismiss after 3.2 seconds or user tap
    LaunchedEffect(Unit) {
        delay(3200)
        onFinished()
    }

    // Step-by-step letter appearance states:
    // Order: C -> ⚡ (Thunderbolt) -> P -> D -> C -> L -> "VEHICLE BILLING SYSTEM"
    var showC1 by remember { mutableStateOf(false) }
    var showThunder by remember { mutableStateOf(false) }
    var showP by remember { mutableStateOf(false) }
    var showD by remember { mutableStateOf(false) }
    var showC2 by remember { mutableStateOf(false) }
    var showL by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        showC1 = true
        delay(300)
        showThunder = true
        delay(300)
        showP = true
        delay(250)
        showD = true
        delay(250)
        showC2 = true
        delay(250)
        showL = true
        delay(300)
        showSubtitle = true
    }

    // Animated scales & alphas for each sequential character
    val animC1Scale by animateFloatAsState(
        targetValue = if (showC1) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_c1"
    )
    val animThunderScale by animateFloatAsState(
        targetValue = if (showThunder) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "anim_thunder"
    )
    val animPScale by animateFloatAsState(
        targetValue = if (showP) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_p"
    )
    val animDScale by animateFloatAsState(
        targetValue = if (showD) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_d"
    )
    val animC2Scale by animateFloatAsState(
        targetValue = if (showC2) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_c2"
    )
    val animLScale by animateFloatAsState(
        targetValue = if (showL) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "anim_l"
    )
    val animSubtitleAlpha by animateFloatAsState(
        targetValue = if (showSubtitle) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing),
        label = "anim_sub"
    )

    // Continuous electric crackle / lightning strike flicker
    val infiniteTransition = rememberInfiniteTransition(label = "thunder_pulse")

    // Rapid lightning crackle animation (sharp stroboscopic flashes like real lightning)
    val lightningFlash by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 650
                0.80f at 0
                0.15f at 60
                1.00f at 100 // Sharp primary flash
                0.35f at 140
                0.95f at 180 // Second strike flash
                0.10f at 240
                0.75f at 300
                0.90f at 500
                0.20f at 650
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "lightning_flash"
    )

    // Vehicle driving across road directly under the badge - starts immediately and loops smoothly
    val carDriveX by infiniteTransition.animateFloat(
        initialValue = -140f,
        targetValue = 440f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "car_drive_x"
    )

    // Vehicle bounce
    val carBounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "car_bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060913),
                        Color(0xFF0F172A),
                        Color(0xFF080D1A)
                    )
                )
            )
            .clickable { onFinished() }
    ) {
        // Center Branding Column: Letters C ⚡ PDCL + Vehicle Billing System + Vehicle Moving Just Below
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sequential Letters Row: C (white) + ⚡ (pure electric yellow, no circle) + P (white) + D (white) + C (white) + L (white)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // 1. Letter 'C' (Pure White)
                Text(
                    text = "C",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animC1Scale)
                        .alpha(animC1Scale.coerceIn(0f, 1f))
                )

                Spacer(modifier = Modifier.width(3.dp))

                // 2. Pure Electric Thunderbolt '⚡' (NO CIRCLE, Electric Yellow with Lightning Crackle)
                Box(
                    modifier = Modifier
                        .scale(animThunderScale)
                        .alpha(animThunderScale.coerceIn(0f, 1f))
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Crisp Vector Lightning Bolt Path - NO CIRCLES OR HALOS
                    Canvas(modifier = Modifier.size(36.dp, 56.dp)) {
                        val path = Path().apply {
                            // Classic electric lightning bolt geometry
                            moveTo(size.width * 0.68f, 0f)
                            lineTo(size.width * 0.08f, size.height * 0.52f)
                            lineTo(size.width * 0.50f, size.height * 0.52f)
                            lineTo(size.width * 0.24f, size.height)
                            lineTo(size.width * 0.92f, size.height * 0.44f)
                            lineTo(size.width * 0.52f, size.height * 0.44f)
                            close()
                        }

                        // Crackling lightning strike rendering
                        val flashColor = if (lightningFlash > 0.85f) Color(0xFFFFFFFF) else Color(0xFFFFD700)
                        val boltAlpha = (0.55f + lightningFlash * 0.45f).coerceIn(0.4f, 1f)
                        drawPath(
                            path = path,
                            color = flashColor.copy(alpha = boltAlpha),
                            style = Fill
                        )

                        // Inner high-voltage core line for authentic lightning strike appearance
                        val corePath = Path().apply {
                            moveTo(size.width * 0.65f, size.height * 0.08f)
                            lineTo(size.width * 0.20f, size.height * 0.50f)
                            lineTo(size.width * 0.48f, size.height * 0.50f)
                            lineTo(size.width * 0.32f, size.height * 0.88f)
                        }
                        drawPath(
                            path = corePath,
                            color = Color.White.copy(alpha = (lightningFlash * 0.9f).coerceIn(0f, 1f)),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(3.dp))

                // 3. Letter 'P' (Pure White)
                Text(
                    text = "P",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animPScale)
                        .alpha(animPScale.coerceIn(0f, 1f))
                )

                // 4. Letter 'D' (Pure White)
                Text(
                    text = "D",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animDScale)
                        .alpha(animDScale.coerceIn(0f, 1f))
                )

                // 5. Letter 'C' (Pure White)
                Text(
                    text = "C",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animC2Scale)
                        .alpha(animC2Scale.coerceIn(0f, 1f))
                )

                // 6. Letter 'L' (Pure White)
                Text(
                    text = "L",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animLScale)
                        .alpha(animLScale.coerceIn(0f, 1f))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtitle: ONLY "Vehicle Billing System"
            Surface(
                color = Color(0xFF1E293B).copy(alpha = 0.95f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                modifier = Modifier
                    .alpha(animSubtitleAlpha)
                    .shadow(10.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF38BDF8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Vehicle Billing System",
                        color = Color(0xFF38BDF8),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // USER REQUIREMENT: Animated Vehicle placed JUST BELOW "Vehicle Billing System" - visible immediately
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.95f))
                    .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = Color(0xFF38BDF8))
            ) {
                // Road lane with asphalt markings
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    // Dark Asphalt Road
                    drawRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset.Zero,
                        size = size
                    )
                    // Road top curb line
                    drawLine(
                        color = Color(0xFF475569),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 2f
                    )
                    // Yellow dashed center divider lines
                    val dashWidth = 30f
                    val dashGap = 20f
                    var startX = 0f
                    while (startX < size.width) {
                        drawLine(
                            color = Color(0xFFFBBF24),
                            start = Offset(startX, size.height * 0.5f),
                            end = Offset(startX + dashWidth, size.height * 0.5f),
                            strokeWidth = 3f
                        )
                        startX += dashWidth + dashGap
                    }
                }

                // Vehicle moving right across the road strip smoothly
                Box(
                    modifier = Modifier
                        .offset(x = carDriveX.dp, y = (carBounce + 2).dp)
                        .align(Alignment.BottomStart)
                ) {
                    UtilityPickupTruckGraphic()
                }
            }
        }

        // Bottom Tap to Skip Hint
        Text(
            text = "लोड हो रहा है... (टैप करें)",
            color = Slate600,
            fontSize = 10.5.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

/**
 * Stylized CSPDCL utility electric service pickup truck (Mahindra 207 / TATA 407)
 * complete with ladder rack, headlight beam, and spinning wheel hubs.
 */
@Composable
private fun UtilityPickupTruckGraphic() {
    Canvas(modifier = Modifier.size(130.dp, 65.dp)) {
        val w = size.width
        val h = size.height

        // Headlight beam (projecting forward)
        val beamPath = Path().apply {
            moveTo(w * 0.96f, h * 0.55f)
            lineTo(w * 1.55f, h * 0.38f)
            lineTo(w * 1.55f, h * 0.85f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0x99FDE047), Color.Transparent)
            )
        )

        // Vehicle Cabin & Bed Body (Utility White with Blue Stripe)
        val bodyPath = Path().apply {
            // Front bumper & hood
            moveTo(w * 0.95f, h * 0.72f)
            lineTo(w * 0.95f, h * 0.52f)
            lineTo(w * 0.74f, h * 0.50f)
            // Windshield
            lineTo(w * 0.60f, h * 0.28f)
            // Roof
            lineTo(w * 0.35f, h * 0.28f)
            // Rear cabin wall down to bed
            lineTo(w * 0.35f, h * 0.44f)
            // Flat cargo bed
            lineTo(w * 0.05f, h * 0.44f)
            // Tailgate down
            lineTo(w * 0.05f, h * 0.72f)
            close()
        }
        drawPath(path = bodyPath, color = Color(0xFFF1F5F9))

        // Blue Company Stripe along body
        drawRect(
            color = Color(0xFF1D4ED8),
            topLeft = Offset(w * 0.05f, h * 0.54f),
            size = Size(w * 0.90f, h * 0.07f)
        )

        // Windshield and side window (tinted sky blue)
        val windowPath = Path().apply {
            moveTo(w * 0.58f, h * 0.32f)
            lineTo(w * 0.71f, h * 0.49f)
            lineTo(w * 0.40f, h * 0.49f)
            lineTo(w * 0.40f, h * 0.32f)
            close()
        }
        drawPath(path = windowPath, color = Color(0xFF38BDF8))

        // Cargo Equipment: Aluminum Electric Ladder on Bed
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
        // Ladder rungs
        var rx = w * 0.12f
        while (rx < w * 0.54f) {
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(rx, h * 0.24f),
                end = Offset(rx, h * 0.30f),
                strokeWidth = 2f
            )
            rx += w * 0.06f
        }

        // Headlight (glowing amber)
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = h * 0.06f,
            center = Offset(w * 0.93f, h * 0.56f)
        )

        // Rear brake light (red)
        drawRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.05f, h * 0.52f),
            size = Size(w * 0.03f, h * 0.10f)
        )

        // Wheels (Front and Rear)
        drawWheel(Offset(w * 0.24f, h * 0.73f), h * 0.16f)
        drawWheel(Offset(w * 0.78f, h * 0.73f), h * 0.16f)
    }
}

private fun DrawScope.drawWheel(center: Offset, radius: Float) {
    // Outer black tire
    drawCircle(color = Color(0xFF0F172A), radius = radius, center = center)
    // Rim silver
    drawCircle(color = Color(0xFFCBD5E1), radius = radius * 0.60f, center = center)
    // Center cap
    drawCircle(color = Color(0xFF1E293B), radius = radius * 0.28f, center = center)
    // Wheel spokes
    drawLine(
        color = Color(0xFF64748B),
        start = Offset(center.x - radius * 0.55f, center.y),
        end = Offset(center.x + radius * 0.55f, center.y),
        strokeWidth = 1.5f
    )
    drawLine(
        color = Color(0xFF64748B),
        start = Offset(center.x, center.y - radius * 0.55f),
        end = Offset(center.x, center.y + radius * 0.55f),
        strokeWidth = 1.5f
    )
}
