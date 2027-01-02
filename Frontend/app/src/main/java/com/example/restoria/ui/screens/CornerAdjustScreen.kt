package com.example.restoria.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.restoria.ui.components.authBackground
import com.example.restoria.ui.theme.BackgroundBottom
import com.example.restoria.ui.theme.ErrorColor
import com.example.restoria.ui.theme.OutlineColor
import com.example.restoria.ui.theme.PrimaryButtonBrush
import com.example.restoria.ui.theme.RestoriaTheme
import com.example.restoria.ui.theme.SurfaceColor
import com.example.restoria.ui.theme.TextMuted
import com.example.restoria.ui.theme.TextPrimary
import com.example.restoria.ui.theme.Turquoise

private fun defaultCorners() = listOf(
    Offset(0.1f, 0.1f),
    Offset(0.9f, 0.1f),
    Offset(0.9f, 0.9f),
    Offset(0.1f, 0.9f)
)

private fun isValidQuad(p: List<Offset>): Boolean {
    if (p.size != 4) return false
    var positive = 0
    var negative = 0
    for (i in 0 until 4) {
        val a = p[i]
        val b = p[(i + 1) % 4]
        val c = p[(i + 2) % 4]
        val cross = (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x)
        if (cross > 0.0005f) positive++ else if (cross < -0.0005f) negative++ else return false
    }
    return positive == 4 || negative == 4
}

@Composable
fun CornerAdjustScreen(
    photoUri: Uri? = null,
    onBackClick: () -> Unit = {},
    onConfirm: (List<Offset>) -> Unit = {}
) {
    val corners = remember { mutableStateListOf<Offset>().apply { addAll(defaultCorners()) } }
    var imageRatio by remember { mutableFloatStateOf(0.75f) }
    val valid = isValidQuad(corners.toList())

    Box(
        Modifier
            .fillMaxSize()
            .authBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterStart)
                        .clip(CircleShape)
                        .background(SurfaceColor.copy(alpha = 0.8f))
                        .border(1.dp, OutlineColor, CircleShape)
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Wstecz",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Ustaw rogi zdjęcia",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (valid) "Przeciągnij kropki na cztery rogi zdjęcia."
                else "Rogi nie tworzą poprawnego czworokąta. Popraw ich ułożenie.",
                color = if (valid) TextMuted else ErrorColor,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            val pad = 20.dp

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val availW = maxWidth - pad * 2
                val availH = maxHeight - pad * 2
                val boxRatio = availW / availH
                val photoW = if (boxRatio > imageRatio) availH * imageRatio else availW
                val photoH = if (boxRatio > imageRatio) availH else availW / imageRatio

                Box(
                    modifier = Modifier.size(photoW + pad * 2, photoH + pad * 2)
                ) {
                    Box(
                        Modifier
                            .padding(pad)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF3B4C57), Color(0xFF1F2E38))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                onSuccess = { state ->
                                    val s = state.painter.intrinsicSize
                                    if (s.width > 0f && s.height > 0f) imageRatio = s.width / s.height
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                "Zdjęcie 1",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                var active = -1
                                val padPx = pad.toPx()
                                val threshold = 56.dp.toPx()
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val w = size.width - padPx * 2
                                        val h = size.height - padPx * 2
                                        var best = -1
                                        var bestDist = Float.MAX_VALUE
                                        corners.forEachIndexed { i, c ->
                                            val point = Offset(padPx + c.x * w, padPx + c.y * h)
                                            val d = (point - start).getDistance()
                                            if (d < bestDist) {
                                                bestDist = d
                                                best = i
                                            }
                                        }
                                        active = if (bestDist <= threshold) best else -1
                                    },
                                    onDragEnd = { active = -1 },
                                    onDragCancel = { active = -1 },
                                    onDrag = { change, drag ->
                                        if (active >= 0) {
                                            change.consume()
                                            val w = size.width - padPx * 2
                                            val h = size.height - padPx * 2
                                            val c = corners[active]
                                            corners[active] = Offset(
                                                (c.x + drag.x / w).coerceIn(0f, 1f),
                                                (c.y + drag.y / h).coerceIn(0f, 1f)
                                            )
                                        }
                                    }
                                )
                            }
                    ) {
                        val padPx = pad.toPx()
                        val w = size.width - padPx * 2
                        val h = size.height - padPx * 2
                        val pts = corners.map { Offset(padPx + it.x * w, padPx + it.y * h) }
                        val lineColor = if (valid) Turquoise else ErrorColor

                        val path = Path().apply {
                            moveTo(pts[0].x, pts[0].y)
                            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                            close()
                        }
                        drawPath(path, lineColor.copy(alpha = 0.14f))
                        drawPath(
                            path,
                            lineColor,
                            style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round)
                        )
                        pts.forEach { p ->
                            drawCircle(lineColor.copy(alpha = 0.3f), 20.dp.toPx(), p)
                            drawCircle(Color.White, 12.dp.toPx(), p)
                            drawCircle(lineColor, 5.dp.toPx(), p)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SurfaceColor.copy(alpha = 0.8f))
                        .border(1.dp, OutlineColor, RoundedCornerShape(26.dp))
                        .clickable {
                            corners.clear()
                            corners.addAll(defaultCorners())
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Resetuj", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PrimaryButtonBrush)
                        .clickable(enabled = valid) { onConfirm(corners.toList()) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Dalej",
                        color = BackgroundBottom.copy(alpha = if (valid) 1f else 0.4f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun CornerAdjustScreenPreview() {
    RestoriaTheme { CornerAdjustScreen() }
}