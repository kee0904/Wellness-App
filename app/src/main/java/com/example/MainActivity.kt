package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.WellnessDatabase
import com.example.data.WellnessRepository
import com.example.ui.WellnessDashboard
import com.example.ui.WellnessViewModel
import com.example.ui.WellnessViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local SQLite storage
        val database = WellnessDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = WellnessRepository(database.wellnessDao())
        val viewModelFactory = WellnessViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[WellnessViewModel::class.java]

        setContent {
            MyApplicationTheme {
                WellnessDashboard(viewModel = viewModel)
            }
        }
    }
}
