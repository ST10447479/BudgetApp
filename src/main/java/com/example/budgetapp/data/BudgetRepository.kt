package com.example.budgetapp.data

import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val expenseDao: ExpenseDao,
    private val goalDao: GoalDao,
    private val userStatsDao: UserStatsDao
) {

    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()

    // Ensure user stats always exist
    //code starts here
    val userStats: Flow<UserStats?> = userStatsDao.getUserStats()

    // Avoid nullable total
    val totalExpenses: Flow<Double> = expenseDao.getTotalExpenses()

    suspend fun insertExpense(expense: Expense) {
        expenseDao.insertExpense(expense)

        // Gamification: reward user
        updateXP(10)
    }

    suspend fun insertGoal(goal: Goal) {
        goalDao.insertGoal(goal)

        // Gamification: bigger reward
        updateXP(50)
    }

    // ✅ FULLY IMPLEMENTED XP SYSTEM
    private suspend fun updateXP(amount: Int) {

        // Get current stats
        val currentStats = userStatsDao.getUserStatsOnce()

        if (currentStats == null) {
            // Create new stats if none exist
            val newStats = UserStats(
                id = 1,
                xp = amount,
                level = 1
            )
            userStatsDao.insertUserStats(newStats)
        } else {
            val newXP = currentStats.xp + amount

            // Level system (simple logic)
            val newLevel = (newXP / 100) + 1

            val updatedStats = currentStats.copy(
                xp = newXP,
                level = newLevel
            )

            userStatsDao.updateUserStats(updatedStats)
        }
    }
}