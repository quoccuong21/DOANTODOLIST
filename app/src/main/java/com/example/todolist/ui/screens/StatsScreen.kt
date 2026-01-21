package com.example.todolist.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.max
import com.example.todolist.data.Priority
import com.example.todolist.data.Task
import com.example.todolist.ui.viewmodel.TaskViewModel
import com.example.todolist.utils.DateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

enum class TimeFrame { ALL, WEEKLY, MONTHLY }
enum class StatFilter { OVERVIEW, PRODUCTIVITY, TRENDS }

@Composable
fun StatsScreen(taskViewModel: TaskViewModel) {
    val tasks by taskViewModel.allTasks.observeAsState(initial = emptyList())
    val completedTasks = remember { derivedStateOf { tasks.filter { it.completed } } }

    var selectedTimeFrame by remember { mutableStateOf(TimeFrame.ALL) }
    var selectedFilter by remember { mutableStateOf(StatFilter.OVERVIEW) }

    val filteredTasks = remember(tasks, selectedTimeFrame) {
        when (selectedTimeFrame) {
            TimeFrame.WEEKLY -> tasks.filter { DateUtils.isWithinLast7Days(it.createdDate) }
            TimeFrame.MONTHLY -> tasks.filter { DateUtils.isWithinLast30Days(it.createdDate) }
            else -> tasks
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Thống Kê Công Việc",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        TimeFrameSelector(
            selectedTimeFrame = selectedTimeFrame,
            onTimeFrameSelected = { selectedTimeFrame = it },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        StatFilterChips(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when (selectedFilter) {
            StatFilter.OVERVIEW -> {
                TaskStatsModern(filteredTasks = filteredTasks)
                PriorityDistributionCard(tasks = filteredTasks)
            }
            StatFilter.PRODUCTIVITY -> {
                ProductiveHoursCard(tasks = completedTasks.value)
            }
            StatFilter.TRENDS -> {
                CompletionTrendCard(tasks = completedTasks.value)
            }
        }

        if (completedTasks.value.isNotEmpty()) {
            RecentCompletedTasks(
                tasks = completedTasks.value.sortedByDescending { it.completedDate }.take(5),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun TaskStatsModern(filteredTasks: List<Task>) {
    val completedCount = filteredTasks.count { it.completed }
    val total = filteredTasks.size
    val progress = if (total > 0) completedCount.toFloat() / total else 0f
    val avgCompletionTime = calculateAverageCompletionTime(filteredTasks)

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "progressAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(100.dp),
                        strokeWidth = 8.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Hoàn thành",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatItemWithIcon(
                        icon = Icons.Default.CheckCircle,
                        count = completedCount,
                        label = "Đã xong",
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatItemWithIcon(
                        icon = Icons.Default.Pending,
                        count = filteredTasks.count { !it.completed },
                        label = "Cần làm",
                        color = MaterialTheme.colorScheme.secondary
                    )
                    StatItemWithIcon(
                        icon = Icons.Default.Timelapse,
                        value = "${avgCompletionTime} ngày",
                        label = "Thời gian TB",
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            PriorityProgressBars(tasks = filteredTasks)
        }
    }
}

@Composable
fun StatItemWithIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int? = null,
    value: String? = null,
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                count?.toString() ?: value ?: "",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PriorityProgressBars(tasks: List<Task>) {
    val total = tasks.size
    if (total == 0) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Priority.entries.forEach { priority ->
            val count = tasks.count { it.priority == priority }
            val percentage = if (total > 0) count.toFloat() / total else 0f

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(12.dp).background(priority.color, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    priority.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.width(80.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = { percentage },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = priority.color,
                    trackColor = priority.color.copy(alpha = 0.1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "$count (${(percentage * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductiveHoursCard(tasks: List<Task>) {
    val hourDistribution = remember(tasks) {
        tasks.filter { it.completedDate != null }.groupBy {
            Instant.ofEpochMilli(it.completedDate!!).atZone(ZoneId.systemDefault()).toLocalDateTime().hour
        }.mapValues { it.value.size }
    }
    val maxTasks = hourDistribution.values.maxOrNull() ?: 1

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Giờ làm việc hiệu quả", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (hour in 0..23) {
                    val count = hourDistribution[hour] ?: 0
                    val height = if (maxTasks > 0) (count.toFloat() / maxTasks * 60).dp else 0.dp
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(max(height, 4.dp))
                                .background(
                                    Brush.verticalGradient(colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
                                    RoundedCornerShape(4.dp)
                                )
                        )
                        if (hour % 3 == 0) {
                            Text("$hour", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriorityDistributionCard(tasks: List<Task>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.PriorityHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Phân bố độ ưu tiên", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                Priority.entries.forEach { priority ->
                    val count = tasks.count { it.priority == priority }
                    val percentage = if (tasks.isNotEmpty()) count.toFloat() / tasks.size else 0f
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(60.dp).clip(CircleShape).background(priority.color.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$count", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = priority.color)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(priority.displayName, style = MaterialTheme.typography.bodyMedium)
                        Text("${(percentage * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun CompletionTrendCard(tasks: List<Task>) {
    val trendData = remember(tasks) {
        tasks.filter { DateUtils.isWithinLast7Days(it.completedDate) }.groupBy {
            Instant.ofEpochMilli(it.completedDate!!).atZone(ZoneId.systemDefault()).toLocalDate()
        }.mapValues { it.value.size }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Xu hướng hoàn thành (7 ngày qua)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            if (trendData.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    trendData.entries.forEach { (date, count) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(count.toString(), style = MaterialTheme.typography.titleMedium)
                            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                Text("No data for the last 7 days", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun RecentCompletedTasks(tasks: List<Task>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text("Hoàn thành gần đây", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
            items(tasks) { task ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(task.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            task.completedDate?.let {
                                val date = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                                Text(date.toString(), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun calculateAverageCompletionTime(tasks: List<Task>): Long {
    val completedTasks = tasks.filter { it.completed && it.completedDate != null }
    if (completedTasks.isEmpty()) return 0
    val totalCompletionTime = completedTasks.sumOf { it.completedDate!! - it.createdDate }
    return TimeUnit.MILLISECONDS.toDays(totalCompletionTime / completedTasks.size)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeFrameSelector(selectedTimeFrame: TimeFrame, onTimeFrameSelected: (TimeFrame) -> Unit, modifier: Modifier) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        TimeFrame.entries.forEachIndexed { index, timeFrame ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(index = index, count = TimeFrame.entries.size),
                onClick = { onTimeFrameSelected(timeFrame) },
                selected = selectedTimeFrame == timeFrame
            ) {
                Text(timeFrame.name)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StatFilterChips(selectedFilter: StatFilter, onFilterSelected: (StatFilter) -> Unit, modifier: Modifier) {
    FlowRow(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatFilter.entries.forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = { Text(filter.name) },
                leadingIcon = {
                    when (filter) {
                        StatFilter.OVERVIEW -> Icon(Icons.Default.Dashboard, null)
                        StatFilter.PRODUCTIVITY -> Icon(Icons.AutoMirrored.Filled.TrendingUp, null)
                        StatFilter.TRENDS -> Icon(Icons.Default.Timeline, null)
                    }
                }
            )
        }
    }
}
