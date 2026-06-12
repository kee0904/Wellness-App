package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wellness_logs")
data class WellnessLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Move", "Nourish", "Recharge", "Dream"
    val title: String,
    val description: String,
    val durationOrValue: Double, // e.g. duration in minutes, liters of water, hours of sleep
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "metric_values")
data class MetricValue(
    @PrimaryKey val metricKey: String, // "body_fat", "hypertension_risk", "stress", "recovery"
    val value: Float,                  // Percentage or scale metric
    val lastUpdated: Long = System.currentTimeMillis()
)
