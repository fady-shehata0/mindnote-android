package com.mindnote.app.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindnote.app.MindNoteApplication
import com.mindnote.app.data.LanguageMode
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteImport
import com.mindnote.app.data.NoteLine
import com.mindnote.app.data.LineSearchResult
import com.mindnote.app.data.Folder
import com.mindnote.app.data.LegacyNoteText
import com.mindnote.app.data.NoteRepository
import com.mindnote.app.data.ThemeMode
import com.mindnote.app.io.NoteJson
import com.mindnote.app.io.ShareUtils
import com.mindnote.app.io.LineImageStore
import com.mindnote.app.io.NotePackage
import com.mindnote.app.io.PackageImport
import com.mindnote.app.io.TextImport
import com.mindnote.app.io.TextNoteParser
import com.mindnote.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class MindNoteViewModel(
    private val app: MindNoteApplication,
    private val repository: NoteRepository = app.repository
) : ViewModel() {
    val notes: StateFlow<List<Note>> = repository.notes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )
    val folders = repository.folders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList<Folder>()
    )
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val searchResults: StateFlow<List<Note>> = searchQuery
        .flatMapLatest(repository::search)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )
    val lineSearchResults: StateFlow<List<LineSearchResult>> = searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) emptyFlow() else repository.searchLines(query)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    private val _themeMode = MutableStateFlow(app.preferences.themeMode)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _languageMode = MutableStateFlow(app.preferences.languageMode)
    val languageMode: StateFlow<LanguageMode> = _languageMode.asStateFlow()
    private val _showLineNumbers = MutableStateFlow(app.preferences.showLineNumbers)
    val showLineNumbers = _showLineNumbers.asStateFlow()
    private val _shareImagesWithLines =
        MutableStateFlow(app.preferences.shareImagesWithLines)
    val shareImagesWithLines = _shareImagesWithLines.asStateFlow()
    private val _includeLockedExport = MutableStateFlow(false)
    val includeLockedExport = _includeLockedExport.asStateFlow()

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()
    private val _preparedImport = MutableStateFlow<PackageImport?>(null)
    val preparedImport = _preparedImport.asStateFlow()
    private val _preparedTextImport = MutableStateFlow<TextImport?>(null)
    val preparedTextImport = _preparedTextImport.asStateFlow()
    private val _activeNoteId = MutableStateFlow<Long?>(null)
    val activeLines: StateFlow<List<NoteLine>> = _activeNoteId
        .flatMapLatest { noteId ->
            noteId?.let(repository::observeLines) ?: emptyFlow()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    fun save(note: Note, content: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val validScheduledAt = note.scheduledAt?.takeIf { note.isScheduled && it > now }
            val saved = note.copy(
                createdAt = note.createdAt.takeIf { it > 0 } ?: now,
                updatedAt = now,
                isScheduled = validScheduledAt != null,
                scheduledAt = validScheduledAt,
                scheduledZoneId = if (validScheduledAt == null) "UTC" else note.scheduledZoneId
                    .takeIf(ZoneId.getAvailableZoneIds()::contains)
                    ?: ZoneId.systemDefault().id,
                reminderDelivered = false
            )
            val id = repository.save(
                saved,
                LegacyNoteText.toLines(content),
                now
            )
            val stored = saved.copy(id = id)
            ReminderScheduler.cancel(app, id)
            ReminderScheduler.schedule(app, stored)
            _message.value = UiMessage.SAVED
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            ReminderScheduler.cancel(app, note.id)
            val lines = repository.linesFor(note.id)
            repository.delete(note)
            lines.forEach { LineImageStore.delete(app, it.imageFile) }
            _message.value = UiMessage.DELETED
        }
    }

    fun togglePinned(note: Note) {
        viewModelScope.launch {
            repository.save(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleLocked(note: Note) {
        viewModelScope.launch {
            repository.save(note.copy(isLocked = !note.isLocked))
        }
    }

    fun setIncludeLockedExport(value: Boolean) {
        _includeLockedExport.value = value
    }

    fun showLockUnavailable() {
        _message.value = UiMessage.LOCK_UNAVAILABLE
    }

    fun saveFolder(folder: Folder) {
        viewModelScope.launch { repository.saveFolder(folder) }
    }

    fun deleteFolder(folder: Folder) {
        viewModelScope.launch {
            repository.deleteFolder(folder)
            _message.value = UiMessage.DELETED
        }
    }

    fun moveNoteToFolder(note: Note, folderId: Long?) {
        viewModelScope.launch { repository.moveNoteToFolder(note, folderId) }
    }

    fun setTheme(mode: ThemeMode) {
        app.preferences.themeMode = mode
        _themeMode.value = mode
    }

    fun setLanguage(mode: LanguageMode) {
        app.preferences.languageMode = mode
        _languageMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setShowLineNumbers(value: Boolean) {
        app.preferences.showLineNumbers = value
        _showLineNumbers.value = value
    }

    fun setShareImagesWithLines(value: Boolean) {
        app.preferences.shareImagesWithLines = value
        _shareImagesWithLines.value = value
    }

    fun openNote(noteId: Long) {
        _activeNoteId.value = noteId
    }

    fun closeNote() {
        _activeNoteId.value = null
    }

    fun addLine(noteId: Long, text: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nextPosition = repository.linesFor(noteId).size
            repository.saveLine(
                NoteLine(
                    noteId = noteId,
                    position = nextPosition,
                    text = text,
                    createdAt = now,
                    updatedAt = now
                )
            )
            _message.value = UiMessage.SAVED
        }
    }

    fun updateLine(line: NoteLine, text: String) {
        viewModelScope.launch {
            repository.saveLine(
                line.copy(text = text, updatedAt = System.currentTimeMillis())
            )
            _message.value = UiMessage.SAVED
        }
    }

    fun deleteLine(line: NoteLine) {
        viewModelScope.launch {
            val remaining = repository.linesFor(line.noteId).filterNot { it.id == line.id }
            repository.deleteLine(line)
            LineImageStore.delete(app, line.imageFile)
            if (remaining.isNotEmpty()) {
                repository.reorderLines(line.noteId, remaining.map(NoteLine::id))
            } else {
                repository.saveLine(
                    NoteLine(
                        noteId = line.noteId,
                        position = 0,
                        text = "",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            _message.value = UiMessage.DELETED
        }
    }

    fun moveLine(line: NoteLine, delta: Int) {
        viewModelScope.launch {
            val ordered = repository.linesFor(line.noteId).map(NoteLine::id).toMutableList()
            val oldIndex = ordered.indexOf(line.id)
            val newIndex = (oldIndex + delta).coerceIn(0, ordered.lastIndex)
            if (oldIndex >= 0 && oldIndex != newIndex) {
                ordered.removeAt(oldIndex)
                ordered.add(newIndex, line.id)
                repository.reorderLines(line.noteId, ordered)
            }
        }
    }

    fun shareLine(context: Context, line: NoteLine) =
        ShareUtils.shareLine(context, line, _shareImagesWithLines.value)

    fun attachImage(
        context: Context,
        lineId: Long,
        uri: Uri,
        description: String
    ) {
        viewModelScope.launch {
            runCatching {
                val line = activeLines.value.firstOrNull { it.id == lineId }
                    ?: throw IllegalArgumentException("Line not found")
                val newName = withContext(Dispatchers.IO) {
                    LineImageStore.import(context, uri)
                }
                repository.saveLine(
                    line.copy(
                        imageFile = newName,
                        imageDescription = description,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                LineImageStore.delete(context, line.imageFile)
            }.onSuccess {
                _message.value = UiMessage.SAVED
            }.onFailure {
                _message.value = UiMessage.IMPORT_FAILED
            }
        }
    }

    fun removeLineImage(context: Context, line: NoteLine) {
        viewModelScope.launch {
            repository.saveLine(
                line.copy(
                    imageFile = null,
                    imageDescription = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
            LineImageStore.delete(context, line.imageFile)
            _message.value = UiMessage.DELETED
        }
    }

    fun updateImageDescription(line: NoteLine, description: String) {
        viewModelScope.launch {
            repository.saveLine(
                line.copy(
                    imageDescription = description,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _message.value = UiMessage.SAVED
        }
    }

    suspend fun prepareImport(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val imported = readImport(context, uri)
            if (imported is TextImport) {
                _preparedTextImport.value = imported
                _preparedImport.value = null
            } else {
                _preparedImport.value = imported as PackageImport
                _preparedTextImport.value = null
            }
            true
        }.getOrElse {
            _message.value = UiMessage.IMPORT_FAILED
            _preparedImport.value = null
            false
        }
    }

    fun importPreparedNotes() {
        val packageImport = _preparedImport.value ?: return
        val imported = packageImport.notes
        viewModelScope.launch {
            runCatching {
                packageImport.images.forEach { (name, bytes) ->
                    LineImageStore.install(app, name, bytes)
                }
                repository.saveAll(imported).forEachIndexed { index, id ->
                    ReminderScheduler.schedule(app, imported[index].note.copy(id = id))
                }
            }.onSuccess {
                _preparedImport.value = null
                _message.value = UiMessage.IMPORTED
            }.onFailure {
                packageImport.images.keys.forEach { LineImageStore.delete(app, it) }
                _message.value = UiMessage.IMPORT_FAILED
            }
        }
    }

    fun clearPreparedImport() {
        _preparedImport.value = null
        _preparedTextImport.value = null
    }

    private fun readImport(context: Context, uri: Uri): Any {
                val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: throw IllegalArgumentException("Unreadable file")
                descriptor.use {
                    require(it.statSize in 1..NotePackage.MAX_ARCHIVE_BYTES) { "File is too large" }
                }
                val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= NotePackage.MAX_ARCHIVE_BYTES) { "File is too large" }
                        output.write(buffer, 0, read)
                    }
                    output.toByteArray()
                } ?: throw IllegalArgumentException("Unreadable file")
                return try {
                    NotePackage.read(bytes)
                } catch (error: IllegalArgumentException) {
                    val displayName = context.contentResolver.query(
                        uri,
                        arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else "Imported text"
                    } ?: "Imported text"
                    TextImport(TextNoteParser.title(displayName), TextNoteParser.parse(displayName, bytes.toString(Charsets.UTF_8)))
                } catch (error: Exception) {
                    throw error
                }
    }

    fun importPreparedText(split: Boolean, delimiter: String = "---") {
        val text = _preparedTextImport.value ?: return
        viewModelScope.launch {
            runCatching {
                val groups = if (split && text.lines.size > TextNoteParser.LONG_TEXT_LIMIT) {
                    TextNoteParser.split(text.lines, delimiter)
                } else {
                    listOf(text.lines)
                }
                val now = System.currentTimeMillis()
                val imports = groups.mapIndexed { index, lines ->
                    NoteImport(
                        Note(
                            title = if (index == 0) text.title else "${text.title} (${index + 1})",
                            createdAt = now,
                            updatedAt = now
                        ),
                        lines.mapIndexed { position, value ->
                            NoteLine(
                                noteId = 0,
                                position = position,
                                text = value,
                                createdAt = now,
                                updatedAt = now
                            )
                        }
                    )
                }
                repository.saveAll(imports)
            }.onSuccess {
                _preparedTextImport.value = null
                _message.value = UiMessage.IMPORTED
            }.onFailure {
                _message.value = UiMessage.IMPORT_FAILED
            }
        }
    }

    fun exportNotes(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val currentNotes = notes.value.filter {
                    _includeLockedExport.value || !it.isLocked
                }
                val linesByNote = currentNotes.associate { note ->
                    note.id to repository.linesFor(note.id)
                }
                val images = currentNotes.asSequence()
                    .flatMap { linesByNote[it.id].orEmpty().asSequence() }
                    .mapNotNull { line ->
                        line.imageFile?.takeIf { LineImageStore.file(app, it).isFile }?.let {
                            it to LineImageStore.file(app, it).readBytes()
                        }
                    }
                    .toMap()
                context.contentResolver.openOutputStream(uri, "wt")?.use {
                    NotePackage.write(it, currentNotes, linesByNote, images)
                } ?: throw IllegalArgumentException("Unwritable file")
            }.onSuccess {
                _message.value = UiMessage.EXPORTED
            }.onFailure {
                _message.value = UiMessage.EXPORT_FAILED
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    suspend fun linesFor(noteId: Long): List<NoteLine> = repository.linesFor(noteId)

    fun shareNote(context: Context, note: Note) {
        viewModelScope.launch {
            ShareUtils.shareNote(context, note, repository.linesFor(note.id))
        }
    }

    companion object {
        class Factory(private val app: MindNoteApplication) : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MindNoteViewModel(app) as T
        }
    }
}

enum class UiMessage {
    SAVED,
    DELETED,
    IMPORTED,
    EXPORTED,
    IMPORT_FAILED,
    EXPORT_FAILED
    ,LOCK_UNAVAILABLE
}
