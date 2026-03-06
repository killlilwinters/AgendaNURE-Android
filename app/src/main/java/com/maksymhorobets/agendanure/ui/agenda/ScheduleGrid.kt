package com.maksymhorobets.agendanure.ui.agenda

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import com.maksymhorobets.agendanure.ui.savedgroups.getTypeColor
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ScheduleGrid(entries: List<ScheduleEntry>, onLessonTap: (ScheduleEntry) -> Unit) {
    if (entries.isEmpty()) return

    val calendar = Calendar.getInstance()

    // Process dates
    val minDate = Date(entries.minOf { it.startedAt } * 1000L).apply {
        calendar.time = this
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
    }.let { calendar.time }

    val maxDate = Date(entries.maxOf { it.startedAt } * 1000L).apply {
        calendar.time = this
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, 5) // +5 days like iOS
    }.let { calendar.time }

    val allDays = mutableListOf<Date>()
    calendar.time = minDate
    while (!calendar.time.after(maxDate)) {
        allDays.add(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }

    // Process pairs
    val allPairNumbers = entries.map { it.numberPair }
    val minPair = allPairNumbers.minOrNull() ?: 1
    val maxPair = allPairNumbers.maxOrNull() ?: 5
    val pairRange = minPair..maxPair

    // Grouping
    val groupedByDay = entries.groupBy { entry ->
        calendar.time = Date(entry.startedAt * 1000L)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.time
    }

    val state = rememberLazyListState()
    val verticalScrollState = androidx.compose.foundation.rememberScrollState()

    // Scroll to today if present
    LaunchedEffect(allDays) {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        val index = allDays.indexOfFirst { it.time == today.time }
        if (index >= 0) {
            state.scrollToItem(index)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            state = state,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allDays, key = { it.time }) { day ->
                val entriesForDay = groupedByDay[day] ?: emptyList()
                Column(
                    modifier = Modifier.width(180.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    DayHeaderView(date = day)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Column Container with borders representing the column bounds
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(4.dp)
                            .verticalScroll(verticalScrollState),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (pairNumber in pairRange) {
                            val lessonsForPair = entriesForDay.filter { it.numberPair == pairNumber }
                            if (lessonsForPair.isEmpty()) {
                                // Dummy box matching the height of a typical LessonCellView to maintain the grid
                                Box(modifier = Modifier.fillMaxWidth().height(100.dp))
                            } else {
                                // Real lessons (if there are multiple overlapping ones, put them in a row inside this cell)
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(100.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    lessonsForPair.forEach { lesson ->
                                        LessonCellView(
                                            lesson = lesson,
                                            onClick = { onLessonTap(lesson) },
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayHeaderView(date: Date) {
    val dateFormat = SimpleDateFormat("dd MMM, EEE", Locale.getDefault())
    val formattedStr = dateFormat.format(date)
    val isToday = DateUtils.isToday(date.time)

    Box(
        modifier = Modifier
            .background(if (isToday) Color.Red.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formattedStr,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun LessonCellView(lesson: ScheduleEntry, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val typeColor = getTypeColor(lesson.type)
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val startTime = timeFormat.format(Date(lesson.startedAt * 1000L))
    val endTime = timeFormat.format(Date(lesson.endedAt * 1000L))

    // Progress implementation (mocked lightly to save logic, normally uses NextEventTracker time limits)
    val now = System.currentTimeMillis() / 1000L
    val progress = when {
        now < lesson.startedAt -> 0f
        now > lesson.endedAt -> 1f
        else -> ((now - lesson.startedAt).toFloat() / (lesson.endedAt - lesson.startedAt).toFloat()).coerceIn(0f, 1f)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(typeColor.copy(alpha = 0.35f))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .background(typeColor)
                .padding(horizontal = 2.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = lesson.subject.brief,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = lesson.auditorium.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${startTime}-${endTime}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (progress > 0f) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = typeColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}
