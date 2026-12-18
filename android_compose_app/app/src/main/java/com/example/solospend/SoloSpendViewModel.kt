package com.example.solospend

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.solospend.data.AppDatabase
import com.example.solospend.data.ExpenseEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SoloSpendViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.expenseDao()
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val allExpenses: StateFlow<List<ExpenseEntity>> = dao.getAllExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSpent: StateFlow<Double> = dao.getTotalSpent()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _monthlyBudget = MutableStateFlow(
        Double.fromBits(prefs.getLong(KEY_MONTHLY_BUDGET, DEFAULT_MONTHLY_BUDGET.toBits()))
    )
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()

    /** Updates and persists the user's monthly budget when [amount] is positive. */
    fun setMonthlyBudget(amount: Double) {
        if (amount <= 0.0) return
        prefs.edit().putLong(KEY_MONTHLY_BUDGET, amount.toBits()).apply()
        _monthlyBudget.value = amount
    }

    fun addExpense(amount: Double, category: String, note: String = "") {
        viewModelScope.launch {
            val date = java.time.LocalDateTime.now().toString()
            dao.insertExpense(ExpenseEntity(amount = amount, date = date, category = category, note = note))
        }
    }

    private companion object {
        const val PREFS_NAME = "solo_spend_prefs"
        const val KEY_MONTHLY_BUDGET = "monthly_budget"
        const val DEFAULT_MONTHLY_BUDGET = 10000.0
    }
}
