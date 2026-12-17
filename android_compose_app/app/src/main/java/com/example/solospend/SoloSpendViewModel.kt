package com.example.solospend

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.solospend.data.AppDatabase
import com.example.solospend.data.ExpenseEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SoloSpendViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.expenseDao()

    val allExpenses: StateFlow<List<ExpenseEntity>> = dao.getAllExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSpent: StateFlow<Double> = dao.getTotalSpent()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Using a hardcoded budget for now, similar to how the Flutter app might be initialized
    // In a real app, this would be in DataStore or another Room table
    val monthlyBudget: Double = 10000.0

    fun addExpense(amount: Double, category: String, note: String = "") {
        viewModelScope.launch {
            val date = java.time.LocalDateTime.now().toString()
            dao.insertExpense(ExpenseEntity(amount = amount, date = date, category = category, note = note))
        }
    }
}
