package com.stephan.screenlock.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.stephan.screenlock.data.local.dao.AppLimitDao
import com.stephan.screenlock.data.local.dao.BlockedAppDao
import com.stephan.screenlock.data.local.dao.BypassEventDao
import com.stephan.screenlock.data.local.dao.UsageSessionDao
import com.stephan.screenlock.data.local.entity.AppLimit
import com.stephan.screenlock.data.local.entity.BlockedAppEntity
import com.stephan.screenlock.data.local.entity.BypassEventEntity
import com.stephan.screenlock.data.local.entity.UsageSessionEntity

@Database(
    entities = [BlockedAppEntity::class, AppLimit::class, UsageSessionEntity::class, BypassEventEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun appLimitDao(): AppLimitDao
    abstract fun usageSessionDao(): UsageSessionDao
    abstract fun bypassEventDao(): BypassEventDao

    companion object {
        /** Schemas liegen in app/schemas. Version 1 gab es nur vor dem ersten Commit. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bypass_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`packageName` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bypass_events_timestamp` ON `bypass_events` (`timestamp`)")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "screenlock.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
