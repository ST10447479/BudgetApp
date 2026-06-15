package com.example.budgetapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatsDao {

    @Query("SELECT * FROM user_stats LIMIT 1")
    fun getUserStats(): Flow<UserStats?>   // ✅ FIXED

    @Query("SELECT * FROM user_stats LIMIT 1")
    suspend fun getUserStatsOnce(): UserStats?  // already correct

    @Insert
    suspend fun insertUserStats(userStats: UserStats)

    @Update
    suspend fun updateUserStats(userStats: UserStats)

    @Upsert
    suspend fun insertOrUpdateStats(userStats: UserStats)
}
