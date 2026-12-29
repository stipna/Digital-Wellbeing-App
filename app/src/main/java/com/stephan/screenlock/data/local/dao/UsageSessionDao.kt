package com.stephan.screenlock.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.stephan.screenlock.data.local.entity.UsageSessionEntity
import kotlinx.coroutines.flow.Flow

data class DailyUsageRow(
    val packageName: String,
    val day: String, // yyyy-MM-dd
    val minutes: Float
)

@Dao
interface UsageSessionDao {
    @Insert
    suspend fun insertAll(sessions: List<UsageSessionEntity>)

    // Tagessummen pro App in lokaler Zeit. Sitzungen liegen bereits an Mitternacht geteilt vor.
    @Query(
        """
        SELECT packageName,
               strftime('%Y-%m-%d', startTimestamp / 1000, 'unixepoch', 'localtime') AS day,
               SUM(endTimestamp - startTimestamp) / 60000.0 AS minutes
        FROM usage_sessions
        GROUP BY packageName, day
        """
    )
    fun getDailyUsage(): Flow<List<DailyUsageRow>>
}
