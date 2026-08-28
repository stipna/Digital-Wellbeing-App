package com.stephan.screenlock.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.stephan.screenlock.data.local.entity.BypassEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BypassEventDao {
    @Insert
    suspend fun insert(event: BypassEventEntity)

    @Query("SELECT COUNT(*) FROM bypass_events WHERE timestamp >= :sinceEpochMillis")
    fun countSince(sinceEpochMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM bypass_events WHERE timestamp >= :sinceEpochMillis AND timestamp < :beforeEpochMillis")
    fun countBetween(sinceEpochMillis: Long, beforeEpochMillis: Long): Flow<Int>
}
