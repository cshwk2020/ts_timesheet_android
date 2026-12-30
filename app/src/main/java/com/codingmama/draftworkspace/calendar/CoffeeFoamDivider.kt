package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CoffeeFoamDivider(
    modifier: Modifier = Modifier,
    foamColor: Color = Color(0xFFFFFCF7),
    cremaColor: Color = Color(0xFFB8895E),
    coffeeBgColor: Color = Color(0xFFF3EBE1) // match your Day grid background below
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val w = size.width
        val h = size.height
        val waves = 4.5f // matches the organic crest count in your red sketch
        val segmentW = w / waves
        val baseY = h * 0.48f
        val amp = h * 0.30f

        // 1. Continuous wavy boundary path
        val wavePath = Path().apply {
            moveTo(0f, baseY)
            var x = 0f
            var i = 0
            while (x < w + segmentW) {
                val peakY = if (i % 2 == 0) baseY - amp else baseY + amp
                val nextX = x + segmentW
                val midX = (x + nextX) / 2f
                cubicTo(
                    x1 = x + segmentW * 0.35f, y1 = baseY,
                    x2 = midX - segmentW * 0.15f, y2 = peakY,
                    x3 = midX, y3 = peakY
                )
                cubicTo(
                    x1 = midX + segmentW * 0.15f, y1 = peakY,
                    x2 = nextX - segmentW * 0.35f, y2 = baseY,
                    x3 = nextX, y3 = baseY
                )
                x = nextX
                i++
            }
        }

        // 2. Coffee fill BELOW the wave
        val coffeeFill = Path().apply {
            addPath(wavePath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = coffeeFill, color = coffeeBgColor)

        // 3. Soft crema gradient ribbon right under the foam edge
        val cremaStroke = Brush.verticalGradient(
            colors = listOf(cremaColor.copy(alpha = 0.70f), cremaColor.copy(alpha = 0.0f)),
            startY = baseY - amp,
            endY = h
        )
        drawPath(
            path = wavePath,
            brush = cremaStroke,
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
        )

        // 4. White milk-foam fill ABOVE the wave
        val foamFill = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, baseY)
            addPath(wavePath)
            lineTo(0f, 0f)
            close()
        }
        drawPath(path = foamFill, color = foamColor)

        // 5. Crisp thin foam-to-crema lip so it pops on bright screens
        drawPath(
            path = wavePath,
            color = Color(0xFFE6D5C3),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}


@Preview(showBackground = true, widthDp = 412, heightDp = 240)
@Composable
private fun CoffeeFoamDividerPreview() {
    val foamColor = Color(0xFFFFFCF7)
    val cremaColor = Color(0xFFB8895E)
    val coffeeBgColor = Color(0xFFF3EBE1)

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(coffeeBgColor)
        ) {
            // Top header sits in the "milk foam" zone
            Text(
                text = "<   Wed, 30 Dec 2026   >",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF4A2815),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(foamColor)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )

            CoffeeFoamDivider(
                foamColor = foamColor,
                cremaColor = cremaColor,
                coffeeBgColor = coffeeBgColor
            )

            // Sample Day grid rows below the crema wave
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "00:00 - 01:00   Click to add task...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D4C41),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Text(
                    text = "01:00 - 02:00   Click to add task...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D4C41),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 80)
@Composable
private fun CoffeeFoamDividerCloseUpPreview() {
    MaterialTheme {
        CoffeeFoamDivider(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            foamColor = Color(0xFFFFFCF7),
            cremaColor = Color(0xFFB8895E),
            coffeeBgColor = Color(0xFFF3EBE1)
        )
    }
}
