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

    // Continuous electric glow & spark animations for the yellow thunderbolt
    val infiniteTransition = rememberInfiniteTransition(label = "thunder_pulse")

    val thunderPulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thunder_pulse_scale"
    )

    val thunderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thunder_glow_alpha"
    )

    val electricFlicker by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "electric_flicker"
    )

    // Vehicle driving across screen animation (from -180dp to 520dp)
    val carAnim = remember { Animatable(-180f) }
    LaunchedEffect(Unit) {
        carAnim.animateTo(
            targetValue = 520f,
            animationSpec = tween(durationMillis = 2800, easing = LinearOutSlowInEasing)
        )
    }

    // Vehicle suspension bounce
    val carBounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2.5f,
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
        // Ambient background lightning glow circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x33FACC15), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.width * 0.65f
                )
            )
        }

        // Center Branding: Animated C ⚡ PDCL Letters (White) + Yellow Electric Thunderbolt + Subtitle
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-30).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sequential Letters Row: C (white) + ⚡ (yellow) + P (white) + D (white) + C (white) + L (white)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // 1. Letter 'C' (White)
                Text(
                    text = "C",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animC1Scale)
                        .alpha(animC1Scale.coerceIn(0f, 1f))
                )

                Spacer(modifier = Modifier.width(4.dp))

                // 2. Electric Thunderbolt '⚡' (Bright Yellow with Glow)
                Box(
                    modifier = Modifier
                        .scale(animThunderScale * thunderPulseScale)
                        .alpha(animThunderScale.coerceIn(0f, 1f))
                        .padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Electric glowing aura behind thunderbolt
                    Canvas(modifier = Modifier.size(54.dp)) {
                        drawCircle(
                            color = Color(0xFFFFD700).copy(alpha = thunderGlowAlpha * 0.65f),
                            radius = size.minDimension * 0.70f
                        )
                    }

                    // Sharp Vector Electric Lightning Bolt in Vivid Electric Yellow
                    Canvas(modifier = Modifier.size(38.dp, 52.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.66f, 0f)
                            lineTo(size.width * 0.12f, size.height * 0.52f)
                            lineTo(size.width * 0.52f, size.height * 0.52f)
                            lineTo(size.width * 0.28f, size.height)
                            lineTo(size.width * 0.88f, size.height * 0.44f)
                            lineTo(size.width * 0.52f, size.height * 0.44f)
                            close()
                        }
                        // Bright yellow/gold color with flicker
                        val yellowShade = if (electricFlicker > 0.90f) Color(0xFFFFF066) else Color(0xFFFFD700)
                        drawPath(
                            path = path,
                            color = yellowShade,
                            style = Fill
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // 3. Letter 'P' (White)
                Text(
                    text = "P",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animPScale)
                        .alpha(animPScale.coerceIn(0f, 1f))
                )

                // 4. Letter 'D' (White)
                Text(
                    text = "D",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animDScale)
                        .alpha(animDScale.coerceIn(0f, 1f))
                )

                // 5. Letter 'C' (White)
                Text(
                    text = "C",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animC2Scale)
                        .alpha(animC2Scale.coerceIn(0f, 1f))
                )

                // 6. Letter 'L' (White)
                Text(
                    text = "L",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .scale(animLScale)
                        .alpha(animLScale.coerceIn(0f, 1f))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle: ONLY "Vehicle Billing System" as requested
            Surface(
                color = Color(0xFF1E293B).copy(alpha = 0.9f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                modifier = Modifier
                    .alpha(animSubtitleAlpha)
                    .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF38BDF8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // BOTTOM: Animated Road and Vehicle (Pickup Truck / 407 / 207)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
        ) {
            // Road Surface
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
            ) {
                // Dark Asphalt Road
                drawRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset.Zero,
                    size = size
                )
                // Top white road curb line
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
                // Center yellow dashed lines
                val dashWidth = 35f
                val dashGap = 25f
                var startX = 0f
                while (startX < size.width) {
                    drawLine(
                        color = Color(0xFFFBBF24),
                        start = Offset(startX, size.height * 0.5f),
                        end = Offset(startX + dashWidth, size.height * 0.5f),
                        strokeWidth = 3.5f
                    )
                    startX += dashWidth + dashGap
                }
            }

            // Animated Vehicle moving across the road
            Box(
                modifier = Modifier
                    .offset(x = carAnim.value.dp, y = (carBounce - 12).dp)
                    .align(Alignment.BottomStart)
            ) {
                UtilityPickupTruckGraphic()
            }
        }

        // Bottom Tap to Skip Hint
        Text(
            text = "लोड हो रहा है... (टैप करें)",
            color = Slate600,
            fontSize = 10.5.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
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
