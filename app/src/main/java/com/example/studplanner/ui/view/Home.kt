package com.example.studplanner.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.studplanner.TaskViewModel

@Composable
fun HomeScreen(navController: NavController, vm: TaskViewModel) {
    val tasks = vm.tasks.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Home Screen", modifier = Modifier.padding(bottom = 16.dp))

        Button(onClick = { navController.navigate("tasks") }) {
            Text("Go to Tasks")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks) { task ->
                Text("${task.title} - Completed: ${task.completed}")
            }
        }
    }
}
