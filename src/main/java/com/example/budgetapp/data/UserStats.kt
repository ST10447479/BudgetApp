package com.example.budgetapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Only one user for now
    val xp: Int = 0,
    val level: Int = 1,
    val totalSaved: Double = 0.0,
    val streakDays: Int = 0,
    val lastActiveDate: Long = 0
)
