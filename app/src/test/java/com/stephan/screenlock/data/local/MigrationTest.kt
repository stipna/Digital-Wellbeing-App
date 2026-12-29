package com.stephan.screenlock.data.local

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.stephan.screenlock.data.local.entity.BypassEventEntity
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Baut die alte Datenbank aus dem exportierten Schema. Room prueft beim Oeffnen das Ergebnis. */
@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun `Version 2 nach 3 behaelt Limits und Nutzung`() = runBlocking {
        createDatabase(version = 2) { db ->
            db.execSQL("INSERT INTO app_limits VALUES ('app.a', 45)")
            db.execSQL("INSERT INTO blocked_apps VALUES ('app.b', 1)")
            db.execSQL("INSERT INTO usage_sessions (packageName, startTimestamp, endTimestamp) VALUES ('app.a', 0, 600000)")
        }

        val db = Room.databaseBuilder(app, AppDatabase::class.java, NAME)
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .build()
        assertEquals(45, db.appLimitDao().getByPackage("app.a")?.dailyLimitMinutes)
        assertEquals(listOf("app.b"), db.blockedAppDao().getAllPackageNames().first())
        assertEquals(10f, db.usageSessionDao().getDailyUsage().first().single().minutes, 0f)
        db.bypassEventDao().insert(BypassEventEntity(packageName = "app.b", timestamp = 5))
        assertEquals(1, db.bypassEventDao().countBetween(0, 10).first())
        db.close()
    }

    private fun createDatabase(version: Int, fill: (SQLiteDatabase) -> Unit) {
        val schema = JSONObject(File("schemas/${AppDatabase::class.java.name}/$version.json").readText()).getJSONObject("database")
        val file = app.getDatabasePath(NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace(TABLE, table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace(TABLE, table))
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
            fill(db)
            db.version = version
        }
    }

    private companion object {
        const val NAME = "migration-test.db"
        const val TABLE = "\${TABLE_NAME}"
    }
}
