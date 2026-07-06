package com.example.data

import kotlinx.coroutines.flow.Flow

class LeaderboardRepository(private val leaderboardDao: LeaderboardDao) {
    fun getTopScores(limit: Int = 15): Flow<List<LeaderboardScore>> = leaderboardDao.getTopScores(limit)

    suspend fun insertScore(score: LeaderboardScore) {
        leaderboardDao.insertScore(score)
    }

    suspend fun clearAllScores() {
        leaderboardDao.clearAllScores()
    }
}
