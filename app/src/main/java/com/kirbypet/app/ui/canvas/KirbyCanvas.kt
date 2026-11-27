package com.kirbypet.app.ui.canvas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import com.kirbypet.app.model.KirbyAction
import com.kirbypet.app.model.KirbyHat
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val KirbyPink = Color(0xFFFF9EC4)
private val KirbyPinkHighlight = Color(0xFFFFD1E4)
private val KirbyPinkShadow = Color(0xFFF073A6)
private val KirbyOutline = Color(0xFF8C2D52)
private val KirbyCheek = Color(0xFFFF5C8D)
private val KirbyFoot = Color(0xFFD81B60)
private val KirbyFootHighlight = Color(0xFFFF5C8D)
private val EyeDark = Color(0xFF141B38)
private val EyeBlue = Color(0xFF3A7BFF)
private val MouthDarkRed = Color(0xFF7D122A)
private val MouthTongue = Color(0xFFFF6B8B)
private val HeartPink = Color(0xFFFF4F8B)
private val StarGold = Color(0xFFFFD54F)
private val BubbleCyan = Color(0xFFCCF6FF)
private val DirtBrown = Color(0xFF7A5638)

@Composable
fun KirbyCanvas(
    action: KirbyAction,
    equippedHat: KirbyHat,
    cleanliness: Int,
    soapBubbles: Int,
    isSleepy: Boolean,
    onTapKirby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "kirby_motion")

    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "breath",
    )

    val blinkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blink",
    )

    val effectPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "effect",
    )

    val waveAngle by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "arm_wave",
    )

    val tapSquish = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val isBlinking = blinkCycle in 0.92f..0.97f

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(onTapKirby) {
                detectTapGestures(
                    onTap = {
                        onTapKirby()
                        scope.launch {
                            tapSquish.snapTo(1f)
                            tapSquish.animateTo(
                                targetValue = 0.84f,
                                animationSpec = tween(durationMillis = 85),
                            )
                            tapSquish.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.38f,
                                    stiffness = 480f,
                                ),
                            )
                        }
                    },
                )
            },
    ) {
        val minDim = min(size.width, size.height)
        val radius = minDim * 0.27f
        val baseCenter = Offset(size.width * 0.5f, size.height * 0.56f)

        val bounceAmp = when (action) {
            KirbyAction.HAPPY -> radius * 0.14f
            KirbyAction.SLEEPING -> radius * 0.02f
            KirbyAction.SAD -> radius * 0.015f
            else -> radius * 0.055f
        }
        val verticalBounce = -sin(breathPhase) * bounceAmp
        val breathScaleX = 1f + cos(breathPhase) * 0.025f
        val breathScaleY = 1f - cos(breathPhase) * 0.025f

        val squishY = tapSquish.value
        val squishX = 1f + (1f - squishY) * 0.85f

        val center = Offset(baseCenter.x, baseCenter.y + verticalBounce)

        // Ground shadow
        val shadowScale = (1f - (-verticalBounce / (radius * 0.35f)).coerceIn(-0.15f, 0.25f))
        drawOval(
            color = Color(0x332D1B3D),
            topLeft = Offset(
                baseCenter.x - radius * 0.82f * shadowScale,
                baseCenter.y + radius * 0.90f,
            ),
            size = Size(radius * 1.64f * shadowScale, radius * 0.28f * shadowScale),
        )

        // Suction wind arcs behind/around Kirby when eating
        if (action == KirbyAction.EATING) {
            drawSuctionWind(center = center, radius = radius, phase = effectPhase)
        }

        // Main Kirby body with breathing + tap squish transform
        scale(
            scaleX = breathScaleX * squishX,
            scaleY = breathScaleY * squishY,
            pivot = Offset(center.x, center.y + radius * 0.85f),
        ) {
            // Feet (drawn behind body)
            drawKirbyFeet(center = center, radius = radius, action = action, phase = breathPhase)

            // Arms
            val armTilt = when (action) {
                KirbyAction.HAPPY -> -28f + waveAngle * 1.4f
                KirbyAction.EATING -> -18f
                KirbyAction.SLEEPING -> 20f
                KirbyAction.SAD -> 24f
                else -> waveAngle
            }
            drawKirbyArms(center = center, radius = radius, armTilt = armTilt)

            // Round pink body with soft radial gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to KirbyPinkHighlight,
                        0.38f to KirbyPink,
                        0.85f to KirbyPink,
                        1.0f to KirbyPinkShadow,
                    ),
                    center = Offset(center.x - radius * 0.26f, center.y - radius * 0.30f),
                    radius = radius * 1.35f,
                ),
                radius = radius,
                center = center,
            )

            // Subtle outline
            drawCircle(
                color = KirbyOutline.copy(alpha = 0.32f),
                radius = radius,
                center = center,
                style = Stroke(width = radius * 0.035f),
            )

            // Dirt smudges when cleanliness < 45
            if (cleanliness < 45) {
                val dirtAlpha = ((45 - cleanliness) / 45f).coerceIn(0.22f, 0.78f)
                drawDirtSmudges(center = center, radius = radius, alpha = dirtAlpha)
            }

            // Face (cheeks, eyes, mouth)
            drawKirbyFace(
                center = center,
                radius = radius,
                action = action,
                isSleepy = isSleepy,
                isBlinking = isBlinking,
                effectPhase = effectPhase,
            )

            // Copy-ability hat atop Kirby's head
            drawKirbyHat(
                hat = equippedHat,
                center = center,
                radius = radius,
                phase = breathPhase,
            )
        }

        // Foreground effects: hearts/stars, soap bubbles, Zzz
        if (action == KirbyAction.HAPPY) {
            drawHappyEffects(center = center, radius = radius, phase = effectPhase)
        }

        val totalBubbles = when {
            action == KirbyAction.BATHING -> maxOf(6, soapBubbles + 4)
            soapBubbles > 0 -> soapBubbles * 2
            else -> 0
        }
        if (totalBubbles > 0) {
            drawSoapBubbles(
                center = center,
                radius = radius,
                count = totalBubbles,
                phase = effectPhase,
            )
        }

        if (action == KirbyAction.SLEEPING) {
            drawSleepingZzz(center = center, radius = radius, phase = effectPhase)
        }
    }
}

private fun DrawScope.drawKirbyFeet(
    center: Offset,
    radius: Float,
    action: KirbyAction,
    phase: Float,
) {
    val footW = radius * 0.74f
    val footH = radius * 0.44f
    val kick = if (action == KirbyAction.HAPPY) sin(phase * 2f) * 10f else 0f

    // Left foot
    rotate(
        degrees = -14f - kick,
        pivot = Offset(center.x - radius * 0.45f, center.y + radius * 0.86f),
    ) {
        drawOval(
            color = KirbyFoot,
            topLeft = Offset(center.x - radius * 0.86f, center.y + radius * 0.64f),
            size = Size(footW, footH),
        )
        drawOval(
            color = KirbyFootHighlight.copy(alpha = 0.45f),
            topLeft = Offset(center.x - radius * 0.74f, center.y + radius * 0.70f),
            size = Size(footW * 0.42f, footH * 0.34f),
        )
    }

    // Right foot
    rotate(
        degrees = 14f + kick,
        pivot = Offset(center.x + radius * 0.45f, center.y + radius * 0.86f),
    ) {
        drawOval(
            color = KirbyFoot,
            topLeft = Offset(center.x + radius * 0.12f, center.y + radius * 0.64f),
            size = Size(footW, footH),
        )
        drawOval(
            color = KirbyFootHighlight.copy(alpha = 0.45f),
            topLeft = Offset(center.x + radius * 0.28f, center.y + radius * 0.70f),
            size = Size(footW * 0.42f, footH * 0.34f),
        )
    }
}

private fun DrawScope.drawKirbyArms(
    center: Offset,
    radius: Float,
    armTilt: Float,
) {
    val armW = radius * 0.48f
    val armH = radius * 0.34f

    // Left arm
    rotate(
        degrees = -18f - armTilt,
        pivot = Offset(center.x - radius * 0.82f, center.y + radius * 0.05f),
    ) {
        drawOval(
            color = KirbyPink,
            topLeft = Offset(center.x - radius * 1.18f, center.y - radius * 0.10f),
            size = Size(armW, armH),
        )
        drawOval(
            color = KirbyOutline.copy(alpha = 0.28f),
            topLeft = Offset(center.x - radius * 1.18f, center.y - radius * 0.10f),
            size = Size(armW, armH),
            style = Stroke(width = radius * 0.03f),
        )
    }

    // Right arm
    rotate(
        degrees = 18f + armTilt,
        pivot = Offset(center.x + radius * 0.82f, center.y + radius * 0.05f),
    ) {
        drawOval(
            color = KirbyPink,
            topLeft = Offset(center.x + radius * 0.70f, center.y - radius * 0.10f),
            size = Size(armW, armH),
        )
        drawOval(
            color = KirbyOutline.copy(alpha = 0.28f),
            topLeft = Offset(center.x + radius * 0.70f, center.y - radius * 0.10f),
            size = Size(armW, armH),
            style = Stroke(width = radius * 0.03f),
        )
    }
}

private fun DrawScope.drawKirbyFace(
    center: Offset,
    radius: Float,
    action: KirbyAction,
    isSleepy: Boolean,
    isBlinking: Boolean,
    effectPhase: Float,
) {
    // Rosy cheeks
    val cheekW = radius * 0.28f
    val cheekH = radius * 0.15f
    val cheekY = center.y + radius * 0.06f
    drawOval(
        color = KirbyCheek.copy(alpha = 0.72f),
        topLeft = Offset(center.x - radius * 0.62f, cheekY),
        size = Size(cheekW, cheekH),
    )
    drawOval(
        color = KirbyCheek.copy(alpha = 0.72f),
        topLeft = Offset(center.x + radius * 0.34f, cheekY),
        size = Size(cheekW, cheekH),
    )

    val eyeOffsetX = radius * 0.24f
    val eyeY = center.y - radius * 0.12f
    val leftEyeCenter = Offset(center.x - eyeOffsetX, eyeY)
    val rightEyeCenter = Offset(center.x + eyeOffsetX, eyeY)

    val showSadOrSleepy = action == KirbyAction.SAD || (isSleepy && action != KirbyAction.SLEEPING)

    when {
        action == KirbyAction.SLEEPING -> {
            drawClosedEyes(leftEyeCenter, rightEyeCenter, radius)
        }
        action == KirbyAction.HAPPY || action == KirbyAction.BATHING -> {
            drawHappyEyes(leftEyeCenter, rightEyeCenter, radius)
        }
        isBlinking && action != KirbyAction.EATING -> {
            drawClosedEyes(leftEyeCenter, rightEyeCenter, radius)
        }
        showSadOrSleepy -> {
            drawNormalEye(leftEyeCenter, radius, droopy = true)
            drawNormalEye(rightEyeCenter, radius, droopy = true)
        }
        else -> {
            drawNormalEye(leftEyeCenter, radius, droopy = false)
            drawNormalEye(rightEyeCenter, radius, droopy = false)
        }
    }

    // Mouth
    when {
        action == KirbyAction.EATING -> {
            val inhalePulse = 1f + sin(effectPhase * 2f * PI.toFloat()) * 0.08f
            val mouthW = radius * 0.50f * inhalePulse
            val mouthH = radius * 0.54f * inhalePulse
            drawOval(
                color = MouthDarkRed,
                topLeft = Offset(center.x - mouthW / 2f, center.y + radius * 0.06f),
                size = Size(mouthW, mouthH),
            )
            // Tongue inside inhaling mouth
            drawOval(
                color = MouthTongue,
                topLeft = Offset(center.x - mouthW * 0.32f, center.y + radius * 0.36f),
                size = Size(mouthW * 0.64f, mouthH * 0.34f),
            )
        }
        action == KirbyAction.HAPPY -> {
            val mouthRect = Rect(
                left = center.x - radius * 0.20f,
                top = center.y + radius * 0.05f,
                right = center.x + radius * 0.20f,
                bottom = center.y + radius * 0.36f,
            )
            val mouthPath = Path().apply {
                moveTo(mouthRect.left, mouthRect.top + radius * 0.06f)
                quadraticTo(
                    center.x,
                    mouthRect.bottom + radius * 0.08f,
                    mouthRect.right,
                    mouthRect.top + radius * 0.06f,
                )
                close()
            }
            drawPath(mouthPath, color = MouthDarkRed)
            drawOval(
                color = MouthTongue,
                topLeft = Offset(center.x - radius * 0.11f, center.y + radius * 0.20f),
                size = Size(radius * 0.22f, radius * 0.12f),
            )
        }
        action == KirbyAction.SLEEPING -> {
            drawCircle(
                color = MouthDarkRed,
                radius = radius * 0.055f,
                center = Offset(center.x, center.y + radius * 0.16f),
            )
        }
        showSadOrSleepy -> {
            val sadPath = Path().apply {
                moveTo(center.x - radius * 0.12f, center.y + radius * 0.24f)
                quadraticTo(
                    center.x,
                    center.y + radius * 0.14f,
                    center.x + radius * 0.12f,
                    center.y + radius * 0.24f,
                )
            }
            drawPath(
                path = sadPath,
                color = EyeDark,
                style = Stroke(width = radius * 0.045f, cap = StrokeCap.Round),
            )
        }
        else -> {
            val smilePath = Path().apply {
                moveTo(center.x - radius * 0.11f, center.y + radius * 0.15f)
                quadraticTo(
                    center.x,
                    center.y + radius * 0.27f,
                    center.x + radius * 0.11f,
                    center.y + radius * 0.15f,
                )
            }
            drawPath(
                path = smilePath,
                color = EyeDark,
                style = Stroke(width = radius * 0.045f, cap = StrokeCap.Round),
            )
        }
    }
}

private fun DrawScope.drawNormalEye(
    eyeCenter: Offset,
    radius: Float,
    droopy: Boolean,
) {
    val eyeW = radius * 0.19f
    val eyeH = radius * 0.40f
    val topLeft = Offset(eyeCenter.x - eyeW / 2f, eyeCenter.y - eyeH / 2f)

    // Main dark oval
    drawOval(
        color = EyeDark,
        topLeft = topLeft,
        size = Size(eyeW, eyeH),
    )

    // Blue lower iris
    drawOval(
        color = EyeBlue,
        topLeft = Offset(eyeCenter.x - eyeW * 0.34f, eyeCenter.y + eyeH * 0.08f),
        size = Size(eyeW * 0.68f, eyeH * 0.36f),
    )

    // Upper white highlight
    drawOval(
        color = Color.White,
        topLeft = Offset(eyeCenter.x - eyeW * 0.28f, eyeCenter.y - eyeH * 0.38f),
        size = Size(eyeW * 0.56f, eyeH * 0.32f),
    )

    // Droopy eyelid overlay if sad/sleepy
    if (droopy) {
        drawRect(
            color = KirbyPink,
            topLeft = Offset(topLeft.x - eyeW * 0.15f, topLeft.y - eyeH * 0.05f),
            size = Size(eyeW * 1.3f, eyeH * 0.42f),
        )
        drawLine(
            color = EyeDark,
            start = Offset(topLeft.x - eyeW * 0.1f, topLeft.y + eyeH * 0.37f),
            end = Offset(topLeft.x + eyeW * 1.1f, topLeft.y + eyeH * 0.37f),
            strokeWidth = radius * 0.04f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawHappyEyes(
    leftEye: Offset,
    rightEye: Offset,
    radius: Float,
) {
    val w = radius * 0.14f
    val h = radius * 0.14f
    listOf(leftEye, rightEye).forEach { eye ->
        val path = Path().apply {
            moveTo(eye.x - w, eye.y + h * 0.35f)
            quadraticTo(eye.x, eye.y - h, eye.x + w, eye.y + h * 0.35f)
        }
        drawPath(
            path = path,
            color = EyeDark,
            style = Stroke(width = radius * 0.055f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawClosedEyes(
    leftEye: Offset,
    rightEye: Offset,
    radius: Float,
) {
    val w = radius * 0.14f
    val h = radius * 0.08f
    listOf(leftEye, rightEye).forEach { eye ->
        val path = Path().apply {
            moveTo(eye.x - w, eye.y)
            quadraticTo(eye.x, eye.y + h, eye.x + w, eye.y)
        }
        drawPath(
            path = path,
            color = EyeDark,
            style = Stroke(width = radius * 0.05f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawDirtSmudges(
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    val spots = listOf(
        Triple(Offset(center.x - radius * 0.48f, center.y - radius * 0.45f), radius * 0.14f, radius * 0.09f),
        Triple(Offset(center.x + radius * 0.42f, center.y + radius * 0.34f), radius * 0.16f, radius * 0.10f),
        Triple(Offset(center.x - radius * 0.20f, center.y + radius * 0.56f), radius * 0.12f, radius * 0.08f),
        Triple(Offset(center.x + radius * 0.52f, center.y - radius * 0.24f), radius * 0.10f, radius * 0.07f),
    )
    spots.forEach { (pos, w, h) ->
        drawOval(
            color = DirtBrown.copy(alpha = alpha),
            topLeft = Offset(pos.x - w / 2f, pos.y - h / 2f),
            size = Size(w, h),
        )
    }
}

private fun DrawScope.drawKirbyHat(
    hat: KirbyHat,
    center: Offset,
    radius: Float,
    phase: Float,
) {
    val topY = center.y - radius * 0.88f
    when (hat) {
        KirbyHat.NONE -> Unit

        KirbyHat.SWORD -> {
            // Pointed green Link-style cap drooping to the right
            val capPath = Path().apply {
                moveTo(center.x - radius * 0.72f, topY + radius * 0.18f)
                quadraticTo(
                    center.x - radius * 0.20f,
                    topY - radius * 0.80f,
                    center.x + radius * 0.98f,
                    topY - radius * 0.18f,
                )
                quadraticTo(
                    center.x + radius * 0.75f,
                    topY + radius * 0.22f,
                    center.x + radius * 0.68f,
                    topY + radius * 0.20f,
                )
                close()
            }
            drawPath(capPath, color = Color(0xFF2E9E4F))
            drawPath(
                capPath,
                color = Color(0xFF1A6632),
                style = Stroke(width = radius * 0.035f, join = StrokeJoin.Round),
            )
            // Golden trim band
            drawRoundRect(
                color = Color(0xFFFFCA28),
                topLeft = Offset(center.x - radius * 0.74f, topY + radius * 0.08f),
                size = Size(radius * 1.46f, radius * 0.18f),
                cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f),
            )
        }

        KirbyHat.FIRE -> {
            val flicker = sin(phase * 3f) * radius * 0.05f
            // Outer orange flame
            val outerFlame = Path().apply {
                moveTo(center.x - radius * 0.66f, topY + radius * 0.18f)
                lineTo(center.x - radius * 0.76f, topY - radius * 0.42f + flicker)
                lineTo(center.x - radius * 0.30f, topY - radius * 0.15f)
                lineTo(center.x, topY - radius * 0.82f - flicker)
                lineTo(center.x + radius * 0.30f, topY - radius * 0.15f)
                lineTo(center.x + radius * 0.76f, topY - radius * 0.42f + flicker)
                lineTo(center.x + radius * 0.66f, topY + radius * 0.18f)
                close()
            }
            drawPath(outerFlame, color = Color(0xFFFF6D00))
            // Inner yellow flame
            val innerFlame = Path().apply {
                moveTo(center.x - radius * 0.42f, topY + radius * 0.14f)
                lineTo(center.x - radius * 0.46f, topY - radius * 0.22f)
                lineTo(center.x - radius * 0.16f, topY - radius * 0.05f)
                lineTo(center.x, topY - radius * 0.52f - flicker * 0.7f)
                lineTo(center.x + radius * 0.16f, topY - radius * 0.05f)
                lineTo(center.x + radius * 0.46f, topY - radius * 0.22f)
                lineTo(center.x + radius * 0.42f, topY + radius * 0.14f)
                close()
            }
            drawPath(innerFlame, color = Color(0xFFFFEA00))
            // Gold band & red jewel base
            drawRoundRect(
                color = Color(0xFFFFB300),
                topLeft = Offset(center.x - radius * 0.68f, topY + radius * 0.06f),
                size = Size(radius * 1.36f, radius * 0.19f),
                cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f),
            )
            drawCircle(
                color = Color(0xFFD50000),
                radius = radius * 0.11f,
                center = Offset(center.x, topY + radius * 0.15f),
            )
        }

        KirbyHat.CHEF -> {
            // Puffy white chef toque
            val puffOffsets = listOf(
                Offset(center.x - radius * 0.44f, topY - radius * 0.28f) to radius * 0.34f,
                Offset(center.x + radius * 0.44f, topY - radius * 0.28f) to radius * 0.34f,
                Offset(center.x, topY - radius * 0.44f) to radius * 0.40f,
                Offset(center.x - radius * 0.24f, topY - radius * 0.12f) to radius * 0.30f,
                Offset(center.x + radius * 0.24f, topY - radius * 0.12f) to radius * 0.30f,
            )
            puffOffsets.forEach { (pos, r) ->
                drawCircle(color = Color(0xFFFAFAFA), radius = r, center = pos)
            }
            // Pleated headband
            drawRoundRect(
                color = Color(0xFFECEFF1),
                topLeft = Offset(center.x - radius * 0.62f, topY - radius * 0.02f),
                size = Size(radius * 1.24f, radius * 0.26f),
                cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f),
            )
            for (i in -2..2) {
                val x = center.x + i * radius * 0.22f
                drawLine(
                    color = Color(0xFFB0BEC5),
                    start = Offset(x, topY + radius * 0.02f),
                    end = Offset(x, topY + radius * 0.20f),
                    strokeWidth = radius * 0.025f,
                    cap = StrokeCap.Round,
                )
            }
        }

        KirbyHat.SLEEP -> {
            // Blue/teal striped nightcap with dangling yellow pom-pom
            val capPath = Path().apply {
                moveTo(center.x - radius * 0.68f, topY + radius * 0.18f)
                quadraticTo(
                    center.x - radius * 0.18f,
                    topY - radius * 0.72f,
                    center.x + radius * 0.94f,
                    topY - radius * 0.04f,
                )
                quadraticTo(
                    center.x + radius * 0.62f,
                    topY + radius * 0.12f,
                    center.x + radius * 0.64f,
                    topY + radius * 0.20f,
                )
                close()
            }
            drawPath(capPath, color = Color(0xFF26A69A))
            // Stripes
            drawLine(
                color = Color(0xFF80CBC4),
                start = Offset(center.x - radius * 0.36f, topY + radius * 0.10f),
                end = Offset(center.x - radius * 0.02f, topY - radius * 0.32f),
                strokeWidth = radius * 0.10f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF80CBC4),
                start = Offset(center.x + radius * 0.10f, topY + radius * 0.10f),
                end = Offset(center.x + radius * 0.42f, topY - radius * 0.22f),
                strokeWidth = radius * 0.10f,
                cap = StrokeCap.Round,
            )
            // White trim band
            drawRoundRect(
                color = Color(0xFFF5F5F5),
                topLeft = Offset(center.x - radius * 0.72f, topY + radius * 0.08f),
                size = Size(radius * 1.40f, radius * 0.18f),
                cornerRadius = CornerRadius(radius * 0.09f, radius * 0.09f),
            )
            // Dangling yellow pom-pom
            val pomBob = sin(phase) * radius * 0.04f
            drawCircle(
                color = Color(0xFFFFEE58),
                radius = radius * 0.16f,
                center = Offset(center.x + radius * 0.98f, topY + radius * 0.06f + pomBob),
            )
        }

        KirbyHat.CROWN -> {
            val crownPath = Path().apply {
                moveTo(center.x - radius * 0.56f, topY + radius * 0.18f)
                lineTo(center.x - radius * 0.64f, topY - radius * 0.38f)
                lineTo(center.x - radius * 0.24f, topY - radius * 0.06f)
                lineTo(center.x, topY - radius * 0.56f)
                lineTo(center.x + radius * 0.24f, topY - radius * 0.06f)
                lineTo(center.x + radius * 0.64f, topY - radius * 0.38f)
                lineTo(center.x + radius * 0.56f, topY + radius * 0.18f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFFFCA28))
            drawPath(
                crownPath,
                color = Color(0xFFC79100),
                style = Stroke(width = radius * 0.035f, join = StrokeJoin.Round),
            )
            // Ruby center gem + sapphire side gems
            drawCircle(
                color = Color(0xFFE53935),
                radius = radius * 0.10f,
                center = Offset(center.x, topY + radius * 0.01f),
            )
            drawCircle(
                color = Color(0xFF1E88E5),
                radius = radius * 0.075f,
                center = Offset(center.x - radius * 0.34f, topY + radius * 0.03f),
            )
            drawCircle(
                color = Color(0xFF1E88E5),
                radius = radius * 0.075f,
                center = Offset(center.x + radius * 0.34f, topY + radius * 0.03f),
            )
        }
    }
}

private fun DrawScope.drawSuctionWind(
    center: Offset,
    radius: Float,
    phase: Float,
) {
    val mouthCenter = Offset(center.x, center.y + radius * 0.28f)
    for (i in 0 until 4) {
        val t = (phase + i * 0.25f) % 1f
        val dist = radius * (2.1f - t * 1.35f)
        val alpha = (sin(t * PI).toFloat()).coerceIn(0f, 1f) * 0.75f
        val yOffset = (i - 1.5f) * radius * 0.28f * (1f - t * 0.6f)

        val start = Offset(mouthCenter.x + dist, mouthCenter.y + yOffset)
        val end = Offset(mouthCenter.x + dist - radius * 0.45f, mouthCenter.y + yOffset * 0.65f)
        drawLine(
            color = Color.White.copy(alpha = alpha),
            start = start,
            end = end,
            strokeWidth = radius * 0.045f,
            cap = StrokeCap.Round,
        )

        val startL = Offset(mouthCenter.x - dist, mouthCenter.y - yOffset)
        val endL = Offset(mouthCenter.x - dist + radius * 0.45f, mouthCenter.y - yOffset * 0.65f)
        drawLine(
            color = Color.White.copy(alpha = alpha),
            start = startL,
            end = endL,
            strokeWidth = radius * 0.045f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawHappyEffects(
    center: Offset,
    radius: Float,
    phase: Float,
) {
    // Floating hearts
    val heartPositions = listOf(
        Offset(center.x - radius * 1.15f, center.y - radius * 0.55f),
        Offset(center.x + radius * 1.10f, center.y - radius * 0.72f),
    )
    heartPositions.forEachIndexed { idx, base ->
        val t = (phase + idx * 0.45f) % 1f
        val pos = Offset(base.x, base.y - t * radius * 0.45f)
        val alpha = (1f - t).coerceIn(0f, 1f)
        drawHeart(center = pos, size = radius * 0.22f, color = HeartPink.copy(alpha = alpha))
    }

    // Golden sparkle stars
    val starPositions = listOf(
        Offset(center.x - radius * 0.90f, center.y - radius * 1.05f),
        Offset(center.x + radius * 0.92f, center.y - radius * 0.25f),
    )
    starPositions.forEachIndexed { idx, base ->
        val t = (phase + idx * 0.5f) % 1f
        val scaleFactor = 0.7f + sin(t * PI).toFloat() * 0.5f
        drawSparkleStar(
            center = Offset(base.x, base.y - t * radius * 0.25f),
            radius = radius * 0.14f * scaleFactor,
            color = StarGold.copy(alpha = 0.9f),
        )
    }
}

private fun DrawScope.drawHeart(
    center: Offset,
    size: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.45f)
        cubicTo(
            center.x - size * 0.9f, center.y - size * 0.1f,
            center.x - size * 0.5f, center.y - size * 0.75f,
            center.x, center.y - size * 0.25f,
        )
        cubicTo(
            center.x + size * 0.5f, center.y - size * 0.75f,
            center.x + size * 0.9f, center.y - size * 0.1f,
            center.x, center.y + size * 0.45f,
        )
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawSoapBubbles(
    center: Offset,
    radius: Float,
    count: Int,
    phase: Float,
) {
    for (i in 0 until count) {
        val angle = (i * 137.5f) * (PI / 180.0)
        val t = (phase + i * 0.17f) % 1f
        val dist = radius * (0.65f + (i % 3) * 0.28f)
        val bx = center.x + cos(angle).toFloat() * dist
        val by = center.y + sin(angle).toFloat() * dist * 0.65f - t * radius * 0.65f
        val br = radius * (0.10f + (i % 3) * 0.045f)
        val alpha = (sin(t * PI).toFloat()).coerceIn(0.25f, 0.85f)

        drawCircle(
            color = BubbleCyan.copy(alpha = alpha * 0.42f),
            radius = br,
            center = Offset(bx, by),
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha * 0.85f),
            radius = br,
            center = Offset(bx, by),
            style = Stroke(width = br * 0.14f),
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = br * 0.24f,
            center = Offset(bx - br * 0.32f, by - br * 0.32f),
        )
    }
}

private fun DrawScope.drawSleepingZzz(
    center: Offset,
    radius: Float,
    phase: Float,
) {
    for (i in 0 until 3) {
        val t = (phase + i * 0.33f) % 1f
        val zSize = radius * (0.14f + i * 0.04f)
        val zx = center.x + radius * (0.62f + t * 0.42f)
        val zy = center.y - radius * (0.45f + t * 0.85f)
        val alpha = (sin(t * PI).toFloat()).coerceIn(0f, 1f)

        val zPath = Path().apply {
            moveTo(zx - zSize * 0.5f, zy - zSize * 0.5f)
            lineTo(zx + zSize * 0.5f, zy - zSize * 0.5f)
            lineTo(zx - zSize * 0.5f, zy + zSize * 0.5f)
            lineTo(zx + zSize * 0.5f, zy + zSize * 0.5f)
        }
        drawPath(
            path = zPath,
            color = Color(0xFFE8EAF6).copy(alpha = alpha),
            style = Stroke(
                width = zSize * 0.22f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}
