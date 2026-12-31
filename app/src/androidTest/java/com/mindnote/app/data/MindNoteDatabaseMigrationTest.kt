package com.mindnote.app.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.ZoneId
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first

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

    @Test
    fun migrationFromThreeToFourConvertsEveryContentLineWithoutLoss() {
        helper.createDatabase(TEST_DB_3_4, 3).apply {
            execSQL(
                """
                INSERT INTO notes (
                    id, title, content, createdAt, updatedAt,
                    isScheduled, scheduledAt, scheduledZoneId,
                    reminderDelivered, isPinned
                ) VALUES (
                    7, 'Lines',
                    'first' || char(10) || char(10) || 'middle' || char(10) || 'last',
                    10, 20,
                    1, 100, 'UTC', 0, 1
                )
                """.trimIndent()
            )
            close()
        }

        val database = helper.runMigrationsAndValidate(
            TEST_DB_3_4,
            4,
            true,
            MindNoteDatabase.MIGRATION_3_4
        )

        database.query(
            "SELECT position, text, createdAt, updatedAt FROM note_lines " +
                "WHERE noteId = 7 ORDER BY position"
        ).use { cursor ->
            assertEquals(4, cursor.count)
            val texts = buildList {
                while (cursor.moveToNext()) {
                    assertEquals(cursor.position, cursor.getInt(0))
                    assertEquals(10, cursor.getLong(2))
                    assertEquals(20, cursor.getLong(3))
                    add(cursor.getString(1))
                }
            }

            assertEquals(listOf("first", "", "middle", "last"), texts)
        }
        database.query("SELECT scheduledZoneId FROM notes WHERE id = 7").use { cursor ->
            cursor.moveToFirst()
            assertEquals(
                ZoneId.systemDefault().id,
                cursor.getString(cursor.getColumnIndexOrThrow("scheduledZoneId"))
            )
        }
    }

    @Test
    fun reorderLinesKeepsAContiguousUniqueSequence() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            MindNoteDatabase::class.java
        ).build()
        val now = System.currentTimeMillis()
        val dao = database.noteDao()
        val noteId = dao.insert(
            Note(title = "Order", createdAt = now, updatedAt = now)
        )
        val first = dao.insertLine(
            NoteLine(noteId = noteId, position = 0, text = "A", createdAt = now, updatedAt = now)
        )
        val second = dao.insertLine(
            NoteLine(noteId = noteId, position = 1, text = "B", createdAt = now, updatedAt = now)
        )
        val third = dao.insertLine(
            NoteLine(noteId = noteId, position = 2, text = "C", createdAt = now, updatedAt = now)
        )

        dao.reorderLines(noteId, listOf(third, first, second))

        val lines = dao.linesFor(noteId)
        assertEquals(listOf("C", "A", "B"), lines.map(NoteLine::text))
        assertEquals(listOf(0, 1, 2), lines.map(NoteLine::position))
        database.close()
    }

    @Test
    fun migrationFourToFiveAddsFoldersRepeatAndLockWithoutLosingNotes() {
        helper.createDatabase("migration-4-5.db", 4).apply {
            execSQL(
                "INSERT INTO notes (id,title,createdAt,updatedAt,isScheduled,reminderDelivered,isPinned,scheduledZoneId) " +
                    "VALUES (11,'Preserve',10,20,0,0,0,'UTC')"
            )
            close()
        }
        val database = helper.runMigrationsAndValidate(
            "migration-4-5.db",
            5,
            true,
            MindNoteDatabase.MIGRATION_4_5
        )
        database.query("SELECT title,repeatRule,folderId,isLocked FROM notes WHERE id=11").use {
            it.moveToFirst()
            assertEquals("Preserve", it.getString(0))
            assertTrue(it.isNull(1))
            assertTrue(it.isNull(2))
            assertEquals(0, it.getInt(3))
        }
    }

    @Test
    fun lockedLinesAreExcludedFromSearch() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            MindNoteDatabase::class.java
        ).build()
        val now = System.currentTimeMillis()
        val dao = database.noteDao()
        val openId = dao.insert(Note(title = "Open", createdAt = now, updatedAt = now))
        val lockedId = dao.insert(
            Note(title = "Locked", createdAt = now, updatedAt = now, isLocked = true)
        )
        dao.insertLine(
            NoteLine(noteId = openId, position = 0, text = "secret token", createdAt = now, updatedAt = now)
        )
        dao.insertLine(
            NoteLine(noteId = lockedId, position = 0, text = "secret token", createdAt = now, updatedAt = now)
        )
        val results = dao.searchLines("%secret token%").first()
        assertEquals(1, results.size)
        assertEquals(openId, results.single().line.noteId)
        database.close()
    }

    companion object {
        private const val TEST_DB = "migration-test.db"
        private const val TEST_DB_3_4 = "migration-3-4-test.db"
    }
}
