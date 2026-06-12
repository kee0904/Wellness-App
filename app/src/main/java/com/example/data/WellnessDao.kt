package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessDao {
    @Query("SELECT * FROM wellness_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<WellnessLog>>

    @Query("SELECT * FROM wellness_logs WHERE category = :category ORDER BY timestamp DESC")
    fun getLogsByCategory(category: String): Flow<List<WellnessLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WellnessLog): Long

    @Delete
    suspend fun deleteLog(log: WellnessLog)

    @Query("SELECT * FROM metric_values WHERE metricKey = :metricKey LIMIT 1")
    fun getMetric(metricKey: String): Flow<MetricValue?>

    @Query("SELECT * FROM metric_values")
    fun getAllMetrics(): Flow<List<MetricValue>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: MetricValue)
}
