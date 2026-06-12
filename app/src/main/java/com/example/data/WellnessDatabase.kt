package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WellnessLog::class, MetricValue::class], version = 1, exportSchema = false)
abstract class WellnessDatabase : RoomDatabase() {
    abstract fun wellnessDao(): WellnessDao

    companion object {
        @Volatile
        private var INSTANCE: WellnessDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): WellnessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WellnessDatabase::class.java,
                    "wellness_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            scope.launch(Dispatchers.IO) {
                                seedDatabase(database.wellnessDao())
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDatabase(dao: WellnessDao) {
            // Seed beautiful baseline logs
            dao.insertLog(WellnessLog(
                category = "Move",
                title = "Yoga & Morning Stretch",
                description = "20 mins focusing on hamstring flexibility and core work",
                durationOrValue = 20.0,
                timestamp = System.currentTimeMillis() - 4 * 3600 * 1000
            ))
            dao.insertLog(WellnessLog(
                category = "Nourish",
                title = "Hydration Goal Achieved",
                description = "Consumed 2.5 Liters of structured mineral water",
                durationOrValue = 2.5,
                timestamp = System.currentTimeMillis() - 6 * 3600 * 1000
            ))
            dao.insertLog(WellnessLog(
                category = "Recharge",
                title = "Focused Box Breathing",
                description = "10 minutes of box breathing (4s inhale / 4s hold / 4s exhale / 4s hold)",
                durationOrValue = 10.0,
                timestamp = System.currentTimeMillis() - 2 * 3600 * 1000
            ))
            dao.insertLog(WellnessLog(
                category = "Dream",
                title = "Deep Restful Dream Loop",
                description = "Slept 7.5 hours. High deep sleep cycle ratio, woke up with high heart HRV",
                durationOrValue = 7.5,
                timestamp = System.currentTimeMillis() - 12 * 3600 * 1000
            ))

            // Seed index biomechanical values
            dao.insertMetric(MetricValue("body_fat", 14.5f)) // 14.5% or typical ideal
            dao.insertMetric(MetricValue("hypertension_risk", 12.0f)) // low/normal risk percentage
            dao.insertMetric(MetricValue("stress", 28.0f)) // Stress level on 100 scale
            dao.insertMetric(MetricValue("recovery", 88.0f)) // Recovery percentage
        }
    }
}
