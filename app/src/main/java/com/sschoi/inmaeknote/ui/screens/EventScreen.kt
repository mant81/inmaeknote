package com.sschoi.inmaeknote.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sschoi.inmaeknote.data.model.EventRecord
import com.sschoi.inmaeknote.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun EventScreen(
    viewModel: MainViewModel,
    onAddEventClick: () -> Unit,
    onEventClick: (Long) -> Unit
) {
    val events by viewModel.allEvents.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (events.isEmpty()) {
            EmptyEventState(onAddEventClick)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(events) { event ->
                    EventItem(event = event, onClick = { onEventClick(event.id) })
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddEventClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("경조사 등록", style = MaterialTheme.typography.titleSmall) }
        )
    }
}

@Composable
fun EventItem(event: EventRecord, onClick: () -> Unit) {
    val dDay = calculateDDay(event.date)
    val dDayText = when {
        dDay == 0L -> "Today"
        dDay > 0 -> "D-$dDay"
        else -> "D+${-dDay}"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Event Type Icon/Emoji Box
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getEventEmoji(event.eventType),
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${event.eventType} · ${event.relation ?: "지인"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(Date(event.date)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            // D-Day Tag
            val tagColor = when {
                dDay == 0L -> MaterialTheme.colorScheme.error
                dDay in 1..7 -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.secondary
            }

            Surface(
                color = tagColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, tagColor.copy(alpha = 0.2f))
            ) {
                Text(
                    text = dDayText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = tagColor
                )
            }
        }
    }
}

@Composable
fun EmptyEventState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.DateRange,
                contentDescription = null,
                modifier = Modifier.size(50.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "등록된 경조사가 없네요",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "중요한 일정을 등록하고\n미리 준비해보세요!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("경조사 등록하기")
        }
    }
}

fun calculateDDay(targetDate: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val today = calendar.timeInMillis

    val targetCalendar = Calendar.getInstance()
    targetCalendar.timeInMillis = targetDate
    targetCalendar.set(Calendar.HOUR_OF_DAY, 0)
    targetCalendar.set(Calendar.MINUTE, 0)
    targetCalendar.set(Calendar.SECOND, 0)
    targetCalendar.set(Calendar.MILLISECOND, 0)
    val target = targetCalendar.timeInMillis

    val diff = target - today
    return TimeUnit.MILLISECONDS.toDays(diff)
}

fun getEventEmoji(eventType: String): String {
    return when (eventType) {
        "결혼" -> "💍"
        "출산" -> "👶"
        "부고" -> "🕊️"
        "생일", "회갑" -> "🎂"
        "승진" -> "🚀"
        "개업" -> "🎊"
        else -> "📅"
    }
}
