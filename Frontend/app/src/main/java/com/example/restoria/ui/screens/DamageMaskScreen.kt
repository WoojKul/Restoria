package com.example.restoria.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.restoria.ui.components.MaskStroke
import com.example.restoria.ui.components.SettingSlider
import com.example.restoria.ui.components.authBackground
import com.example.restoria.ui.theme.BackgroundBottom
import com.example.restoria.ui.theme.Orange
import com.example.restoria.ui.theme.OutlineColor
import com.example.restoria.ui.theme.PrimaryButtonBrush
import com.example.restoria.ui.theme.RestoriaTheme
import com.example.restoria.ui.theme.SurfaceColor
import com.example.restoria.ui.theme.SurfaceVariantColor
import com.example.restoria.ui.theme.TextMuted
import com.example.restoria.ui.theme.TextPrimary
import com.example.restoria.ui.theme.Turquoise

@Composable
fun DamageMaskScreen(
    photoUri: Uri? = null,
    onBackClick: () -> Unit = {},
    onSkipClick: () -> Unit = {},
    onNextClick: (List<MaskStroke>) -> Unit = {}
) {
    val strokes = remember { mutableStateListOf<MaskStroke>() }
    var eraser by remember { mutableStateOf(false) }
    var brushValue by remember { mutableFloatStateOf(40f) }
    var imageRatio by remember { mutableFloatStateOf(0.75f) }

    val brushSize = 0.02f + (brushValue / 100f) * 0.08f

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
                RoundTopButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    description = "Wstecz",
                    onClick = onBackClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Text(
                    text = "Zaznacz uszkodzenia",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
                RoundTopButton(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    description = "Cofnij",
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Zamaluj rysy, plamy i pęknięcia, na których algorytm ma się skupić.",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val boxRatio = maxWidth / maxHeight
                val photoWidth = if (boxRatio > imageRatio) maxHeight * imageRatio else maxWidth
                val photoHeight = if (boxRatio > imageRatio) maxHeight else maxWidth / imageRatio

                Box(
                    Modifier
                        .size(photoWidth, photoHeight)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF3B4C57), Color(0xFF1F2E38)))
                        )
                        .border(1.dp, OutlineColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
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
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .pointerInput(eraser, brushSize) {
                                detectTapGestures { offset ->
                                    val p = Offset(
                                        (offset.x / size.width).coerceIn(0f, 1f),
                                        (offset.y / size.height).coerceIn(0f, 1f)
                                    )
                                    strokes.add(MaskStroke(listOf(p), brushSize, eraser))
                                }
                            }
                            .pointerInput(eraser, brushSize) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val p = Offset(
                                            (offset.x / size.width).coerceIn(0f, 1f),
                                            (offset.y / size.height).coerceIn(0f, 1f)
                                        )
                                        strokes.add(MaskStroke(listOf(p), brushSize, eraser))
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val p = Offset(
                                            (change.position.x / size.width).coerceIn(0f, 1f),
                                            (change.position.y / size.height).coerceIn(0f, 1f)
                                        )
                                        val last = strokes.lastOrNull()
                                        if (last != null) {
                                            strokes[strokes.lastIndex] =
                                                last.copy(points = last.points + p)
                                        }
                                    }
                                )
                            }
                    ) {
                        strokes.forEach { stroke ->
                            val width = stroke.size * size.width
                            val color = if (stroke.erase) Color.Black else Orange.copy(alpha = 0.55f)
                            val mode = if (stroke.erase) BlendMode.Clear else BlendMode.SrcOver
                            val pts = stroke.points
                            if (pts.size == 1) {
                                drawCircle(
                                    color = color,
                                    radius = width / 2f,
                                    center = Offset(pts[0].x * size.width, pts[0].y * size.height),
                                    blendMode = mode
                                )
                            } else {
                                val path = Path()
                                path.moveTo(pts[0].x * size.width, pts[0].y * size.height)
                                for (i in 1 until pts.size) {
                                    path.lineTo(pts[i].x * size.width, pts[i].y * size.height)
                                }
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(
                                        width = width,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    ),
                                    blendMode = mode
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceVariantColor.copy(alpha = 0.55f))
                    .border(1.dp, OutlineColor.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolChip(Icons.Outlined.Brush, "Pędzel", !eraser) { eraser = false }
                    ToolChip(Icons.Outlined.CleaningServices, "Gumka", eraser) { eraser = true }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Wyczyść",
                        color = Turquoise,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { strokes.clear() }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Rozmiar",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.width(12.dp))
                    SettingSlider(
                        value = brushValue,
                        onValueChange = { brushValue = it },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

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
                        .clickable(onClick = onSkipClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Pomiń", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PrimaryButtonBrush)
                        .clickable { onNextClick(strokes.toList()) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Dalej", color = BackgroundBottom, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RoundTopButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SurfaceColor.copy(alpha = 0.8f))
            .border(1.dp, OutlineColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = TextPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ToolChip(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (active) Modifier.background(PrimaryButtonBrush)
                else Modifier
                    .background(SurfaceColor.copy(alpha = 0.8f))
                    .border(1.dp, OutlineColor, CircleShape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (active) BackgroundBottom else TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "  $label",
            color = if (active) BackgroundBottom else TextPrimary,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun DamageMaskScreenPreview() {
    RestoriaTheme { DamageMaskScreen() }
}