package com.example.studplanner.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.studplanner.TaskViewModel


@Composable
fun TaskDetailScreen(taskId: String, navController: NavController, vm: TaskViewModel) {
    // content
}

@Composable
fun TaskDetailScreen(
    taskId: String,
    navController: NavController
) {
    Column(modifier = Modifier.padding(16.dp)) {

        Text("Task Details", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Task ID: $taskId")

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
