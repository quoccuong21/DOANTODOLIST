package com.example.todolist.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.data.AuthManager
import com.example.todolist.ui.screens.EditTaskScreen
import com.example.todolist.ui.screens.ProfileScreen
import com.example.todolist.ui.screens.Screen
import com.example.todolist.ui.screens.StatsScreen
import com.example.todolist.ui.screens.TasksScreen
import com.example.todolist.ui.theme.ToDoListTheme
import com.example.todolist.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    private val taskViewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthManager.init(this)

        if (AuthManager.currentUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        NotificationUtils.createNotificationChannel(this)

        enableEdgeToEdge()
        setContent {
            ToDoListTheme {
                MainApp(taskViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(taskViewModel: TaskViewModel) {
    val navController = rememberNavController()
    val tasks by taskViewModel.allTasks.observeAsState(initial = emptyList())

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Tasks.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Tasks.route) {
                TasksScreen(taskViewModel = taskViewModel, onTaskClick = {
                    navController.navigate(Screen.EditTask.createRoute(it.id))
                })
            }
            composable(Screen.Stats.route) {
                StatsScreen(taskViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(taskViewModel)
            }
            composable(
                Screen.EditTask.route,
                arguments = listOf(navArgument("taskId") { type = NavType.IntType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId")
                val task = tasks.find { task -> task.id == taskId }
                if (task != null) {
                    EditTaskScreen(task = task, taskViewModel = taskViewModel, onDismiss = { navController.popBackStack() })
                }
            }
        }
    }
}