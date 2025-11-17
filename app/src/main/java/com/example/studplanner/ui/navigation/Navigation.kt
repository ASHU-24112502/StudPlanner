package com.example.studplanner

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studplanner.ui.view.AddTaskScreen
import com.example.studplanner.ui.view.HomeScreen
import com.example.studplanner.ui.view.SettingsScreen
import com.example.studplanner.ui.view.TasksScreen

sealed class Screen(val route: String, val label: String) {
    object Home : Screen("home", "Home")
    object Tasks : Screen("tasks", "Tasks")
    object AddTask : Screen("addTask", "Add Task")
    object Settings : Screen("settings", "Settings")
}

@Composable
fun AppNavigation(vm: TaskViewModel) {
    val navController = rememberNavController()
    var currentRoute by remember { mutableStateOf(Screen.Home.route) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(Screen.Home, Screen.Tasks, Screen.AddTask, Screen.Settings)
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            currentRoute = screen.route
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                            }
                        },
                        label = { Text(screen.label) },
                        icon = { /* You can add icons here */ }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(navController, vm)
            }
            composable(Screen.Tasks.route) {
                TasksScreen(navController, vm)
            }
            composable(Screen.AddTask.route) {
                AddTaskScreen(navController, vm)
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
