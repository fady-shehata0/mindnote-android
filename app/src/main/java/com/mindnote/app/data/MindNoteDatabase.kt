package com.mindnote.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.ZoneId

@Database(entities = [Note::class, NoteLine::class, Folder::class], version = 5, exportSchema = true)
abstract class MindNoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var instance: MindNoteDatabase? = null

        fun get(context: Context): MindNoteDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MindNoteDatabase::class.java,
                "mindnote.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
                .also { instance = it }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE notes ADD COLUMN scheduledZoneId TEXT NOT NULL DEFAULT 'UTC'"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS folders (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "name TEXT NOT NULL, position INTEGER NOT NULL, createdAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    """
                    CREATE TABLE notes_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        isScheduled INTEGER NOT NULL,
                        scheduledAt INTEGER,
                        scheduledZoneId TEXT NOT NULL DEFAULT 'UTC',
                        reminderDelivered INTEGER NOT NULL,
                        isPinned INTEGER NOT NULL DEFAULT 0,
                        repeatRule TEXT,
                        repeatUntil INTEGER,
                        folderId INTEGER,
                        isLocked INTEGER NOT NULL DEFAULT 0,
                        FOREIGN KEY(folderId) REFERENCES folders(id) ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO notes_new (
                        id,title,createdAt,updatedAt,isScheduled,scheduledAt,
                        scheduledZoneId,reminderDelivered,isPinned,
                        repeatRule,repeatUntil,folderId,isLocked
                    )
                    SELECT id,title,createdAt,updatedAt,isScheduled,scheduledAt,
                           scheduledZoneId,reminderDelivered,isPinned,
                           NULL,NULL,NULL,0
                    FROM notes
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_isScheduled_scheduledAt " +
                        "ON notes(isScheduled,scheduledAt)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_updatedAt ON notes(updatedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_folderId ON notes(folderId)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE notes ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val zoneId = ZoneId.systemDefault().id.replace("'", "''")
                val migratedLines = mutableListOf<MigratedLine>()
                db.query("SELECT id, content, createdAt, updatedAt FROM notes ORDER BY id").use { cursor ->
                    while (cursor.moveToNext()) {
                        val noteId = cursor.getLong(0)
                        val content = if (cursor.isNull(1)) "" else cursor.getString(1)
                        val createdAt = cursor.getLong(2)
                        val updatedAt = cursor.getLong(3)
                        LegacyNoteText.toLines(content).forEachIndexed { position, text ->
                            migratedLines += MigratedLine(
                                noteId,
                                position,
                                text,
                                createdAt,
                                updatedAt
                            )
                        }
                    }

                }

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notes_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        isScheduled INTEGER NOT NULL,
                        scheduledAt INTEGER,
                        scheduledZoneId TEXT NOT NULL DEFAULT 'UTC',
                        reminderDelivered INTEGER NOT NULL,
                        isPinned INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO notes_new (
                        id, title, createdAt, updatedAt, isScheduled, scheduledAt,
                        scheduledZoneId, reminderDelivered, isPinned
                    )
                    SELECT
                        id, title, createdAt, updatedAt, isScheduled, scheduledAt,
                        CASE
                            WHEN isScheduled = 1 AND scheduledZoneId = 'UTC'
                            THEN '$zoneId'
                            ELSE scheduledZoneId
                        END,
                        reminderDelivered, isPinned
                    FROM notes
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_isScheduled_scheduledAt " +
                        "ON notes(isScheduled, scheduledAt)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_updatedAt ON notes(updatedAt)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS note_lines (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        noteId INTEGER NOT NULL,
                        position INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        imageFile TEXT,
                        imageDescription TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(noteId) REFERENCES notes(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_note_lines_noteId_position " +
                        "ON note_lines(noteId, position)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_note_lines_noteId ON note_lines(noteId)"
                )
                migratedLines.forEach { line ->
                    val statement = db.compileStatement(
                        """
                        INSERT INTO note_lines (
                            noteId, position, text, imageFile, imageDescription,
                            createdAt, updatedAt
                        ) VALUES (?, ?, ?, NULL, NULL, ?, ?)
                        """.trimIndent()
                    )
                    statement.bindLong(1, line.noteId)
                    statement.bindLong(2, line.position.toLong())
                    statement.bindString(3, line.text)
                    statement.bindLong(4, line.createdAt)
                    statement.bindLong(5, line.updatedAt)
                    statement.executeInsert()
                    statement.close()
                }
            }
        }
    }
}

private data class MigratedLine(
    val noteId: Long,
    val position: Int,
    val text: String,
    val createdAt: Long,
    val updatedAt: Long
)
