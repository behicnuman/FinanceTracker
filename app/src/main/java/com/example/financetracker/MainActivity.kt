package com.example.financetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.financetracker.data.local.AppDatabase
import com.example.financetracker.presentation.FinanceViewModel
import com.example.financetracker.presentation.FinanceViewModelFactory
import com.example.financetracker.ui.FinanceScreen
import com.example.financetracker.ui.theme.FinanceTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val viewModelFactory = FinanceViewModelFactory(database.expenseDao())

        setContent {
            FinanceTrackerTheme {
                val financeViewModel: FinanceViewModel = viewModel(factory = viewModelFactory)
                FinanceScreen(viewModel = financeViewModel)
            }
        }
    }
}
