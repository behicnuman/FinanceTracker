package com.example.financetracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financetracker.data.local.Expense
import com.example.financetracker.data.local.ExpenseDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    val categoryFilters = listOf("Tümü", "Gıda", "Fatura", "Ulaşım")

    private val _selectedCategory = MutableStateFlow(categoryFilters.first())
    val selectedCategory: StateFlow<String> = _selectedCategory

    val expenses: StateFlow<List<Expense>> = expenseDao.getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val filteredExpenses: StateFlow<List<Expense>> = combine(
        expenses,
        selectedCategory
    ) { expenseList, category ->
        if (category == categoryFilters.first()) {
            expenseList
        } else {
            expenseList.filter { expense ->
                expense.category.equals(category, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val totalExpense: StateFlow<Double> = expenses
        .map { expenseList -> expenseList.sumOf { it.amount } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0.0
        )

    fun addExpense(title: String, amountText: String, category: String) {
        val cleanTitle = title.trim()
        val cleanCategory = category.trim()
        val amount = amountText.toDoubleOrNull()

        if (cleanTitle.isBlank() || cleanCategory.isBlank() || amount == null || amount <= 0.0) {
            return
        }

        viewModelScope.launch {
            expenseDao.insertExpense(
                Expense(
                    title = cleanTitle,
                    amount = amount,
                    category = cleanCategory
                )
            )
        }
    }

    fun selectCategory(category: String) {
        if (category in categoryFilters) {
            _selectedCategory.value = category
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseDao.deleteExpense(expense)
        }
    }
}

class FinanceViewModelFactory(
    private val expenseDao: ExpenseDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            return FinanceViewModel(expenseDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
