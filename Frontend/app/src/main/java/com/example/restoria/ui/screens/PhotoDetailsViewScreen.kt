package com.example.restoria.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.restoria.ui.components.PhotoInfo
import com.example.restoria.ui.components.authBackground
import com.example.restoria.ui.theme.BackgroundBottom
import com.example.restoria.ui.theme.Cream
import com.example.restoria.ui.theme.OutlineColor
import com.example.restoria.ui.theme.PrimaryButtonBrush
import com.example.restoria.ui.theme.RestoriaTheme
import com.example.restoria.ui.theme.SurfaceColor
import com.example.restoria.ui.theme.SurfaceVariantColor
import com.example.restoria.ui.theme.TextMuted
import com.example.restoria.ui.theme.TextPrimary
import com.example.restoria.ui.theme.Turquoise

@Composable
fun PhotoDetailsViewScreen(
    photoUri: Uri? = null,
    info: PhotoInfo = PhotoInfo(
        name = "Zdjęcie przykładowe",
        year = "1952",
        place = "Gliwice",
        people = listOf("Jan Kowalski"),
        description = "Chłopiec z telefonem",
        captionOn = true,
        caption = "Jan Kowalski, Gliwice 1952",
        restoredDate = "30.10.2026"
    ),
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onBeforeAfterClick: () -> Unit = {}
) {
    val caption = if (info.captionOn && info.caption.isNotBlank()) info.caption else info.name
    val description = info.description
    val year = info.year.ifBlank { "-" }
    val place = info.place.ifBlank { "-" }
    val people = if (info.people.isEmpty()) "-" else info.people.joinToString(", ")
    val restoredDate = info.restoredDate.ifBlank { "-" }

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
                .verticalScroll(rememberScrollState())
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
                    text = "Szczegóły",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoundTopButton(Icons.Outlined.Edit, "Edytuj", onEditClick)
                    RoundTopButton(Icons.Outlined.Share, "Udostępnij", onShareClick)
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Cream)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val photoShape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(photoShape)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF2E7F87), Color(0xFF16505A)))
                        )
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)), photoShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                "Zdjęcie 1",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "po renowacji",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = caption,
                    color = BackgroundBottom,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                if (description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = description,
                        color = BackgroundBottom.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceVariantColor.copy(alpha = 0.55f))
                    .border(1.dp, OutlineColor.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp)
            ) {
                InfoRow(Icons.Outlined.CalendarToday, "Rok", year)
                HorizontalDivider(color = OutlineColor.copy(alpha = 0.5f))
                InfoRow(Icons.Outlined.LocationOn, "Miejsce", place)
                HorizontalDivider(color = OutlineColor.copy(alpha = 0.5f))
                InfoRow(Icons.Outlined.Group, "Osoby", people)
                HorizontalDivider(color = OutlineColor.copy(alpha = 0.5f))
                InfoRow(Icons.Outlined.AccessTime, "Odnowiono", restoredDate)
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SurfaceColor.copy(alpha = 0.8f))
                        .border(1.dp, OutlineColor, RoundedCornerShape(26.dp))
                        .clickable(onClick = onBeforeAfterClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.Compare,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "  Przed i po",
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PrimaryButtonBrush)
                        .clickable(onClick = onShareClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = null,
                        tint = BackgroundBottom,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "  Udostępnij",
                        color = BackgroundBottom,
                        style = MaterialTheme.typography.labelLarge
                    )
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
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Turquoise, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PhotoDetailsViewScreenPreview() {
    RestoriaTheme { PhotoDetailsViewScreen() }
}