package com.example.bubbleclock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Sementara memakai font bawaan. Font Inflate bisa ditambahkan nanti.
private val BubbleFont = FontFamily.SansSerif

private data class DigitPaint(val fill: Color, val inner: Color?, val outer: Color)

// Urutan: jam puluhan, jam satuan, menit puluhan, menit satuan.
private val DigitPalettes = listOf(
    DigitPaint(fill = Color(0xFF1D6A6D), inner = Color(0xFFA8EEF8), outer = Color(0xFF04393F)),
    DigitPaint(fill = Color(0xFFA8EEF8), inner = null, outer = Color(0xFF04393F)),
    DigitPaint(fill = Color(0xFF6BD3FA), inner = null, outer = Color(0xFF04393F)),
    DigitPaint(fill = Color(0xFF41717E), inner = Color(0xFFC8F6FF), outer = Color(0xFF04393F))
)

private val DateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())

@Composable
fun BubbleClockFace(modifier: Modifier = Modifier) {
    val now by produceState(initialValue = LocalTime.now()) {
        while (true) {
            value = LocalTime.now()
            delay(1_000L)
        }
    }

    val digits = String.format(Locale.ROOT, "%02d%02d", now.hour, now.minute)
    val dateText = LocalDate.now().format(DateFormatter)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A2A8F), Color(0xFF1B5FD9), Color(0xFF0A1F7A))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            sparkle(size.width * 0.24f, size.height * 0.38f, 48.dp.toPx(), Color(0xFF5C9BFF))
            sparkle(size.width * 0.74f, size.height * 0.60f, 34.dp.toPx(), Color(0xFF5C9BFF))
        }

        BasicText(
            text = dateText,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, top = 24.dp),
            style = TextStyle(color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        )

        BubbleDigitGroup(
            digits = digits,
            fontSize = 190.sp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun BubbleDigitGroup(digits: String, fontSize: TextUnit, modifier: Modifier = Modifier) {
    val colStep = 118.dp
    val rowStep = 160.dp

    Box(modifier = modifier) {
        digits.forEachIndexed { i, ch ->
            val col = i % 2
            val row = i / 2
            BubbleDigit(
                char = ch,
                paint = DigitPalettes[i],
                fontSize = fontSize,
                modifier = Modifier.offset(colStep * col, rowStep * row)
            )
        }
    }
}

@Composable
private fun BubbleDigit(char: Char, paint: DigitPaint, fontSize: TextUnit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val outerStrokePx = with(density) { 16.dp.toPx() }
    val innerStrokePx = with(density) { 6.dp.toPx() }
    val base = TextStyle(fontFamily = BubbleFont, fontSize = fontSize, fontWeight = FontWeight.Black)
    val text = char.toString()

    Box(modifier = modifier) {
        BasicText(
            text = text,
            style = base.copy(
                color = paint.outer,
                drawStyle = Stroke(width = outerStrokePx, join = StrokeJoin.Round)
            )
        )
        paint.inner?.let { inner ->
            BasicText(
                text = text,
                style = base.copy(
                    color = inner,
                    drawStyle = Stroke(width = innerStrokePx, join = StrokeJoin.Round)
                )
            )
        }
        BasicText(text = text, style = base.copy(color = paint.fill))
    }
}

private fun DrawScope.sparkle(cx: Float, cy: Float, r: Float, color: Color) {
    val k = r * 0.16f
    val path = Path().apply {
        moveTo(cx, cy - r)
        quadraticTo(cx + k, cy - k, cx + r, cy)
        quadraticTo(cx + k, cy + k, cx, cy + r)
        quadraticTo(cx - k, cy + k, cx - r, cy)
        quadraticTo(cx - k, cy - k, cx, cy - r)
        close()
    }
    drawPath(path, color)
}
