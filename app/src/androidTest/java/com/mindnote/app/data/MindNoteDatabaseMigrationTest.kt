package com.mindnote.app.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MindNoteDatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        MindNoteDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrationFromOneToThreePreservesNoteAndAddsDefaults() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO notes (
                    id, title, content, createdAt, updatedAt,
                    isScheduled, scheduledAt, reminderDelivered
                ) VALUES (1, 'Migration', 'Preserve me', 10, 20, 1, 100, 0)
                """.trimIndent()
            )
            close()
        }

        val database = helper.runMigrationsAndValidate(
            TEST_DB,
            3,
            true,
            MindNoteDatabase.MIGRATION_1_2,
            MindNoteDatabase.MIGRATION_2_3
        )

        database.query("SELECT * FROM notes WHERE id = 1").use { cursor ->
            cursor.moveToFirst()
            assertEquals("Migration", cursor.getString(cursor.getColumnIndexOrThrow("title")))
            assertEquals("UTC", cursor.getString(cursor.getColumnIndexOrThrow("scheduledZoneId")))
            assertEquals(0, cursor.getInt(cursor.getColumnIndexOrThrow("isPinned")))
        }
    }

    companion object {
        private const val TEST_DB = "migration-test.db"
    }
}
