package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaderboard_scores")
data class LeaderboardScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val score: Int,
    val gameMode: String, // "Single Player" or "Local Multiplayer"
    val timestamp: Long = System.currentTimeMillis()
)
