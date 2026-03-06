package com.maksymhorobets.agendanure.ui.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(viewModel: AgendaViewModel = koinViewModel()) {
    val contentState by viewModel.contentState.collectAsState()
    val selectedGroup by viewModel.selectedGroup.collectAsState()
    val savedGroups by viewModel.savedGroups.collectAsState()
    val nextEvent by viewModel.nextEvent.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    var selectedLesson by remember { mutableStateOf<com.maksymhorobets.agendanure.domain.model.ScheduleEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        TextButton(onClick = { expanded = true }) {
                            Text(
                                text = selectedGroup?.name ?: "Select group",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select Group",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            savedGroups.forEach { group ->
                                DropdownMenuItem(
                                    text = { Text(group.name) },
                                    onClick = {
                                        viewModel.selectGroup(group)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = contentState) {
                is AgendaContentState.NoGroupSelected -> {
                    EmptyState(
                        title = "Please select a group.",
                        message = "Choose a group from the list to see its schedule."
                    )
                }
                is AgendaContentState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is AgendaContentState.EmptySchedule -> {
                    EmptyState(
                        title = "No schedule",
                        message = "Looks like this group does not have a schedule"
                    )
                }
                is AgendaContentState.HasEntries -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        nextEvent?.let { event ->
                            val nextDate = when (event) {
                                is com.maksymhorobets.agendanure.domain.repository.NextEvent.InProgress -> event.nextDate
                                is com.maksymhorobets.agendanure.domain.repository.NextEvent.Waiting -> event.nextDate
                            }
                            val timeRemaining by produceState(initialValue = (nextDate - System.currentTimeMillis()) / 1000L, key1 = event) {
                                while (true) {
                                    value = (nextDate - System.currentTimeMillis()) / 1000L
                                    kotlinx.coroutines.delay(1000L)
                                }
                            }
                            
                            val timeStr = if (timeRemaining > 0) {
                                String.format("%02d:%02d:%02d", timeRemaining / 3600, (timeRemaining % 3600) / 60, timeRemaining % 60)
                            } else "00:00:00"

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when (event) {
                                    is com.maksymhorobets.agendanure.domain.repository.NextEvent.InProgress -> {
                                        Text(text = "Currently in: ${event.entry.subject.brief}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = "Ends in: $timeStr", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    is com.maksymhorobets.agendanure.domain.repository.NextEvent.Waiting -> {
                                        Text(text = "Next entry: ${event.nextEntry.subject.brief}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = "Starts in: $timeStr", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                        
                        Box(modifier = Modifier.weight(1f)) {
                            com.maksymhorobets.agendanure.ui.agenda.ScheduleGrid(entries = state.entries, onLessonTap = { selectedLesson = it })
                        }
                    }
                }
                is AgendaContentState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Failed to load schedule", style = MaterialTheme.typography.titleMedium)
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }

    if (selectedLesson != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedLesson = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ) {
            LessonDetailContent(
                lesson = selectedLesson!!,
                onClose = { selectedLesson = null }
            )
        }
    }
}

@Composable
fun LessonCard(entry: com.maksymhorobets.agendanure.domain.model.ScheduleEntry) {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val startTime = sdf.format(Date(entry.startedAt * 1000L))
    val endTime = sdf.format(Date(entry.endedAt * 1000L))
    
    // Convert entry type color mimicking SwiftUI logic
    val typeColor = when (entry.type) {
        com.maksymhorobets.agendanure.domain.model.EntryType.Lecture -> Color(0xFFFFA500) // Orange
        com.maksymhorobets.agendanure.domain.model.EntryType.Practical -> Color(0xFF4CAF50) // Green
        com.maksymhorobets.agendanure.domain.model.EntryType.Laboratory -> Color(0xFF9C27B0) // Purple
        com.maksymhorobets.agendanure.domain.model.EntryType.Consultation -> Color(0xFF2196F3) // Blue
        com.maksymhorobets.agendanure.domain.model.EntryType.Pass -> Color(0xFF3F51B5) // Indigo
        com.maksymhorobets.agendanure.domain.model.EntryType.Exam -> Color(0xFFF44336) // Red
        com.maksymhorobets.agendanure.domain.model.EntryType.TermPaper -> Color(0xFF795548) // Brown
        com.maksymhorobets.agendanure.domain.model.EntryType.Shared -> Color(0xFFFFA500) // Orange
    }

    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = typeColor.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(typeColor)
            )
            
            Column(
                modifier = Modifier.padding(16.dp).weight(1f)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = entry.subject.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${entry.type.rawValue} • ${entry.auditorium.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                // Teachers
                if (entry.teachers.isNotEmpty()) {
                    Text(
                        text = entry.teachers.joinToString { it.shortName },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Column(
                modifier = Modifier.padding(end = 16.dp, top = 16.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = startTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = endTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyState(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium)
    }
}
