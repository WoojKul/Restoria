package com.example.restoria.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.restoria.ui.components.RestoriaBottomBar
import com.example.restoria.ui.components.Tab
import com.example.restoria.ui.components.authBackground
import com.example.restoria.ui.theme.BackgroundBottom
import com.example.restoria.ui.theme.Cream
import com.example.restoria.ui.theme.OutlineColor
import com.example.restoria.ui.theme.PrimaryButtonBrush
import com.example.restoria.ui.theme.RestoriaTheme
import com.example.restoria.ui.theme.Success
import com.example.restoria.ui.theme.SurfaceVariantColor
import com.example.restoria.ui.theme.TextMuted
import com.example.restoria.ui.theme.TextPrimary
import com.example.restoria.ui.theme.Turquoise

enum class HistoryStatus(val label: String) {
    DONE("Gotowe"),
    IN_PROGRESS("W toku"),
    DRAFT("Robocze")
}

data class HistoryItem(
    val id: Int,
    val title: String,
    val type: String,
    val time: String,
    val day: String,
    val status: HistoryStatus
)

private val SampleHistory = listOf(
    HistoryItem(1, "Tytuł 1", "Renowacja", "14:20", "Dzisiaj", HistoryStatus.DONE),
    HistoryItem(2, "Tytuł 2", "Renowacja", "14:05", "Dzisiaj", HistoryStatus.DONE),
    HistoryItem(3, "Tytuł 3", "Usuń szum", "19:42", "Wczoraj", HistoryStatus.DONE),
    HistoryItem(4, "Tytuł 4", "Renowacja", "18:10", "Wczoraj", HistoryStatus.DONE)
)

private val HistoryFilters = listOf("Wszystkie", "Gotowe", "W toku", "Robocze")

@Composable
fun HistoryScreen(
    items: List<HistoryItem> = SampleHistory,
    onTabClick: (Tab) -> Unit = {},
    onCameraClick: () -> Unit = {},
    onItemClick: (HistoryItem) -> Unit = {}
) {
    var activeFilter by remember { mutableStateOf(0) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        query = ""
    }

    val q = query.trim().lowercase()
    val visible = items.filter { item ->
        val statusOk = when (activeFilter) {
            1 -> item.status == HistoryStatus.DONE
            2 -> item.status == HistoryStatus.IN_PROGRESS
            3 -> item.status == HistoryStatus.DRAFT
            else -> true
        }
        val queryOk = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.type.lowercase().contains(q)
        statusOk && queryOk
    }
    val groups = visible.groupBy { it.day }

    Box(
        Modifier
            .fillMaxSize()
            .authBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Spacer(Modifier.height(24.dp))

            if (searchOpen) {
                HistorySearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    onClose = {
                        searchOpen = false
                        query = ""
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historia",
                        color = Cream,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f)
                    )
                    RoundButton(onClick = { searchOpen = true }) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = "Szukaj",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilters.forEachIndexed { index, label ->
                    FilterChip(
                        label = label,
                        active = index == activeFilter,
                        onClick = { activeFilter = index }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (visible.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (q.isNotEmpty()) "Nic nie znaleziono" else "Brak elementów",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 130.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    groups.forEach { (day, dayItems) ->
                        Text(
                            text = day,
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                        dayItems.forEach { item ->
                            HistoryCard(item = item, onClick = { onItemClick(item) })
                        }
                    }
                }
            }
        }

        RestoriaBottomBar(
            selected = Tab.HISTORY,
            onTabClick = onTabClick,
            onCameraClick = onCameraClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun HistoryCard(item: HistoryItem, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceVariantColor.copy(alpha = 0.55f))
            .border(1.dp, OutlineColor.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BeforeAfterThumb(number = item.id)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${item.type} · ${item.time}",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(6.dp))
            StatusBadge(item.status)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun BeforeAfterThumb(number: Int) {
    Box(Modifier.size(width = 84.dp, height = 68.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(width = 56.dp, height = 62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.2f))
                .drawBehind {
                    drawRoundRect(
                        color = TextMuted.copy(alpha = 0.7f),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                "$number",
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(width = 56.dp, height = 68.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2E7F87), Color(0xFF16505A))))
                .border(BorderStroke(1.5.dp, Color(0xFF0B2A33)), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("$number", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun StatusBadge(status: HistoryStatus) {
    val color = when (status) {
        HistoryStatus.DONE -> Success
        HistoryStatus.IN_PROGRESS -> Turquoise
        HistoryStatus.DRAFT -> TextMuted
    }
    Box(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 3.dp)
    ) {
        Text(status.label, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun RoundButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(SurfaceVariantColor.copy(alpha = 0.6f))
            .border(1.dp, OutlineColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun FilterChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (active) Modifier.background(PrimaryButtonBrush)
                else Modifier
                    .background(SurfaceVariantColor.copy(alpha = 0.6f))
                    .border(1.dp, OutlineColor, CircleShape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (active) BackgroundBottom else TextPrimary,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun HistorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(CircleShape)
                .background(SurfaceVariantColor.copy(alpha = 0.6f))
                .border(1.dp, Turquoise, CircleShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Search,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        "Szukaj w historii",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    cursorBrush = SolidColor(Turquoise),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        RoundButton(onClick = onClose) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Zamknij wyszukiwanie",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HistoryScreenPreview() {
    RestoriaTheme { HistoryScreen() }
}