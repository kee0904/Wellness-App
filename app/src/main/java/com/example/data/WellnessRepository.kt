package com.example.data

import kotlinx.coroutines.flow.Flow

class WellnessRepository(private val wellnessDao: WellnessDao) {
    val allLogs: Flow<List<WellnessLog>> = wellnessDao.getAllLogs()
    
    val allMetrics: Flow<List<MetricValue>> = wellnessDao.getAllMetrics()

    fun getLogsByCategory(category: String): Flow<List<WellnessLog>> {
        return wellnessDao.getLogsByCategory(category)
    }

    suspend fun insertLog(log: WellnessLog): Long {
        return wellnessDao.insertLog(log)
    }

    suspend fun deleteLog(log: WellnessLog) {
        wellnessDao.deleteLog(log)
    }

    suspend fun insertMetric(metric: MetricValue) {
        wellnessDao.insertMetric(metric)
    }
}
