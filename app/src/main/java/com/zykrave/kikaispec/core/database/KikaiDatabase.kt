package com.zykrave.kikaispec.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "metric_snapshots")
data class MetricSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val cpuUtilizationPercent: Float?,
    val ramUtilizationPercent: Float,
    val ramUsedBytes: Long,
    val batteryPercent: Int,
    val batteryTempCelsius: Float?,
    val downloadBytesPerSec: Long,
    val uploadBytesPerSec: Long,
    val sessionId: Long? = null
)

@Entity(tableName = "monitoring_sessions")
data class MonitoringSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtMs: Long,
    val endedAtMs: Long? = null,
    val intervalMs: Long,
    val sampleCount: Int = 0,
    val sourceMode: String = "Standard"
)

@Entity(tableName = "benchmark_results")
data class BenchmarkResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val kind: String,
    val primaryScore: String,
    val detail: String,
    val durationMs: Long
)

@Dao
interface TelemetryDao {
    @Query("SELECT * FROM metric_snapshots ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecentSnapshots(limit: Int): Flow<List<MetricSnapshotEntity>>

    @Query("SELECT * FROM metric_snapshots ORDER BY timestampMs ASC")
    suspend fun getAllSnapshots(): List<MetricSnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: MetricSnapshotEntity)

    @Query("DELETE FROM metric_snapshots WHERE timestampMs < :olderThanMs")
    suspend fun pruneOlderThan(olderThanMs: Long)

    @Query("DELETE FROM metric_snapshots")
    suspend fun clearAllSnapshots()

    @Query("SELECT COUNT(*) FROM metric_snapshots")
    fun observeSnapshotCount(): Flow<Int>
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM monitoring_sessions ORDER BY startedAtMs DESC LIMIT 50")
    fun observeSessions(): Flow<List<MonitoringSessionEntity>>

    @Insert
    suspend fun insertSession(session: MonitoringSessionEntity): Long

    @Query("UPDATE monitoring_sessions SET endedAtMs = :endedAtMs, sampleCount = :sampleCount WHERE id = :id")
    suspend fun finishSession(id: Long, endedAtMs: Long, sampleCount: Int)

    @Query("DELETE FROM monitoring_sessions")
    suspend fun clearAllSessions()
}

@Dao
interface BenchmarkDao {
    @Query("SELECT * FROM benchmark_results ORDER BY timestampMs DESC LIMIT 50")
    fun observeResults(): Flow<List<BenchmarkResultEntity>>

    @Query("SELECT * FROM benchmark_results ORDER BY timestampMs DESC")
    suspend fun getAllResults(): List<BenchmarkResultEntity>

    @Insert
    suspend fun insertResult(result: BenchmarkResultEntity)

    @Query("DELETE FROM benchmark_results")
    suspend fun clearAllResults()
}

@Database(
    entities = [
        MetricSnapshotEntity::class,
        MonitoringSessionEntity::class,
        BenchmarkResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KikaiDatabase : RoomDatabase() {
    abstract fun telemetryDao(): TelemetryDao
    abstract fun sessionDao(): SessionDao
    abstract fun benchmarkDao(): BenchmarkDao

    companion object {
        @Volatile
        private var INSTANCE: KikaiDatabase? = null

        fun getInstance(context: Context): KikaiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KikaiDatabase::class.java,
                    "kikaispec_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
