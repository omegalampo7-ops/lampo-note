package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BgAnimationMode
import com.example.ui.theme.ThemeManager
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class CosmicParticle(
    val initialX: Float,
    val initialY: Float,
    val size: Float,
    val speed: Float,
    val color: Color,
    val phaseOffset: Float
)

@Composable
fun DeepSpaceOceanBackground(
    modifier: Modifier = Modifier,
    lowPowerMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val activeTheme by ThemeManager.currentTheme.collectAsState()
    val activeAnim by ThemeManager.currentAnimation.collectAsState()

    val isStatic = activeAnim == BgAnimationMode.STATIC_ZEN

    val infiniteTransition = rememberInfiniteTransition(label = "CosmicOceanMotion")

    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    isStatic -> 100000
                    lowPowerMode || activeAnim == BgAnimationMode.STARLIGHT_DRIFT -> 16000
                    activeAnim == BgAnimationMode.OCEAN_WAVES -> 9000
                    else -> 8000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "CosmicOceanLoop"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (activeAnim == BgAnimationMode.PULSING_AURORA) 3000 else 5000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaPulse"
    )

    val reusablePath = remember { Path() }

    val particleCount = when {
        isStatic -> 10
        lowPowerMode -> 12
        activeAnim == BgAnimationMode.STARLIGHT_DRIFT -> 35
        else -> 24
    }

    val particles = remember(particleCount, activeTheme) {
        val themeColors = listOf(
            activeTheme.primaryColor.copy(alpha = 0.7f),
            activeTheme.secondaryColor.copy(alpha = 0.6f),
            activeTheme.accentColor.copy(alpha = 0.6f),
            Color.White.copy(alpha = 0.8f)
        )
        List(particleCount) {
            CosmicParticle(
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                size = Random.nextFloat() * 2.2f + 1.0f,
                speed = Random.nextFloat() * 0.25f + 0.06f,
                color = themeColors[Random.nextInt(themeColors.size)],
                phaseOffset = Random.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawThemedCosmicOcean(
                theme = activeTheme,
                animMode = activeAnim,
                progress = if (isStatic) 0f else animationProgress,
                pulse = if (isStatic) 1f else pulseScale,
                particles = particles,
                lowPower = lowPowerMode,
                reusablePath = reusablePath
            )
        }
        content()
    }
}

private fun DrawScope.drawThemedCosmicOcean(
    theme: AppTheme,
    animMode: BgAnimationMode,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    lowPower: Boolean,
    reusablePath: Path
) {
    val width = size.width
    val height = size.height

    // 1. Dynamic Gradient Base
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            theme.backgroundColor,
            theme.surfaceColor,
            theme.cardColor.copy(alpha = 0.85f),
            theme.backgroundColor
        ),
        startY = 0f,
        endY = height
    )
    drawRect(brush = bgBrush)

    // 2. Nebula Glow / Aurora Motes (if not static)
    if (animMode != BgAnimationMode.STATIC_ZEN && !lowPower) {
        val orbMultiplier = if (animMode == BgAnimationMode.PULSING_AURORA) 1.4f else 1.0f

        val orb1Center = Offset(
            x = width * (0.25f + 0.05f * sin(progress * 2 * PI.toFloat())),
            y = height * (0.32f + 0.04f * sin(progress * 2 * PI.toFloat() + 1.2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.secondaryColor.copy(alpha = 0.14f * pulse * orbMultiplier),
                    theme.secondaryColor.copy(alpha = 0.03f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = width * 0.65f
            ),
            center = orb1Center,
            radius = width * 0.65f
        )

        val orb2Center = Offset(
            x = width * (0.75f - 0.06f * sin(progress * 2 * PI.toFloat() + 0.5f)),
            y = height * (0.68f + 0.05f * sin(progress * 2 * PI.toFloat() + 2.0f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.primaryColor.copy(alpha = 0.12f * pulse * orbMultiplier),
                    theme.primaryColor.copy(alpha = 0.02f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = width * 0.6f
            ),
            center = orb2Center,
            radius = width * 0.6f
        )
    }

    // 3. Starlight & Bioluminescent floating particles
    for (p in particles) {
        val driftY = if (animMode == BgAnimationMode.STATIC_ZEN) {
            p.initialY
        } else {
            (p.initialY - progress * p.speed).let { if (it < 0f) it + 1f else it }
        }
        val wobbleX = if (animMode == BgAnimationMode.STATIC_ZEN) {
            p.initialX
        } else {
            (p.initialX + 0.02f * sin(progress * 2 * PI.toFloat() + p.phaseOffset)).coerceIn(0.01f, 0.99f)
        }

        val px = wobbleX * width
        val py = driftY * height
        val alphaMultiplier = if (animMode == BgAnimationMode.STATIC_ZEN) {
            0.6f
        } else {
            (0.35f + 0.65f * sin(progress * 4 * PI.toFloat() + p.phaseOffset)).coerceIn(0f, 1f)
        }

        drawCircle(
            color = p.color.copy(alpha = (p.color.alpha * alphaMultiplier).coerceIn(0.05f, 0.95f)),
            radius = p.size,
            center = Offset(px, py)
        )
    }

    // 4. Undulating Cosmic Ocean Waves (shown in COSMIC_ORBIT & OCEAN_WAVES)
    if (animMode == BgAnimationMode.COSMIC_ORBIT || animMode == BgAnimationMode.OCEAN_WAVES) {
        reusablePath.reset()
        val waveY = height * (if (animMode == BgAnimationMode.OCEAN_WAVES) 0.82f else 0.88f)
        val waveHeight = (if (animMode == BgAnimationMode.OCEAN_WAVES) 30f else 20f) * pulse
        reusablePath.moveTo(0f, height)
        reusablePath.lineTo(0f, waveY)

        val segments = if (lowPower) 6 else 12
        for (i in 0..segments) {
            val x = (i.toFloat() / segments) * width
            val phase = (i.toFloat() / segments) * 2 * PI.toFloat() + progress * 2 * PI.toFloat()
            val y = waveY + sin(phase) * waveHeight
            reusablePath.lineTo(x, y)
        }
        reusablePath.lineTo(width, height)
        reusablePath.close()

        drawPath(
            path = reusablePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    theme.primaryColor.copy(alpha = 0.14f),
                    theme.secondaryColor.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                startY = waveY - waveHeight,
                endY = height
            )
        )
    }
}
