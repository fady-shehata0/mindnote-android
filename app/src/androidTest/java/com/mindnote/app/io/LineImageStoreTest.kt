package com.mindnote.app.io

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LineImageStoreTest {
    @Test
    fun cleanupOrphansKeepsReferencedFilesAndDeletesTheRest() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = LineImageStore.directory(context).apply { mkdirs() }
        val keep = File(directory, "keep-test.jpg").apply { writeText("keep") }
        val orphan = File(directory, "orphan-test.jpg").apply { writeText("orphan") }

        LineImageStore.cleanupOrphans(context, setOf(keep.name))

        assertTrue(keep.exists())
        assertFalse(orphan.exists())
        keep.delete()
    }
}
