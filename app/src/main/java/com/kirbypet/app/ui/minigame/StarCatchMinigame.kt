package com.kirbypet.app.ui.minigame

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class FallingKind {
    WARP_STAR,
    MAXIM_TOMATO,
    GORDO,
}

private data class FallingItem(
    val id: Int,
    val kind: FallingKind,
    val xFraction: Float,
    val yFraction: Float,
    val speedPerSec: Float,
)

@Composable
fun StarCatchMinigame(
    onExit: () -> Unit,
    onFinished: (score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var score by remember { mutableIntStateOf(0) }
    var starsEarned by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var timeRemainingSec by remember { mutableFloatStateOf(30f) }
    var isGameOver by remember { mutableStateOf(false) }

    var kirbyXFraction by remember { mutableFloatStateOf(0.5f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val items = remember { mutableStateListOf<FallingItem>() }

    LaunchedEffect(isGameOver) {
        if (isGameOver) return@LaunchedEffect
        var lastNanos = 0L
        var spawnTimer = 0f
        var nextId = 1

        while (!isGameOver) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                timeRemainingSec = (timeRemainingSec - dt).coerceAtLeast(0f)
                if (timeRemainingSec <= 0f) {
                    isGameOver = true
                    return@withFrameNanos
                }

                spawnTimer += dt
                val spawnInterval = (0.62f - (30f - timeRemainingSec) * 0.008f).coerceAtLeast(0.32f)
                if (spawnTimer >= spawnInterval) {
                    spawnTimer = 0f
                    val roll = Random.nextFloat()
                    val kind = when {
                        roll < 0.62f -> FallingKind.WARP_STAR
                        roll < 0.78f -> FallingKind.MAXIM_TOMATO
                        else -> FallingKind.GORDO
                    }
                    items.add(
                        FallingItem(
                            id = nextId++,
                            kind = kind,
                            xFraction = Random.nextFloat() * 0.84f + 0.08f,
                            yFraction = -0.05f,
                            speedPerSec = Random.nextFloat() * 0.28f + 0.34f,
                        ),
                    )
                }

                val kirbyY = 0.86f
                val hitRadius = 0.085f
                val iterator = items.listIterator()
                while (iterator.hasNext()) {
                    val item = iterator.next()
                    val newY = item.yFraction + item.speedPerSec * dt
                    val dist = hypot(item.xFraction - kirbyXFraction, newY - kirbyY)

                    if (dist < hitRadius) {
                        when (item.kind) {
                            FallingKind.WARP_STAR -> {
                                score += 10
                                starsEarned += 2
                            }
                            FallingKind.MAXIM_TOMATO -> {
                                score += 25
                                starsEarned += 5
                            }
                            FallingKind.GORDO -> {
                                lives = (lives - 1).coerceAtLeast(0)
                                if (lives <= 0) {
                                    isGameOver = true
                                }
                            }
                        }
                        iterator.remove()
                    } else if (newY > 1.08f) {
                        iterator.remove()
                    } else {
                        iterator.set(item.copy(yFraction = newY))
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A237E),
                        Color(0xFF3949AB),
                        Color(0xFF81D4FA),
                    ),
                ),
            ),
    ) {
        // Playfield Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(isGameOver) {
                    if (isGameOver) return@pointerInput
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        val width = canvasSize.width.coerceAtLeast(1).toFloat()
                        kirbyXFraction = (kirbyXFraction + dragAmount / width).coerceIn(0.08f, 0.92f)
                    }
                },
        ) {
            // Subtle background stars
            val bgStarColor = Color.White.copy(alpha = 0.35f)
            for (i in 0 until 18) {
                val sx = ((i * 73 + 19) % 100) / 100f * size.width
                val sy = ((i * 41 + 7) % 65) / 100f * size.height
                drawCircle(color = bgStarColor, radius = (i % 3 + 1.5f) * density, center = Offset(sx, sy))
            }

            // Soft Dream Land ground hill
            drawOval(
                color = Color(0xFF81C784),
                topLeft = Offset(-size.width * 0.15f, size.height * 0.90f),
                size = Size(size.width * 1.3f, size.height * 0.22f),
            )

            // Draw falling items
            items.forEach { item ->
                val cx = item.xFraction * size.width
                val cy = item.yFraction * size.height
                when (item.kind) {
                    FallingKind.WARP_STAR -> drawWarpStar(Offset(cx, cy), radius = 22.dp.toPx())
                    FallingKind.MAXIM_TOMATO -> drawMaximTomato(Offset(cx, cy), radius = 20.dp.toPx())
                    FallingKind.GORDO -> drawGordo(Offset(cx, cy), radius = 20.dp.toPx())
                }
            }

            // Draw mini vector Kirby at the bottom
            val kirbyCenter = Offset(kirbyXFraction * size.width, size.height * 0.86f)
            drawMiniKirby(kirbyCenter, radius = 28.dp.toPx())
        }

        // Live Top Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xCC12183A),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Puntos: $score",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "★ +$starsEarned",
                        color = Color(0xFFFFD54F),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (timeRemainingSec <= 5f) Color(0xFFE53935) else Color(0xFF3949AB),
                ) {
                    Text(
                        text = "${timeRemainingSec.toInt()}s",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onExit,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Salir",
                        )
                    }
                }
            }
        }

        // Game Over Overlay Card
        if (isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (lives <= 0) "¡Cuidado con los Gordos!" else "¡Tiempo terminado!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Puntuación final: $score",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFF3C4),
                        ) {
                            Text(
                                text = "Ganaste ★ $starsEarned monedas",
                                color = Color(0xFF7A4F01),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onFinished(score, starsEarned) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFB300),
                                contentColor = Color(0xFF3E2723),
                            ),
                        ) {
                            Text(
                                text = "Reclamar ★",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWarpStar(center: Offset, radius: Float) {
    val path = Path()
    val innerRadius = radius * 0.46f
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) radius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = Color(0xFFFFD54F))
    drawPath(path = path, color = Color(0xFFFFA000), style = Stroke(width = 3f))
}

private fun DrawScope.drawMaximTomato(center: Offset, radius: Float) {
    // Red tomato body
    drawCircle(color = Color(0xFFE53935), radius = radius, center = center)
    // Green stem
    drawOval(
        color = Color(0xFF43A047),
        topLeft = Offset(center.x - radius * 0.45f, center.y - radius * 1.1f),
        size = Size(radius * 0.9f, radius * 0.35f),
    )
    // White "M" mark
    val mPath = Path().apply {
        moveTo(center.x - radius * 0.42f, center.y + radius * 0.35f)
        lineTo(center.x - radius * 0.42f, center.y - radius * 0.32f)
        lineTo(center.x, center.y + radius * 0.08f)
        lineTo(center.x + radius * 0.42f, center.y - radius * 0.32f)
        lineTo(center.x + radius * 0.42f, center.y + radius * 0.35f)
    }
    drawPath(
        path = mPath,
        color = Color.White,
        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGordo(center: Offset, radius: Float) {
    // 8 spikes around dark body
    for (i in 0 until 8) {
        val angle = (i * 45.0) * PI / 180.0
        val tip = Offset(
            x = center.x + (radius * 1.45f * cos(angle)).toFloat(),
            y = center.y + (radius * 1.45f * sin(angle)).toFloat(),
        )
        drawLine(
            color = Color(0xFF37474F),
            start = center,
            end = tip,
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(color = Color(0xFF263238), radius = radius * 0.92f, center = center)
    // Menacing eyes
    drawCircle(color = Color.White, radius = radius * 0.22f, center = Offset(center.x - radius * 0.3f, center.y - radius * 0.1f))
    drawCircle(color = Color.White, radius = radius * 0.22f, center = Offset(center.x + radius * 0.3f, center.y - radius * 0.1f))
    drawCircle(color = Color(0xFF111111), radius = radius * 0.1f, center = Offset(center.x - radius * 0.3f, center.y - radius * 0.1f))
    drawCircle(color = Color(0xFF111111), radius = radius * 0.1f, center = Offset(center.x + radius * 0.3f, center.y - radius * 0.1f))
}

private fun DrawScope.drawMiniKirby(center: Offset, radius: Float) {
    // Feet
    drawOval(
        color = Color(0xFFD81B60),
        topLeft = Offset(center.x - radius * 0.95f, center.y + radius * 0.55f),
        size = Size(radius * 0.85f, radius * 0.45f),
    )
    drawOval(
        color = Color(0xFFD81B60),
        topLeft = Offset(center.x + radius * 0.10f, center.y + radius * 0.55f),
        size = Size(radius * 0.85f, radius * 0.45f),
    )
    // Arms
    drawCircle(color = Color(0xFFFF9EC4), radius = radius * 0.35f, center = Offset(center.x - radius * 0.9f, center.y))
    drawCircle(color = Color(0xFFFF9EC4), radius = radius * 0.35f, center = Offset(center.x + radius * 0.9f, center.y))
    // Pink round body
    drawCircle(color = Color(0xFFFF9EC4), radius = radius, center = center)
    // Eyes
    drawOval(
        color = Color(0xFF1A237E),
        topLeft = Offset(center.x - radius * 0.36f, center.y - radius * 0.42f),
        size = Size(radius * 0.22f, radius * 0.45f),
    )
    drawOval(
        color = Color(0xFF1A237E),
        topLeft = Offset(center.x + radius * 0.14f, center.y - radius * 0.42f),
        size = Size(radius * 0.22f, radius * 0.45f),
    )
    // Eye highlights
    drawCircle(color = Color.White, radius = radius * 0.07f, center = Offset(center.x - radius * 0.25f, center.y - radius * 0.28f))
    drawCircle(color = Color.White, radius = radius * 0.07f, center = Offset(center.x + radius * 0.25f, center.y - radius * 0.28f))
    // Cheeks
    drawOval(
        color = Color(0xFFFF5C8D),
        topLeft = Offset(center.x - radius * 0.68f, center.y + radius * 0.02f),
        size = Size(radius * 0.3f, radius * 0.16f),
    )
    drawOval(
        color = Color(0xFFFF5C8D),
        topLeft = Offset(center.x + radius * 0.38f, center.y + radius * 0.02f),
        size = Size(radius * 0.3f, radius * 0.16f),
    )
}
