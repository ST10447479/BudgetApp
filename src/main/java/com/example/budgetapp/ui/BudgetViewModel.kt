package com.example.budgetapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.budgetapp.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BudgetRepository
    val allExpenses: Flow<List<Expense>>
    val allGoals: Flow<List<Goal>>
    val userStats: Flow<UserStats?>
    val totalExpenses: Flow<Double?>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = BudgetRepository(db.expenseDao(), db.goalDao(), db.userStatsDao())
        allExpenses = repository.allExpenses
        allGoals = repository.allGoals
        userStats = repository.userStats
        totalExpenses = repository.totalExpenses
    }

    fun addExpense(title: String, amount: Double, category: String) {
        viewModelScope.launch {
            val expense = Expense(title = title, amount = amount, category = category, date = System.currentTimeMillis())
            repository.insertExpense(expense)
            updateXP(10)
        }
    }

    fun addGoal(title: String, targetAmount: Double) {
        viewModelScope.launch {
            val goal = Goal(title = title, targetAmount = targetAmount)
            repository.insertGoal(goal)
            updateXP(50)
        }
    }

    private suspend fun updateXP(amount: Int) {
        val db = AppDatabase.getDatabase(getApplication())
        val dao = db.userStatsDao()
        val currentStats = dao.getUserStatsOnce() ?: UserStats()
        val newXP = currentStats.xp + amount
        val newLevel = (newXP / 100) + 1
        dao.insertOrUpdateStats(currentStats.copy(xp = newXP, level = newLevel))
    }
}
