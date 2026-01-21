package com.example.todolist.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.data.*
import com.example.todolist.ui.components.FilterBottomSheet
import com.example.todolist.ui.components.SortBottomSheet
import com.example.todolist.ui.viewmodel.TaskViewModel
import com.example.todolist.utils.DateUtils.toLocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class
)
@Composable
fun TasksScreen(
    taskViewModel: TaskViewModel,
    onTaskClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val tasks by taskViewModel.allTasks.observeAsState(initial = emptyList())
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    var showAddTaskSheet by rememberSaveable { mutableStateOf(false) }
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var showSortSheet by rememberSaveable { mutableStateOf(false) }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var selectedCategory by rememberSaveable { mutableStateOf<Category?>(null) }
    var selectedPriority by rememberSaveable { mutableStateOf<Priority?>(null) }
    var showCompleted by rememberSaveable { mutableStateOf(true) }
    var selectedDateFilter by rememberSaveable { mutableStateOf<DateFilter>(DateFilter.ALL) }

    var currentSortOption by rememberSaveable { mutableStateOf(SortOption.DATE_CREATED_DESC) }

    val searchFocusRequester = remember { FocusRequester() }

    val filteredTasks by remember(
        tasks,
        searchQuery,
        selectedCategory,
        selectedPriority,
        showCompleted,
        selectedDateFilter,
        currentSortOption
    ) {
        derivedStateOf {
            tasks.filter { task ->
                val matchesSearch = searchQuery.isEmpty() ||
                        task.title.contains(searchQuery, ignoreCase = true) ||
                        task.description.contains(searchQuery, ignoreCase = true)
                val matchesCategory = selectedCategory?.let { task.category == it } ?: true
                val matchesPriority = selectedPriority?.let { task.priority == it } ?: true
                val matchesCompletion = showCompleted || !task.completed
                val matchesDate = when (selectedDateFilter) {
                    DateFilter.TODAY -> com.example.todolist.utils.DateUtils.isToday(task.dueDate ?: task.createdDate)
                    DateFilter.TOMORROW -> com.example.todolist.utils.DateUtils.isTomorrow(task.dueDate ?: task.createdDate)
                    DateFilter.THIS_WEEK -> com.example.todolist.utils.DateUtils.isThisWeek(task.dueDate ?: task.createdDate)
                    DateFilter.OVERDUE -> com.example.todolist.utils.DateUtils.isOverdue(task.dueDate)
                    DateFilter.ALL -> true
                }
                matchesSearch && matchesCategory && matchesPriority && matchesCompletion && matchesDate
            }.sortedWith(
                when (currentSortOption) {
                    SortOption.PRIORITY_ASC -> compareBy<Task> { it.priority.ordinal }
                    SortOption.PRIORITY_DESC -> compareByDescending<Task> { it.priority.ordinal }
                    SortOption.DATE_CREATED_ASC -> compareBy<Task> { it.createdDate }
                    SortOption.DATE_CREATED_DESC -> compareByDescending<Task> { it.createdDate }
                    SortOption.DUE_DATE_ASC -> compareBy<Task> { it.dueDate ?: Long.MAX_VALUE }
                    SortOption.DUE_DATE_DESC -> compareByDescending<Task> { it.dueDate ?: Long.MIN_VALUE }
                    SortOption.TITLE_ASC -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                    SortOption.TITLE_DESC -> compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title }
                }
            )
        }
    }

    val stats by remember(filteredTasks) {
        derivedStateOf {
            val total = filteredTasks.size
            val completedCount = filteredTasks.count { it.completed }
            val pending = total - completedCount
            val highPriority = filteredTasks.count { it.priority == Priority.HIGH }
            Triple(completedCount, pending, highPriority)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (!isSearchActive) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Công việc của tôi",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            if (filteredTasks.isNotEmpty()) {
                                Text(
                                    text = "${stats.second} cần làm • ${stats.third} ưu tiên cao",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true; scope.launch { delay(100); searchFocusRequester.requestFocus() } }) {
                            Icon(Icons.Default.Search, contentDescription = "Tìm kiếm")
                        }
                        IconButton(onClick = { showSortSheet = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sắp xếp")
                        }
                    }
                )
            } else {
                SearchTopBar(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onClose = {
                        isSearchActive = false
                        searchQuery = ""
                        keyboardController?.hide()
                    },
                    focusRequester = searchFocusRequester
                )
            }
        },
        floatingActionButton = {
            if (!isSearchActive) {
                FloatingActionButton(
                    onClick = { showAddTaskSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm công việc")
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (filteredTasks.isEmpty()) {
                EmptyState(
                    showSearchResults = searchQuery.isNotEmpty(),
                    hasFilters = selectedCategory != null || selectedPriority != null || selectedDateFilter != DateFilter.ALL,
                    onClearFilters = {
                        selectedCategory = null
                        selectedPriority = null
                        selectedDateFilter = DateFilter.ALL
                        searchQuery = ""
                    },
                    modifier = Modifier.fillMaxSize().padding(32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
                ) {
                    val groupedTasks = filteredTasks.groupBy { task ->
                        if (currentSortOption in listOf(SortOption.DUE_DATE_ASC, SortOption.DUE_DATE_DESC)) {
                            task.dueDate?.toLocalDate()?.format(DateTimeFormatter.ofPattern("dd MMMM, yyyy")) ?: "Không có ngày hết hạn"
                        } else {
                            task.createdDate.toLocalDate().format(DateTimeFormatter.ofPattern("dd MMMM, yyyy"))
                        }
                    }

                    groupedTasks.forEach { (header, tasksInGroup) ->
                        item(key = header) {
                            Text(
                                text = header,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(tasksInGroup, key = { it.id }) { task ->
                            TaskItemModern(
                                task = task,
                                onTaskClick = onTaskClick,
                                onTaskCompletedChange = { updatedTask -> taskViewModel.update(updatedTask) },
                                onDeleteTask = { taskToDelete -> taskViewModel.delete(taskToDelete) }
                            )
                        }
                    }
                }
            }
        }

        if (showSortSheet) {
            SortBottomSheet(
                onDismiss = { showSortSheet = false },
                currentSortOption = currentSortOption,
                onSortOptionSelected = { currentSortOption = it }
            )
        }

        if (showAddTaskSheet) {
            AddTaskBottomSheet(
                taskViewModel = taskViewModel,
                onDismiss = { showAddTaskSheet = false }
            )
        }

        if (showFilterSheet) {
            FilterBottomSheet(
                onDismiss = { showFilterSheet = false },
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
                selectedPriority = selectedPriority,
                onPrioritySelected = { selectedPriority = it },
                selectedDateFilter = selectedDateFilter,
                onDateFilterSelected = { selectedDateFilter = it },
                showCompleted = showCompleted,
                onShowCompletedChange = { showCompleted = it }
            )
        }
    }
}

@Composable
private fun EmptyState(
    showSearchResults: Boolean,
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Outlined.Inbox, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when {
                    showSearchResults -> "Không tìm thấy kết quả"
                    hasFilters -> "Không có công việc nào khớp"
                    else -> "Chưa có công việc nào"
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            if (hasFilters) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onClearFilters) {
                    Text("Xóa bộ lọc")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester
) {
    TopAppBar(
        title = {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                placeholder = { Text("Tìm kiếm...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        },
        navigationIcon = { IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close Search") } },
        actions = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) { Icon(Icons.Default.Close, "Clear Search") }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItemModern(
    task: Task,
    onTaskClick: (Task) -> Unit,
    onTaskCompletedChange: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            when (it) {
                SwipeToDismissBoxValue.EndToStart -> {
                    onDeleteTask(task)
                    true
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = when (dismissState.targetValue) {
                SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = 0.8f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier.fillMaxSize().background(color, RoundedCornerShape(12.dp)).padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
            }
        }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onTaskClick(task) },
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = { onTaskCompletedChange(task.copy(completed = it)) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        textDecoration = if (task.completed) TextDecoration.LineThrough else null
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Icon(task.priority.icon, contentDescription = task.priority.displayName, tint = task.priority.color)
            }
        }
    }
}
