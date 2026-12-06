package com.ampwgen_android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vector-crisp ampwGEN brand wordmark + golden shooting star, matching icons/ampwgen-logo.svg.
 */
@Composable
fun AmpwGenLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.semantics { contentDescription = "ampwGEN logo. Tap for a passphrase tip." },
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                    append("ampw")
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Black)) {
                    append("GEN")
                }
            },
            style = TextStyle(
                color = Color.White,
                fontSize = 32.sp,
                letterSpacing = (-0.8).sp,
                shadow = Shadow(
                    color = Color(0x8C052E12),
                    offset = Offset(0f, 3f),
                    blurRadius = 6f,
                ),
            ),
            modifier = Modifier.padding(top = 12.dp, end = 22.dp),
        )

        // Shooting star & sparkle trail over "GEN"
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(width = 72.dp, height = 28.dp),
        ) {
            val w = size.width
            val h = size.height

            // Dashed golden arc
            val upperTrail = Path().apply {
                moveTo(w * 0.12f, h * 0.72f)
                quadraticTo(w * 0.38f, h * 0.34f, w * 0.64f, h * 0.38f)
            }
            drawPath(
                path = upperTrail,
                color = Color(0xD9FFE047),
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f),
                ),
            )

            // Subtle lower arc
            val lowerTrail = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                quadraticTo(w * 0.42f, h * 0.56f, w * 0.65f, h * 0.54f)
            }
            drawPath(
                path = lowerTrail,
                color = Color(0xA6FFF59D),
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
            )

            // Sparkle dots
            drawCircle(
                color = Color(0xCCFFE047),
                radius = 1.6.dp.toPx(),
                center = Offset(w * 0.05f, h * 0.82f),
            )
            drawCircle(
                color = Color(0xBFFFD500),
                radius = 1.3.dp.toPx(),
                center = Offset(w * 0.30f, h * 0.25f),
            )

            // 5-point star rotated 12 degrees
            val cx = w * 0.80f
            val cy = h * 0.46f
            val outerR = 8.5.dp.toPx()
            val innerR = 3.7.dp.toPx()
            val starPath = Path().apply {
                for (i in 0 until 10) {
                    val angle = (-90.0 + i * 36.0) * PI / 180.0
                    val r = if (i % 2 == 0) outerR else innerR
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }

            rotate(degrees = 12f, pivot = Offset(cx, cy)) {
                drawPath(
                    path = starPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFF176),
                            Color(0xFFFFD500),
                            Color(0xFFF5B000),
                        ),
                        start = Offset(cx - outerR, cy - outerR),
                        end = Offset(cx + outerR, cy + outerR),
                    ),
                )
                drawPath(
                    path = starPath,
                    color = Color.White,
                    style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round),
                )
            }
        }
    }
}
