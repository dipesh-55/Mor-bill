package com.example.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun CspdclSplashScreen(
    onFinished: () -> Unit
) {
    // Auto-dismiss after 2.8 seconds
    LaunchedEffect(Unit) {
        delay(2800)
        onFinished()
    }

    // Thunderbolt infinite pulsing animation
    val infiniteTransition = rememberInfiniteTransition(label = "thunder_anim")

    val thunderScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thunder_scale"
    )

    val thunderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thunder_glow"
    )

    val electricFlash by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flash"
    )

    // Vehicle driving across screen animation (from -180dp to 500dp)
    val carAnim = remember { Animatable(-180f) }
    LaunchedEffect(Unit) {
        carAnim.animateTo(
            targetValue = 520f,
            animationSpec = tween(durationMillis = 2600, easing = LinearOutSlowInEasing)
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
                        Color(0xFF070B19),
                        Color(0xFF0F172A),
                        Color(0xFF090D1A)
                    )
                )
            )
            .clickable { onFinished() }
    ) {
        // Subtle ambient electric background glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x333B82F6), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.38f),
                    radius = size.width * 0.65f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x33EF4444), Color.Transparent),
                    center = Offset(size.width * 0.45f, size.height * 0.32f),
                    radius = size.width * 0.35f
                )
            )
        }

        // Central Logo & Branding Content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-40).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Official CSPDCL Logo Container
            Surface(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(16.dp, CircleShape, spotColor = Color(0xFFEF4444)),
                shape = CircleShape,
                color = PureWhite
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cspdcl_logo),
                        contentDescription = "CSPDCL Official Logo",
                        modifier = Modifier
                            .fillMaxSize(0.85f)
                            .clip(CircleShape),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Stylized C ⚡ PDCL Logo with Sparkling Thunderbolt
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "C",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E3A8A), // CSPDCL Deep Blue
                    letterSpacing = 1.sp
                )

                // Animated Sparking Red Thunderbolt
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .scale(thunderScale),
                    contentAlignment = Alignment.Center
                ) {
                    // Electric glowing aura behind thunderbolt
                    Canvas(modifier = Modifier.size(46.dp)) {
                        drawCircle(
                            color = Color(0xFFFF1744).copy(alpha = thunderGlowAlpha * 0.6f),
                            radius = size.minDimension * 0.65f
                        )
                    }

                    // Sharp Vector Electric Lightning Bolt
                    Canvas(modifier = Modifier.size(34.dp, 44.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.65f, 0f)
                            lineTo(size.width * 0.15f, size.height * 0.52f)
                            lineTo(size.width * 0.50f, size.height * 0.52f)
                            lineTo(size.width * 0.30f, size.height)
                            lineTo(size.width * 0.85f, size.height * 0.44f)
                            lineTo(size.width * 0.52f, size.height * 0.44f)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = if (electricFlash > 0.85f) Color(0xFFFF5252) else Color(0xFFD50000),
                            style = Fill
                        )
                    }
                }

                Text(
                    text = "PDCL",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E3A8A), // CSPDCL Deep Blue
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hindi Organization Title
            Text(
                text = "छत्तीसगढ़ स्टेट पावर डिस्ट्रीब्यूशन कंपनी लिमिटेड",
                color = PureWhite,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                letterSpacing = 0.3.sp
            )

            // English Full Title
            Text(
                text = "CHHATTISGARH STATE POWER DISTRIBUTION CO. LTD.",
                color = Slate400,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Vehicle Billing System Badge
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                modifier = Modifier.shadow(8.dp, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VEHICLE BILLING SYSTEM",
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "संभाग सक्ती (Dn.) • स्मार्ट बिल प्रो",
                color = Slate500,
                fontSize = 11.sp
            )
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
            text = "लोड हो रहा है... (आगे बढ़ने के लिए टैप करें)",
            color = Slate600,
            fontSize = 10.5.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

/**
 * Draws a stylized CSPDCL utility electric service pickup truck (Mahindra 207 / TATA 407)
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

        // Vehicle Cabin & Bed Body (Utility White/Cream with Blue Stripe)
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
