package com.maksymhorobets.agendanure.ui.agenda

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maksymhorobets.agendanure.domain.model.LessonLink
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import com.maksymhorobets.agendanure.domain.repository.LessonLinkRepository
import com.maksymhorobets.agendanure.ui.savedgroups.getTypeColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LessonDetailContent(
    lesson: ScheduleEntry,
    onClose: () -> Unit,
    repository: LessonLinkRepository = koinInject()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var sharedLinks by remember { mutableStateOf<List<LessonLink>>(emptyList()) }
    var specificLinks by remember { mutableStateOf<List<LessonLink>>(emptyList()) }

    LaunchedEffect(lesson) {
        coroutineScope.launch {
            sharedLinks = repository.linksForSubject(lesson.subject.id, com.maksymhorobets.agendanure.domain.model.EntryType.Shared)
                .filter { it.type == com.maksymhorobets.agendanure.domain.model.EntryType.Shared }
            specificLinks = repository.linksForSubject(lesson.subject.id, lesson.type)
                .filter { it.type == lesson.type }
        }
    }

    val typeColor = getTypeColor(lesson.type)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(typeColor.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.List, // A fallback icon for type
                contentDescription = null,
                tint = typeColor
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = lesson.subject.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lesson.subject.brief,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = typeColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .background(typeColor.copy(alpha = 0.12f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Info Cards
        InfoRow(icon = Icons.Default.Star, label = "Type", value = lesson.type.name, color = typeColor)
        Spacer(modifier = Modifier.height(12.dp))
        InfoRow(icon = Icons.Default.Place, label = "Auditorium", value = lesson.auditorium.name, color = Color(0xFF42A5F5))
        Spacer(modifier = Modifier.height(12.dp))
        TeachersSection(teachers = lesson.teachers.map { it.fullName })
        Spacer(modifier = Modifier.height(12.dp))
        GroupsSection(groupNames = lesson.groups.map { it.name })
        Spacer(modifier = Modifier.height(12.dp))
        DateTimeSection(startedAt = lesson.startedAt, endedAt = lesson.endedAt)
        Spacer(modifier = Modifier.height(12.dp))
        
        // Links section
        if (com.maksymhorobets.agendanure.config.FeatureFlags.LINKS_ENABLED) {
            LinksSection(
                sharedLinks = sharedLinks,
                specificLinks = specificLinks,
                onOpenLink = { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun TeachersSection(teachers: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        val color = Color(0xFF3F51B5) // Indigo
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = "Teachers", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            teachers.forEach {
                Text(text = it, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupsSection(groupNames: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val color = Color(0xFF009688) // Teal
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Groups", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${groupNames.size}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier
                    .background(color.copy(alpha = 0.1f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            groupNames.forEach { groupName ->
                Text(
                    text = groupName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF42A5F5),
                    modifier = Modifier
                        .background(Color(0xFF42A5F5).copy(alpha = 0.1f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun DateTimeSection(startedAt: Long, endedAt: Long) {
    val startDate = Date(startedAt * 1000L)
    val endDate = Date(endedAt * 1000L)
    
    val dateSdf = SimpleDateFormat("EEEE, d MMM", Locale.getDefault())
    val timeSdf = SimpleDateFormat("HH:mm", Locale.getDefault())

    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date Block
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val color = Color(0xFFFFA500) // Orange
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Date", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = dateSdf.format(startDate), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        
        // Time Block
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val color = Color(0xFF4CAF50) // Mint/Green
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Time", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = timeSdf.format(startDate), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(text = timeSdf.format(endDate), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LinksSection(sharedLinks: List<LessonLink>, specificLinks: List<LessonLink>, onOpenLink: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val color = Color(0xFF42A5F5)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("L", color = color, fontWeight = FontWeight.Bold) // Substitute for Link icon
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Links", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        if (sharedLinks.isEmpty() && specificLinks.isEmpty()) {
            Text(
                "No links attached yet. Add links like Google Meet or Zoom to open them quickly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sharedLinks.forEach { link ->
                    LinkRowItem(link = link, isShared = true, onClick = { onOpenLink(link.url) })
                }
                specificLinks.forEach { link ->
                    LinkRowItem(link = link, isShared = false, onClick = { onOpenLink(link.url) })
                }
            }
        }
    }
}

@Composable
fun LinkRowItem(link: LessonLink, isShared: Boolean, onClick: () -> Unit) {
    val tintColor = if (isShared) Color(0xFFFFA500) else Color(0xFF42A5F5)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(tintColor.copy(alpha = 0.05f))
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = tintColor)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = link.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                if (isShared) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Shared",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFA500),
                        modifier = Modifier
                            .background(Color(0xFFFFA500).copy(alpha = 0.2f), CircleShape)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Text(text = link.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
