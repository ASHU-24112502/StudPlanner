package com.example.studplanner.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.studplanner.Task
import com.example.studplanner.TaskViewModel
import java.time.LocalDate

@Composable
fun AddTaskScreen(navController: NavController, vm: TaskViewModel) {
    var title by remember { mutableStateOf("") }
    var deadlineText by remember { mutableStateOf("") } // format: yyyy-MM-dd
    var completed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Add Task")

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = deadlineText,
            onValueChange = { deadlineText = it },
            label = { Text("Deadline (yyyy-MM-dd)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            val deadline = try {
                LocalDate.parse(deadlineText)
            } catch (e: Exception) {
                LocalDate.now()
            }

            val newTask = Task(
                id = (vm.tasks.value.maxOfOrNull { it.id } ?: 0) + 1,
                title = title,
                deadline = deadline,
                completed = completed
            )

            vm.addTask(newTask)
            navController.popBackStack() // go back after adding
        }) {
            Text("Add Task")
        }
    }
}
