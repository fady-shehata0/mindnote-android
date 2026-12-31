package com.mindnote.app.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindnote.app.MindNoteApplication
import com.mindnote.app.data.LanguageMode
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteRepository
import com.mindnote.app.data.ThemeMode
import com.mindnote.app.io.NoteJson
import com.mindnote.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.stateIn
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
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val searchResults: StateFlow<List<Note>> = searchQuery
        .flatMapLatest(repository::search)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    private val _themeMode = MutableStateFlow(app.preferences.themeMode)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _languageMode = MutableStateFlow(app.preferences.languageMode)
    val languageMode: StateFlow<LanguageMode> = _languageMode.asStateFlow()

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()
    private val _preparedImport = MutableStateFlow<List<Note>?>(null)
    val preparedImport: StateFlow<List<Note>?> = _preparedImport.asStateFlow()

    fun save(note: Note) {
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
            val id = repository.save(saved)
            val stored = saved.copy(id = id)
            ReminderScheduler.cancel(app, id)
            ReminderScheduler.schedule(app, stored)
            _message.value = UiMessage.SAVED
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            ReminderScheduler.cancel(app, note.id)
            repository.delete(note)
            _message.value = UiMessage.DELETED
        }
    }

    fun togglePinned(note: Note) {
        viewModelScope.launch {
            repository.save(note.copy(isPinned = !note.isPinned))
        }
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

    suspend fun prepareImport(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val imported = readImport(context, uri)
            _preparedImport.value = imported
            true
        }.getOrElse {
            _message.value = UiMessage.IMPORT_FAILED
            _preparedImport.value = null
            false
        }
    }

    fun importPreparedNotes() {
        val imported = _preparedImport.value ?: return
        viewModelScope.launch {
            runCatching {
                repository.saveAll(imported).forEachIndexed { index, id ->
                    ReminderScheduler.schedule(app, imported[index].copy(id = id))
                }
            }.onSuccess {
                _preparedImport.value = null
                _message.value = UiMessage.IMPORTED
            }.onFailure {
                _message.value = UiMessage.IMPORT_FAILED
            }
        }
    }

    fun clearPreparedImport() {
        _preparedImport.value = null
    }

    private fun readImport(context: Context, uri: Uri): List<Note> {
                val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: throw IllegalArgumentException("Unreadable file")
                descriptor.use {
                    require(it.statSize in 1..NoteJson.MAX_IMPORT_BYTES) { "File is too large" }
                }
                val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= NoteJson.MAX_IMPORT_BYTES) { "File is too large" }
                        output.write(buffer, 0, read)
                    }
                    output.toString(Charsets.UTF_8.name())
                } ?: throw IllegalArgumentException("Unreadable file")
                return NoteJson.decode(json, System.currentTimeMillis())
    }

    fun exportNotes(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = NoteJson.encode(notes.value)
                context.contentResolver.openOutputStream(uri, "wt")?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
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
}
