package com.maksymhorobets.agendanure.ui.savedgroups

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.maksymhorobets.agendanure.domain.model.EntryType
import com.maksymhorobets.agendanure.domain.model.Subject
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSubjectsScreen(
    groupId: Int,
    groupName: String,
    navController: NavController,
    viewModel: GroupSubjectsViewModel = koinViewModel()
) {
    val contentState by viewModel.contentState.collectAsState()

    LaunchedEffect(groupId) {
        viewModel.loadSubjects(groupId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
                is GroupSubjectsState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is GroupSubjectsState.HasSubjects -> {
                    if (state.subjects.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No subjects found", style = MaterialTheme.typography.titleLarge)
                            Text("Check your internet connection or try another group.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(state.subjects) { subject ->
                                SubjectRow(
                                    subject = subject,
                                    entries = state.entries.filter { it.subject.id == subject.id },
                                    onClick = { 
                                        // TODO: navigate to Subject Links screen
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
                is GroupSubjectsState.Error -> {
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
                        Text(text = "Error loading schedule")
                        Text(text = state.error, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadSubjects(groupId) }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectRow(
    subject: Subject,
    entries: List<com.maksymhorobets.agendanure.domain.model.ScheduleEntry>,
    onClick: () -> Unit
) {
    val types = entries.map { it.type }.toSet().sortedBy { it.rawValue }
    var menuExpanded by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text(subject.title, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Column {
                Text(subject.brief)
                Spacer(modifier = Modifier.height(4.dp))
                if (types.isNotEmpty()) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { menuExpanded = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            types.forEach { type ->
                                val color = getTypeColor(type)
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                            }
                        }
                        
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            types.forEach { type ->
                                val color = getTypeColor(type)
                                DropdownMenuItem(
                                    text = { Text(type.name) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                    },
                                    onClick = { menuExpanded = false }
                                )
                            }
                        }
                    }
                }
            }
        },
        modifier = Modifier.clickable { onClick() }
    )
}

fun getTypeColor(type: EntryType): Color {
    return when (type) {
        EntryType.Lecture -> Color(0xFFFFA500)
        EntryType.Practical -> Color(0xFF4CAF50)
        EntryType.Laboratory -> Color(0xFF9C27B0)
        EntryType.Consultation -> Color(0xFF2196F3)
        EntryType.Pass -> Color(0xFF3F51B5)
        EntryType.Exam -> Color(0xFFF44336)
        EntryType.TermPaper -> Color(0xFF795548)
        EntryType.Shared -> Color(0xFFFFA500)
    }
}
