package com.example.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.RoyalPurpleDeep
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Lottie Composition
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.Asset("genie_lamp_mystic.json")
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    // Screen-level transition states
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.85f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    // Ambient floating mystical particles transition
    val infiniteTransition = rememberInfiniteTransition(label = "mystic_fog_loop")
    val fogPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fog_phase"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(Unit) {
        // Entrance animation
        contentAlpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        contentScale.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))

        // Display time for brand immersion, then smooth cinematic exit
        delay(2600)
        exitAlpha.animateTo(0f, animationSpec = tween(400, easing = FastOutSlowInEasing))
        exitScale.animateTo(1.06f, animationSpec = tween(400, easing = FastOutSlowInEasing))
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E0533),
                        MidnightBlack,
                        Color(0xFF0D0218)
                    )
                )
            )
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .testTag("wish_jinny_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Dynamic Mystical Fog and Celestial Sparkle Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height
            val center = Offset(canvasW / 2f, canvasH * 0.42f)

            // Primary Royal Purple & Gold Nebula Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.28f * glowPulse),
                        RoyalPurpleDeep.copy(alpha = 0.35f * glowPulse),
                        Color(0xFF4A148C).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = canvasW * 0.75f
                )
            )

            // Swirling Mystical Fog Waves from Spout
            val rad = Math.toRadians(fogPhase.toDouble())
            for (i in 0..12) {
                val waveOffsetAngle = rad + (i * 0.52)
                val distance = 60f + (i * 24f)
                val waveX = (center.x + 30f) + (cos(waveOffsetAngle) * (distance * 0.9f)).toFloat()
                val waveY = (center.y - 40f) - (sin(waveOffsetAngle) * (distance * 0.6f) + (i * 18f)).toFloat()
                val bubbleRadius = (16f + (i * 7f)) * (0.8f + (glowPulse * 0.3f))
                val waveAlpha = (0.32f - (i * 0.022f)).coerceIn(0.05f, 0.45f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (i % 2 == 0) GoldAccent.copy(alpha = waveAlpha) else Color(0xFFBA68C8).copy(alpha = waveAlpha),
                            Color.Transparent
                        ),
                        center = Offset(waveX, waveY),
                        radius = bubbleRadius
                    ),
                    radius = bubbleRadius,
                    center = Offset(waveX, waveY)
                )
            }

            // Floating Golden Sparkle Dust
            val sparkCoordinates = listOf(
                Pair(0.2f, 0.3f), Pair(0.8f, 0.28f), Pair(0.15f, 0.55f),
                Pair(0.85f, 0.52f), Pair(0.3f, 0.2f), Pair(0.7f, 0.18f),
                Pair(0.25f, 0.7f), Pair(0.75f, 0.68f)
            )

            sparkCoordinates.forEachIndexed { index, (relX, relY) ->
                val floatOffset = sin(rad + index).toFloat() * 12f
                val sparkX = canvasW * relX
                val sparkY = (canvasH * relY) + floatOffset
                val sparkAlpha = (0.3f + 0.6f * sin(rad * 1.5 + index).toFloat().coerceIn(0f, 1f))

                drawCircle(
                    color = GoldLight.copy(alpha = sparkAlpha),
                    radius = 3.5.dp.toPx(),
                    center = Offset(sparkX, sparkY)
                )
            }
        }

        // Center Content Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .alpha(contentAlpha.value)
                .scale(contentScale.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Lottie Genie Lamp Animated Element
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .testTag("genie_lamp_lottie_container"),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { lottieProgress },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Premium Brand Typography & Identity
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WISH JINNY",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    ),
                    color = GoldPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Wish Jinny – Jinny will fulfill your every wish.\"",
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 0.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = GoldLight.copy(alpha = 0.95f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "WHERE WISHES MEET LUXURY • 24K GOLD & COUTURE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color(0xFFA597B8)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Official Store Domain Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x33D4AF37))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Wishjinny.com",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = GoldLight
                )
            }
        }

        // Quick Skip button in top right for smooth UX
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, end = 20.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Text(
                text = "SKIP",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = GoldLight.copy(alpha = 0.6f),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSplashFinished() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("skip_splash_btn")
            )
        }
    }
}
