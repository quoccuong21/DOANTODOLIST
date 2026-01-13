package com.example.todolist.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todolist.data.Category
import com.example.todolist.data.DateFilter
import com.example.todolist.data.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    onDismiss: () -> Unit,
    selectedCategory: Category?,
    onCategorySelected: (Category?) -> Unit,
    selectedPriority: Priority?,
    onPrioritySelected: (Priority?) -> Unit,
    selectedDateFilter: DateFilter,
    onDateFilterSelected: (DateFilter) -> Unit,
    showCompleted: Boolean,
    onShowCompletedChange: (Boolean) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Lọc công việc", style = MaterialTheme.typography.titleLarge)

            // Filter by Category
            Text("Danh mục", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Category.values().forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelected(if (selectedCategory == category) null else category) },
                        label = { Text(category.displayName) }
                    )
                }
            }

            // Filter by Priority
            Text("Ưu tiên", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.values().forEach { priority ->
                    FilterChip(
                        selected = selectedPriority == priority,
                        onClick = { onPrioritySelected(if (selectedPriority == priority) null else priority) },
                        label = { Text(priority.displayName) }
                    )
                }
            }

            // Filter by Date
            Text("Ngày", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateFilter.values().forEach { dateFilter ->
                    FilterChip(
                        selected = selectedDateFilter == dateFilter,
                        onClick = { onDateFilterSelected(dateFilter) },
                        label = { Text(dateFilter.displayName) }
                    )
                }
            }

            // Show/Hide Completed
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hiển thị công việc đã hoàn thành", modifier = Modifier.weight(1f))
                Switch(checked = showCompleted, onCheckedChange = onShowCompletedChange)
            }
        }
    }
}