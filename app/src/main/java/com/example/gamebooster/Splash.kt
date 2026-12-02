package com.example.gamebooster

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun Root() {
    var showSplash by remember { mutableStateOf(true) }
    if (showSplash) DragonSplash { showSplash = false } else Home()
}

private fun halfDragon(): Path = Path().apply {
    moveTo(44f, 32f); lineTo(35f, 8f); lineTo(41f, 28f)
    moveTo(38f, 38f); lineTo(20f, 18f); lineTo(33f, 42f)
    moveTo(50f, 16f); lineTo(44f, 30f); lineTo(37f, 42f); lineTo(36f, 56f)
    lineTo(42f, 68f); lineTo(46f, 80f); lineTo(50f, 86f)
    moveTo(38f, 46f); lineTo(46f, 49f)
    moveTo(36f, 56f); lineTo(20f, 52f); lineTo(8f, 58f); lineTo(5f, 66f)
    lineTo(18f, 60f); lineTo(37f, 63f)
    moveTo(46f, 62f); lineTo(50f, 67f)
}

private fun DrawScope.drawHalf(path: Path) {
    val layers = listOf(7f to 0.08f, 4f to 0.15f, 2f to 0.3f, 0.9f to 1f)
    for ((w, a) in layers) {
        drawPath(
            path,
            Color(0xFF4FC3F7).copy(alpha = a),
            style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
    drawCircle(Color(0xFF80F0FF), radius = 2f, center = Offset(42f, 47.5f))
}

@Composable
fun DragonSplash(onDone: () -> Unit) {
    val p = remember { Animatable(0f) }
    val half = remember { halfDragon() }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(1800, easing = FastOutSlowInEasing))
        delay(400)
        onDone()
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xFF050B14)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(280.dp).alpha(p.value)) {
                val k = size.minDimension / 100f
                val sc = 0.5f + 0.5f * p.value
                withTransform({
                    scale(sc, sc, Offset(size.width / 2, size.height / 2))
                    scale(k, k, Offset.Zero)
                }) {
                    drawHalf(half)
                    withTransform({ scale(-1f, 1f, Offset(50f, 0f)) }) { drawHalf(half) }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "GAME BOOSTER",
                color = Color.White,
                fontSize = 22.sp,
                letterSpacing = 6.sp,
                modifier = Modifier.alpha(p.value)
            )
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { p.value }, modifier = Modifier.width(160.dp))
        }
    }
}
