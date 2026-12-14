package com.example.tapedot.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.tapedot.ui.theme.Ndot82
import com.example.tapedot.ui.theme.NothingRed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedCassette(
    songTitle: String,
    artistName: String,
    isPlaying: Boolean,
    progress: Float,
    showScrews: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == Color.Black
    val textMeasurer = rememberTextMeasurer()

    var rotationDegrees by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (isPlaying) {
            val now = withFrameNanos { it }
            val deltaSeconds = (now - lastFrameNanos) / 1_000_000_000f
            lastFrameNanos = now
            rotationDegrees = (rotationDegrees + deltaSeconds * 125f) % 360f
        }
    }

    val shellBase = if (isDark) Color(0xFF171717) else Color(0xFF242424)
    val shellBorder = if (isDark) Color(0xFF3A3A3A) else Color(0xFF444444)
    val labelBg = if (isDark) Color(0xFFDCD9D0) else Color(0xFFE6E3DA) // Distressed warm paper label
    val labelInk = Color(0xFF141414)
    val tapeColor = Color(0xFF1F1B18)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.58f)
    ) {
        val w = size.width
        val h = size.height
        val corner = w * 0.045f

        // 1. Translucent smoked shell
        drawRoundRect(
            color = shellBase,
            size = size,
            cornerRadius = CornerRadius(corner, corner)
        )
        drawRoundRect(
            color = shellBorder,
            size = size,
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 2.dp.toPx())
        )

        // Weathered scuffs & scratches on plastic casing
        drawLine(Color.White.copy(alpha = 0.08f), Offset(w * 0.06f, h * 0.09f), Offset(w * 0.24f, h * 0.06f), 1.dp.toPx())
        drawLine(Color.White.copy(alpha = 0.06f), Offset(w * 0.76f, h * 0.89f), Offset(w * 0.93f, h * 0.84f), 1.dp.toPx())
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(w * 0.12f, h * 0.86f), Offset(w * 0.29f, h * 0.93f), 1.2.dp.toPx())

        if (showScrews) {
            val sOff = w * 0.046f
            val sRad = w * 0.013f
            listOf(Offset(sOff, sOff), Offset(w - sOff, sOff), Offset(sOff, h - sOff), Offset(w - sOff, h - sOff)).forEach { pos ->
                drawCircle(color = shellBorder, radius = sRad, center = pos)
                drawLine(color = shellBase, start = Offset(pos.x - sRad * 0.5f, pos.y), end = Offset(pos.x + sRad * 0.5f, pos.y), strokeWidth = 1.dp.toPx())
            }
        }

        // 2. Distressed Paper Label
        val lLeft = w * 0.085f
        val lTop = h * 0.10f
        val lW = w * 0.83f
        val lH = h * 0.62f

        drawRoundRect(
            color = labelBg,
            topLeft = Offset(lLeft, lTop),
            size = Size(lW, lH),
            cornerRadius = CornerRadius(corner * 0.45f, corner * 0.45f)
        )

        // Worn creases / age marks on label
        drawLine(Color(0xFFB5B0A4), Offset(lLeft + lW * 0.72f, lTop), Offset(lLeft + lW * 0.85f, lTop + lH * 0.35f), 1.dp.toPx())
        drawLine(Color(0xFFB5B0A4), Offset(lLeft, lTop + lH * 0.78f), Offset(lLeft + lW * 0.18f, lTop + lH), 1.dp.toPx())

        // Signature Nothing Red Accent Dot
        drawCircle(
            color = NothingRed,
            radius = w * 0.014f,
            center = Offset(lLeft + w * 0.052f, lTop + lH * 0.82f)
        )

        // Title & Artist on label
        val titleLayout = textMeasurer.measure(
            text = AnnotatedString(songTitle.uppercase()),
            style = TextStyle(
                color = labelInk,
                fontFamily = Ndot82,
                fontSize = (w * 0.034f).toSp()
            ),
            maxLines = 1,
            constraints = Constraints(maxWidth = (lW * 0.90f).toInt().coerceAtLeast(10))
        )
        drawText(titleLayout, topLeft = Offset(lLeft + (lW - titleLayout.size.width) / 2f, lTop + h * 0.032f))

        val artistLayout = textMeasurer.measure(
            text = AnnotatedString(artistName.uppercase()),
            style = TextStyle(
                color = labelInk.copy(alpha = 0.78f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = (w * 0.023f).toSp()
            ),
            maxLines = 1,
            constraints = Constraints(maxWidth = (lW * 0.88f).toInt().coerceAtLeast(10))
        )
        drawText(artistLayout, topLeft = Offset(lLeft + (lW - artistLayout.size.width) / 2f, lTop + h * 0.095f))

        // SIDE A Marker
        val sideLayout = textMeasurer.measure(
            text = AnnotatedString("SIDE
  A"),
            style = TextStyle(color = labelInk, fontFamily = Ndot82, fontSize = (w * 0.025f).toSp())
        )
        drawText(sideLayout, topLeft = Offset(lLeft + w * 0.032f, lTop + lH * 0.42f))

        // Custom requested label text: TAPEDOT IS AWESOME!
        val mottoLayout = textMeasurer.measure(
            text = AnnotatedString("TAPEDOT IS AWESOME!"),
            style = TextStyle(
                color = labelInk.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = (w * 0.022f).toSp()
            ),
            maxLines = 1
        )
        drawText(
            mottoLayout,
            topLeft = Offset(lLeft + (lW - mottoLayout.size.width) / 2f, lTop + lH * 0.78f)
        )

        // 3. Tape Window & Reels
        val winLeft = w * 0.22f
        val winTop = h * 0.34f
        val winW = w * 0.56f
        val winH = h * 0.27f

        drawRoundRect(
            color = Color(0xFF0E0E0E),
            topLeft = Offset(winLeft, winTop),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(winH * 0.46f, winH * 0.46f)
        )

        val leftC = Offset(w * 0.35f, winTop + winH / 2f)
        val rightC = Offset(w * 0.65f, winTop + winH / 2f)
        val hubR = winH * 0.34f
        val minR = hubR * 1.12f
        val maxR = winH * 0.85f

        val clProg = progress.coerceIn(0f, 1f)
        val lTapeR = minR + (maxR - minR) * (1f - clProg)
        val rTapeR = minR + (maxR - minR) * clProg

        drawCircle(color = tapeColor, radius = lTapeR, center = leftC)
        drawCircle(color = tapeColor, radius = rTapeR, center = rightC)

        drawTapeHub(leftC, hubR, -rotationDegrees)
        drawTapeHub(rightC, hubR, -rotationDegrees * 1.12f)

        // 4. Bottom Head Bridge
        val bridgePath = Path().apply {
            moveTo(w * 0.22f, h)
            lineTo(w * 0.26f, h * 0.78f)
            lineTo(w * 0.74f, h * 0.78f)
            lineTo(w * 0.78f, h)
            close()
        }
        drawPath(path = bridgePath, color = shellBorder.copy(alpha = 0.45f))
        drawPath(path = bridgePath, color = shellBorder, style = Stroke(width = 1.dp.toPx()))

        drawRect(
            color = tapeColor,
            topLeft = Offset(w * 0.35f, h * 0.93f),
            size = Size(w * 0.30f, h * 0.025f)
        )
    }
}

private fun DrawScope.drawTapeHub(center: Offset, r: Float, angle: Float) {
    drawCircle(color = Color(0xFFE5E5E5), radius = r, center = center)
    drawCircle(color = Color(0xFF0E0E0E), radius = r * 0.60f, center = center)

    rotate(degrees = angle, pivot = center) {
        for (i in 0 until 6) {
            val rad = Math.toRadians(i * 60.0)
            drawLine(
                color = Color.Black,
                start = Offset(center.x + (r * 0.40f * cos(rad)).toFloat(), center.y + (r * 0.40f * sin(rad)).toFloat()),
                end = Offset(center.x + (r * 0.65f * cos(rad)).toFloat(), center.y + (r * 0.65f * sin(rad)).toFloat()),
                strokeWidth = r * 0.15f,
                cap = StrokeCap.Round
            )
        }
    }
}
