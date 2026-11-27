package com.kirbypet.app.ui.canvas

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.kirbypet.app.model.RoomType
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun RoomBackground(
    room: RoomType,
    isLampOff: Boolean,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "room_ambient")

    val ambientPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_phase",
    )

    val nightProgress by animateFloatAsState(
        targetValue = if (room == RoomType.BEDROOM && isLampOff) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "night_progress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        when (room) {
            RoomType.KITCHEN -> drawKitchenBackground()
            RoomType.PLAYROOM -> drawPlayroomBackground(ambientPhase)
            RoomType.BATHROOM -> drawBathroomBackground(ambientPhase)
            RoomType.BEDROOM -> drawBedroomBackground(nightProgress, ambientPhase)
        }
    }
}

private fun DrawScope.drawKitchenBackground() {
    val w = size.width
    val h = size.height
    val floorY = h * 0.72f

    // Warm cream wall
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF8E7), Color(0xFFFFECC7)),
            startY = 0f,
            endY = floorY,
        ),
        size = Size(w, floorY),
    )

    // Sunny window
    val winW = w * 0.42f
    val winH = h * 0.24f
    val winX = w * 0.29f
    val winY = h * 0.14f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9BE7FF), Color(0xFFE1F8FF)),
            startY = winY,
            endY = winY + winH,
        ),
        topLeft = Offset(winX, winY),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f),
    )
    // Sun in window
    drawCircle(
        color = Color(0xFFFFF176),
        radius = winW * 0.14f,
        center = Offset(winX + winW * 0.75f, winY + winH * 0.30f),
    )
    // Window frame & panes
    drawRoundRect(
        color = Color(0xFFD7A86E),
        topLeft = Offset(winX, winY),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 10f),
    )
    drawLine(
        color = Color(0xFFD7A86E),
        start = Offset(winX + winW / 2f, winY),
        end = Offset(winX + winW / 2f, winY + winH),
        strokeWidth = 8f,
    )
    drawLine(
        color = Color(0xFFD7A86E),
        start = Offset(winX, winY + winH / 2f),
        end = Offset(winX + winW, winY + winH / 2f),
        strokeWidth = 8f,
    )

    // Wooden counter edge
    drawRect(
        color = Color(0xFFE0A96D),
        topLeft = Offset(0f, floorY - h * 0.045f),
        size = Size(w, h * 0.045f),
    )
    drawRect(
        color = Color(0xFFC48B4E),
        topLeft = Offset(0f, floorY - h * 0.01f),
        size = Size(w, h * 0.01f),
    )

    // Pastel pink / mint checkered floor
    val cols = 8
    val rows = 4
    val tileW = w / cols
    val tileH = (h - floorY) / rows
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val isPink = (r + c) % 2 == 0
            drawRect(
                color = if (isPink) Color(0xFFFFD6E5) else Color(0xFFD4F5E9),
                topLeft = Offset(c * tileW, floorY + r * tileH),
                size = Size(tileW + 1f, tileH + 1f),
            )
        }
    }
}

private fun DrawScope.drawPlayroomBackground(phase: Float) {
    val w = size.width
    val h = size.height

    // Dream Land sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF7AD7FF), Color(0xFFC5F0FF), Color(0xFFEAFBFF)),
        ),
        size = size,
    )

    // Subtle pastel rainbow arc
    val rainbowColors = listOf(
        Color(0x44FF8A80),
        Color(0x44FFD180),
        Color(0x44FFFF8D),
        Color(0x44B9F6CA),
        Color(0x4480D8FF),
    )
    rainbowColors.forEachIndexed { idx, color ->
        val inset = w * 0.06f + idx * 16f
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(inset, h * 0.22f + idx * 16f),
            size = Size(w - inset * 2f, w - inset * 2f),
            style = Stroke(width = 16f),
        )
    }

    // Fluffy drifting clouds
    val drift = sin(phase) * w * 0.03f
    drawCloud(Offset(w * 0.22f + drift, h * 0.20f), w * 0.14f)
    drawCloud(Offset(w * 0.78f - drift, h * 0.16f), w * 0.16f)
    drawCloud(Offset(w * 0.52f + drift * 0.6f, h * 0.30f), w * 0.11f)

    // Rolling Dream Land green hills
    val backHill = Path().apply {
        moveTo(0f, h * 0.72f)
        quadraticTo(w * 0.28f, h * 0.56f, w * 0.58f, h * 0.70f)
        quadraticTo(w * 0.82f, h * 0.80f, w, h * 0.64f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(backHill, color = Color(0xFF8BE28E))

    val frontHill = Path().apply {
        moveTo(0f, h * 0.78f)
        quadraticTo(w * 0.35f, h * 0.68f, w * 0.68f, h * 0.76f)
        quadraticTo(w * 0.88f, h * 0.82f, w, h * 0.74f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(frontHill, color = Color(0xFF66D172))
}

private fun DrawScope.drawCloud(center: Offset, width: Float) {
    val r = width * 0.35f
    drawCircle(Color(0xF0FFFFFF), radius = r, center = center)
    drawCircle(Color(0xF0FFFFFF), radius = r * 0.82f, center = Offset(center.x - r * 0.9f, center.y + r * 0.22f))
    drawCircle(Color(0xF0FFFFFF), radius = r * 0.82f, center = Offset(center.x + r * 0.9f, center.y + r * 0.22f))
}

private fun DrawScope.drawBathroomBackground(phase: Float) {
    val w = size.width
    val h = size.height

    // Aqua/mint tiled wall
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFD5F9F6), Color(0xFFB3EFEA)),
        ),
        size = size,
    )

    val tileSize = w / 7f
    val gridColor = Color(0x55FFFFFF)
    var x = 0f
    while (x <= w) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 3f)
        x += tileSize
    }
    var y = 0f
    while (y <= h) {
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 3f)
        y += tileSize
    }

    // Gentle shimmering water/bubble band at bottom
    val waterY = h * 0.76f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x887CE3F5), Color(0xCC53C8E8)),
            startY = waterY,
            endY = h,
        ),
        topLeft = Offset(0f, waterY),
        size = Size(w, h - waterY),
    )

    // Floating bubble circles
    for (i in 0 until 10) {
        val bx = w * (0.08f + (i * 0.095f))
        val bob = sin(phase + i * 0.9f) * 14f
        val by = waterY + (i % 3) * 28f + bob
        val br = 12f + (i % 4) * 7f
        drawCircle(
            color = Color(0x66FFFFFF),
            radius = br,
            center = Offset(bx, by),
        )
        drawCircle(
            color = Color(0xBBFFFFFF),
            radius = br,
            center = Offset(bx, by),
            style = Stroke(width = 2.5f),
        )
    }
}

private fun DrawScope.drawBedroomBackground(
    nightProgress: Float,
    phase: Float,
) {
    val w = size.width
    val h = size.height

    val topColor = lerp(Color(0xFFDCCBFF), Color(0xFF14183D), nightProgress)
    val bottomColor = lerp(Color(0xFFF3E5F5), Color(0xFF23255E), nightProgress)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
        ),
        size = size,
    )

    // Starry window
    val winW = w * 0.44f
    val winH = h * 0.26f
    val winX = w * 0.28f
    val winY = h * 0.13f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A237E), Color(0xFF3949AB)),
            startY = winY,
            endY = winY + winH,
        ),
        topLeft = Offset(winX, winY),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(20f, 20f),
    )

    // Crescent moon in window
    val moonCenter = Offset(winX + winW * 0.72f, winY + winH * 0.34f)
    val moonR = winW * 0.13f
    drawCircle(
        color = Color(0xFFFFF59D),
        radius = moonR,
        center = moonCenter,
    )
    drawCircle(
        color = Color(0xFF283593),
        radius = moonR * 0.85f,
        center = Offset(moonCenter.x + moonR * 0.38f, moonCenter.y - moonR * 0.15f),
    )

    // Window frame
    val frameColor = lerp(Color(0xFFB39DDB), Color(0xFF454A8A), nightProgress)
    drawRoundRect(
        color = frameColor,
        topLeft = Offset(winX, winY),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(20f, 20f),
        style = Stroke(width = 10f),
    )

    // Twinkling stars (in window always, and across room when lamp is off)
    val windowStars = listOf(
        Offset(winX + winW * 0.22f, winY + winH * 0.28f),
        Offset(winX + winW * 0.42f, winY + winH * 0.62f),
        Offset(winX + winW * 0.26f, winY + winH * 0.74f),
    )
    windowStars.forEachIndexed { idx, pos ->
        val twinkle = 0.55f + 0.45f * sin(phase * 1.5f + idx * 1.3f)
        drawCircle(
            color = Color(0xFFFFF9C4).copy(alpha = twinkle),
            radius = 5f,
            center = pos,
        )
    }

    if (nightProgress > 0.05f) {
        val roomStars = listOf(
            Offset(w * 0.12f, h * 0.14f),
            Offset(w * 0.86f, h * 0.18f),
            Offset(w * 0.15f, h * 0.36f),
            Offset(w * 0.88f, h * 0.40f),
            Offset(w * 0.20f, h * 0.54f),
            Offset(w * 0.82f, h * 0.56f),
        )
        roomStars.forEachIndexed { idx, pos ->
            val twinkle = (0.45f + 0.55f * sin(phase * 1.8f + idx * 1.1f)) * nightProgress
            drawCircle(
                color = Color(0xFFFFF59D).copy(alpha = twinkle),
                radius = 4.5f + (idx % 2) * 2.5f,
                center = pos,
            )
        }
    }

    // Cozy floor / rug
    val floorColor = lerp(Color(0xFFC5B4E3), Color(0xFF1A1C47), nightProgress)
    drawRect(
        color = floorColor,
        topLeft = Offset(0f, h * 0.76f),
        size = Size(w, h * 0.24f),
    )
}
