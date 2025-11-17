package com.example.studplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.studplanner.ui.theme.StudPlannerTheme

class MainActivity : ComponentActivity() {

    private val taskViewModel = TaskViewModel() // Make sure TaskViewModel exists

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudPlannerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(vm = taskViewModel) // Use AppNavigation here h
                }
            }
        }
    }
}
