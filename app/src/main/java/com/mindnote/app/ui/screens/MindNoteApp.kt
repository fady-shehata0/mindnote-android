@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.mindnote.app.ui.screens

import android.content.Context
import android.app.AlarmManager
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Note
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.app.NotificationManagerCompat
import com.mindnote.app.BuildConfig
import com.mindnote.app.R
import com.mindnote.app.data.LanguageMode
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteLine
import com.mindnote.app.data.Folder
import com.mindnote.app.data.LineSearchResult
import com.mindnote.app.data.ThemeMode
import com.mindnote.app.io.NoteJson
import com.mindnote.app.io.ShareUtils
import com.mindnote.app.ui.MindNoteViewModel
import com.mindnote.app.ui.UiMessage
import com.mindnote.app.reminder.ReminderTime
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.mindnote.app.io.LineImageStore
import com.mindnote.app.io.TextNoteParser
import com.mindnote.app.reminder.RepeatRule

private enum class Destination {
    HOME,
    GENERAL,
    SCHEDULED,
    FOLDERS,
    SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindNoteApp(
    viewModel: MindNoteViewModel,
    pendingImportUri: Uri?,
    requestedNoteId: Long?,
    onConsumeImport: () -> Unit,
    onConsumeRequestedNote: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onLanguageSelected: (LanguageMode) -> Unit,
    onShareApp: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onContact: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestExactAlarms: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    pendingImageUri: Uri?,
    pendingImageLineId: Long?,
    onConsumeImage: () -> Unit,
    onPickImage: (Long) -> Unit,
    onChooseBackupFolder: () -> Unit,
    backupFolderUri: String?,
    lastBackupTime: Long,
    lastBackupResult: String,
    onAuthenticate: (Note, () -> Unit) -> Unit,
    permissionRevision: Int
) {
    val context = LocalContext.current
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val lineSearchResults by viewModel.lineSearchResults.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val languageMode by viewModel.languageMode.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val preparedImport by viewModel.preparedImport.collectAsStateWithLifecycle()
    val preparedTextImport by viewModel.preparedTextImport.collectAsStateWithLifecycle()
    val activeLines by viewModel.activeLines.collectAsStateWithLifecycle()
    val showLineNumbers by viewModel.showLineNumbers.collectAsStateWithLifecycle()
    val shareImagesWithLines by viewModel.shareImagesWithLines.collectAsStateWithLifecycle()
    val includeLockedExport by viewModel.includeLockedExport.collectAsStateWithLifecycle()
    var destination by rememberSaveable { mutableStateOf(Destination.HOME) }
    var editorNote by remember { mutableStateOf<Note?>(null) }
    var editorVisible by remember { mutableStateOf(false) }
    var actionNote by remember { mutableStateOf<Note?>(null) }
    var deleteCandidate by remember { mutableStateOf<Note?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var languageOpen by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }
    var contactOpen by remember { mutableStateOf(false) }
    var exportWarningOpen by remember { mutableStateOf(false) }
    var openedNote by remember { mutableStateOf<Note?>(null) }
    var selectedLineId by remember { mutableStateOf<Long?>(null) }
    var imageDescriptionLine by remember { mutableStateOf<NoteLine?>(null) }
    var lineEditor by remember { mutableStateOf<NoteLine?>(null) }
    var addLineVisible by remember { mutableStateOf(false) }
    var selectedLineIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var folderEditor by remember { mutableStateOf<Folder?>(null) }
    var createFolderVisible by remember { mutableStateOf(false) }
    var currentFolder by remember { mutableStateOf<Folder?>(null) }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }
    var moveNoteCandidate by remember { mutableStateOf<Note?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val addNoteFocusRequester = remember { FocusRequester() }
    val developerFacebookUrl = stringResource(R.string.developer_facebook_url)
    val developerTelegramUrl = stringResource(R.string.developer_telegram_url)

    BackHandler(enabled = openedNote != null) {
        if (selectedLineIds.isNotEmpty()) {
            selectedLineIds = emptySet()
        } else {
            openedNote = null
            viewModel.closeNote()
        }
    }

    LaunchedEffect(requestedNoteId, notes) {
        if (requestedNoteId != null) {
            notes.firstOrNull { it.id == requestedNoteId }?.let {
                onAuthenticate(it) {
                    openedNote = it
                    viewModel.openNote(it.id)
                    onConsumeRequestedNote()
                }
            }

        }
    }

    LaunchedEffect(pendingImportUri) {
        pendingImportUri?.let { uri ->
            if (!viewModel.prepareImport(context, uri)) {
                onConsumeImport()
            }
        }
    }

    val localizedMessage = message?.let {
        when (it) {
            UiMessage.SAVED -> stringResource(R.string.message_saved)
            UiMessage.DELETED -> stringResource(R.string.message_deleted)
            UiMessage.IMPORTED -> stringResource(R.string.message_imported)
            UiMessage.EXPORTED -> stringResource(R.string.message_exported)
            UiMessage.IMPORT_FAILED -> stringResource(R.string.message_import_failed)
            UiMessage.EXPORT_FAILED -> stringResource(R.string.message_export_failed)
            UiMessage.LOCK_UNAVAILABLE -> stringResource(R.string.lock_unavailable)
        }
    }
    LaunchedEffect(message, localizedMessage) {
        if (localizedMessage != null) {
            scope.launch { snackbarHostState.showSnackbar(localizedMessage) }
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(openedNote?.title?.ifBlank { stringResource(R.string.untitled_note) }
                        ?: stringResource(R.string.app_name))
                },
                navigationIcon = {
                    if (openedNote != null) {
                        IconButton(
                            onClick = {
                                if (selectedLineIds.isNotEmpty()) {
                                    selectedLineIds = emptySet()
                                } else {
                                    openedNote = null
                                    viewModel.closeNote()
                                }
                            }
                        ) {
                            Icon(
                                if (selectedLineIds.isNotEmpty()) Icons.Default.Close
                                else Icons.Default.ArrowBack,
                                contentDescription = stringResource(
                                    if (selectedLineIds.isNotEmpty()) R.string.cancel_selection
                                    else R.string.back
                                )
                            )
                        }
                    }
                },
                actions = {
                    if (openedNote == null) IconButton(
                        onClick = { menuOpen = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.more_options)
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        OverflowItem(R.string.about, Icons.Default.Info) {
                            menuOpen = false
                            aboutOpen = true
                        }
                        OverflowItem(R.string.language, Icons.Default.Language) {
                            menuOpen = false
                            languageOpen = true
                        }
                        OverflowItem(
                            R.string.update_app,
                            Icons.Default.SystemUpdate
                        ) {
                            menuOpen = false
                            onOpenUrl(context.getString(R.string.store_url))
                        }
                        OverflowItem(R.string.contact_developers, Icons.Default.Email) {
                            menuOpen = false
                            contactOpen = true
                        }
                        OverflowItem(R.string.share_app, Icons.Default.Share) {
                            menuOpen = false
                            onShareApp()
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (openedNote != null && selectedLineIds.isNotEmpty()) {
                SelectionBar(
                    count = selectedLineIds.size,
                    onShare = {
                        activeLines.filter { it.id in selectedLineIds }
                            .forEach { viewModel.shareLine(context, it) }
                        selectedLineIds = emptySet()
                    },
                    onDelete = {
                        activeLines.filter { it.id in selectedLineIds }
                            .forEach(viewModel::deleteLine)
                        selectedLineIds = emptySet()
                    },
                    onCancel = { selectedLineIds = emptySet() }
                )
            } else if (openedNote == null) {
                NavigationBar {
                    destinationOptions().forEach { item ->
                        NavigationBarItem(
                            selected = destination == item.destination,
                            onClick = { destination = item.destination },
                            icon = { Icon(item.icon, contentDescription = stringResource(item.label)) },
                            label = { Text(stringResource(item.label)) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (destination != Destination.SETTINGS) {
                FloatingActionButton(
                    onClick = {
                        if (openedNote != null) {
                            addLineVisible = true
                        } else if (destination == Destination.FOLDERS) {
                            createFolderVisible = true
                        } else {
                            editorNote = null
                            editorVisible = true
                        }
                    },
                    modifier = Modifier.focusRequester(addNoteFocusRequester),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(
                            if (openedNote != null) R.string.add_line else R.string.add_note
                        )
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    ) { innerPadding ->
        if (openedNote != null) {
            NoteLinesScreen(
                note = openedNote!!,
                lines = activeLines,
                showLineNumbers = showLineNumbers,
                selectedIds = selectedLineIds,
                onOpen = { selectedLineId = it.id },
                onEdit = { lineEditor = it },
                onDelete = viewModel::deleteLine,
                onMoveUp = { line ->
                    if (line.position == 0) {
                        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.line_first)) }
                    } else viewModel.moveLine(line, -1)
                },
                onMoveDown = { line ->
                    if (line.position == activeLines.lastIndex) {
                        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.line_last)) }
                    } else viewModel.moveLine(line, 1)
                },
                onShare = { viewModel.shareLine(context, it) },
                onImage = { onPickImage(it.id) },
                onToggleSelected = { line ->
                    selectedLineIds = if (line.id in selectedLineIds) {
                        selectedLineIds - line.id
                    } else {
                        selectedLineIds + line.id
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else when (destination) {
            Destination.HOME -> HomeScreen(
                notes = notes,
                folders = folders,
                displayedNotes = searchResults,
                lineSearchResults = lineSearchResults,
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::setSearchQuery,
                onOpen = { note -> onAuthenticate(note) {
                    openedNote = note
                    viewModel.openNote(note.id)
                } },
                onLongPress = { actionNote = it },
                onEdit = { note -> onAuthenticate(note) {
                    editorNote = note
                    editorVisible = true
                } },
                onShare = { note -> onAuthenticate(note) { viewModel.shareNote(context, note) } },
                onDelete = { deleteCandidate = it },
                onTogglePin = viewModel::togglePinned,
                onOpenLineResult = { result ->
                    notes.firstOrNull { it.id == result.line.noteId }?.let {
                        openedNote = it
                        selectedLineId = result.line.id
                        viewModel.openNote(it.id)
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
            Destination.GENERAL -> NotesScreen(
                notes = searchResults
                    .filterNot { it.isScheduled }
                    .filter { currentFolder == null || it.folderId == currentFolder?.id },
                currentFolderName = currentFolder?.name,
                onClearFolder = { currentFolder = null },
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::setSearchQuery,
                onOpen = { note -> onAuthenticate(note) {
                    openedNote = note
                    viewModel.openNote(note.id)
                } },
                onLongPress = { actionNote = it },
                onEdit = { note -> onAuthenticate(note) {
                    editorNote = note
                    editorVisible = true
                } },
                onShare = { note -> onAuthenticate(note) { viewModel.shareNote(context, note) } },
                onDelete = { deleteCandidate = it },
                onTogglePin = viewModel::togglePinned,
                modifier = Modifier.padding(innerPadding)
            )
            Destination.SCHEDULED -> NotesScreen(
                notes = searchResults.filter { it.isScheduled }.sortedBy { it.scheduledAt },
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::setSearchQuery,
                onOpen = { note -> onAuthenticate(note) {
                    openedNote = note
                    viewModel.openNote(note.id)
                } },
                onLongPress = { actionNote = it },
                onEdit = { note -> onAuthenticate(note) {
                    editorNote = note
                    editorVisible = true
                } },
                onShare = { note -> onAuthenticate(note) { viewModel.shareNote(context, note) } },
                onDelete = { deleteCandidate = it },
                onTogglePin = viewModel::togglePinned,
                modifier = Modifier.padding(innerPadding)
            )
            Destination.FOLDERS -> FoldersScreen(
                folders = folders,
                notes = notes,
                onCreate = { createFolderVisible = true },
                onRename = { folderEditor = it },
                onDelete = { folderToDelete = it },
                onOpenFolder = { folder ->
                    currentFolder = folder
                    destination = Destination.GENERAL
                    viewModel.setSearchQuery("")
                },
                modifier = Modifier.padding(innerPadding)
            )
            Destination.SETTINGS -> SettingsScreen(
                themeMode = themeMode,
                languageMode = languageMode,
                onThemeSelected = viewModel::setTheme,
                onLanguageSelected = onLanguageSelected,
                onImport = onImport,
                onExport = { exportWarningOpen = true },
                onRequestNotifications = onRequestNotifications,
                onRequestExactAlarms = onRequestExactAlarms,
                onOpenBatterySettings = onOpenBatterySettings,
                onChooseBackupFolder = onChooseBackupFolder,
                backupFolderUri = backupFolderUri,
                lastBackupTime = lastBackupTime,
                lastBackupResult = lastBackupResult,
                permissionRevision = permissionRevision,
                showLineNumbers = showLineNumbers,
                shareImagesWithLines = shareImagesWithLines,
                onShowLineNumbers = viewModel::setShowLineNumbers,
                onShareImagesWithLines = viewModel::setShareImagesWithLines,
                modifier = Modifier.padding(innerPadding)
            )
        }

        if (createFolderVisible || folderEditor != null) {
            FolderEditorDialog(
                folder = folderEditor,
                nextPosition = folders.size,
                onDismiss = {
                    createFolderVisible = false
                    folderEditor = null
                },
                onSave = { folder ->
                    viewModel.saveFolder(folder)
                    createFolderVisible = false
                    folderEditor = null
                }
            )
        }

        folderToDelete?.let { folder ->
            AlertDialog(
                onDismissRequest = { folderToDelete = null },
                title = { Text(stringResource(R.string.delete_folder)) },
                text = { Text(stringResource(R.string.delete_folder_warning, folder.name)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteFolder(folder)
                        folderToDelete = null
                    }) { Text(stringResource(R.string.delete)) }
                },
                dismissButton = {
                    TextButton(onClick = { folderToDelete = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }

    if (editorVisible) {
        NoteEditorDialog(
            note = editorNote,
            defaultScheduled = destination == Destination.SCHEDULED,
            loadContent = { noteId -> viewModel.linesFor(noteId).joinToString("\n") { it.text } },
            onDismiss = {
                editorVisible = false
                scope.launch { addNoteFocusRequester.requestFocus() }
            },
            onSave = { note, content ->
                viewModel.save(note, content)
                editorVisible = false
                scope.launch { addNoteFocusRequester.requestFocus() }
            }
        )
    }

    if (addLineVisible) {
        LineEditorDialog(
            line = null,
            onDismiss = { addLineVisible = false },
            onSave = { text ->
                openedNote?.let { viewModel.addLine(it.id, text) }
                addLineVisible = false
            }
        )
    }

    lineEditor?.let { line ->
        LineEditorDialog(
            line = line,
            onDismiss = { lineEditor = null },
            onSave = { text ->
                viewModel.updateLine(line, text)
                lineEditor = null
            }
        )
    }

    selectedLineId?.let { lineId ->
        activeLines.firstOrNull { it.id == lineId }?.let { line ->
            LineDetailDialog(
                line = line,
                position = activeLines.indexOfFirst { it.id == lineId } + 1,
                total = activeLines.size,
                onDismiss = { selectedLineId = null },
                onEdit = {
                    selectedLineId = null
                    lineEditor = line
                },
                onShare = { viewModel.shareLine(context, line) },
                onImage = { onPickImage(line.id) },
                onDeleteImage = {
                    viewModel.removeLineImage(context, line)
                    selectedLineId = null
                },
                onEditImageDescription = {
                    selectedLineId = null
                    imageDescriptionLine = line
                }
            )
        }
    }

    if (pendingImageUri != null && pendingImageLineId != null) {
        ImageDescriptionDialog(
            onDismiss = onConsumeImage,
            onSave = { description ->
                viewModel.attachImage(
                    context,
                    pendingImageLineId,
                    pendingImageUri,
                    description
                )
                onConsumeImage()
            }
        )
    }

    imageDescriptionLine?.let { line ->
        ImageDescriptionDialog(
            initialDescription = line.imageDescription.orEmpty(),
            onDismiss = { imageDescriptionLine = null },
            onSave = { description ->
                viewModel.updateImageDescription(line, description)
                imageDescriptionLine = null
            }
        )
    }

    actionNote?.let { note ->
        NoteActionSheet(
            note = note,
            onDismiss = { actionNote = null },
            onEdit = {
                onAuthenticate(note) {
                    editorNote = note
                    editorVisible = true
                }
                actionNote = null
            },
            onShare = {
                onAuthenticate(note) { viewModel.shareNote(context, note) }
                actionNote = null
            },
            onDelete = {
                deleteCandidate = note
                actionNote = null
            },
            onTogglePin = {
                viewModel.togglePinned(note)
                actionNote = null
            },
            onMove = {
                moveNoteCandidate = note
                actionNote = null
            },
            onToggleLock = {
                onAuthenticate(note.copy(isLocked = true)) {
                    viewModel.toggleLocked(note)
                }
                actionNote = null
            }
        )
    }

    moveNoteCandidate?.let { note ->
        FolderSelectionDialog(
            folders = folders,
            selectedFolderId = note.folderId,
            onSelect = { folderId ->
                viewModel.moveNoteToFolder(note, folderId)
                moveNoteCandidate = null
            },
            onDismiss = { moveNoteCandidate = null }
        )
    }

    deleteCandidate?.let { note ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text(stringResource(R.string.delete_note)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_confirmation,
                        note.title.ifBlank { stringResource(R.string.untitled_note) }
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(note)
                    deleteCandidate = null
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (pendingImportUri != null && preparedImport != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearPreparedImport()
                onConsumeImport()
            },
            icon = { Icon(Icons.Default.Upload, contentDescription = null) },
            title = { Text(stringResource(R.string.import_notes)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.confirm_import_count,
                        preparedImport?.notes.orEmpty().size,
                        preparedImport?.notes.orEmpty().size
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.importPreparedNotes()
                    onConsumeImport()
                }) { Text(stringResource(R.string.import_file)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.clearPreparedImport()
                    onConsumeImport()
                }) {
                    Text(stringResource(R.string.cancel))
                }

                if (exportWarningOpen) {
                    var includeLocked by rememberSaveable { mutableStateOf(includeLockedExport) }
                    AlertDialog(
                        onDismissRequest = { exportWarningOpen = false },
                        title = { Text(stringResource(R.string.export_images_notice_title)) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.export_images_notice))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = includeLocked,
                                        onCheckedChange = { includeLocked = it }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.include_locked_export))
                                }
                                if (includeLocked) {
                                    Text(
                                        stringResource(R.string.include_locked_warning),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                exportWarningOpen = false
                                viewModel.setIncludeLockedExport(includeLocked)
                                onExport()
                            }) { Text(stringResource(R.string.export_notes)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { exportWarningOpen = false }) {
                                Text(stringResource(R.string.cancel))
                            }
                        }
                    )
                }

                if (pendingImportUri != null && preparedTextImport != null) {
                    val textImport = preparedTextImport!!
                    TextImportDialog(
                        title = textImport.title,
                        lineCount = textImport.lines.size,
                        onDismiss = {
                            viewModel.clearPreparedImport()
                            onConsumeImport()
                        },
                        onSingle = {
                            viewModel.importPreparedText(split = false)
                            onConsumeImport()
                        },
                        onSplit = { delimiter ->
                            viewModel.importPreparedText(split = true, delimiter = delimiter)
                            onConsumeImport()
                        }
                    )
                }
            }
        )
    }

    if (languageOpen) {
        SelectionDialog(
            title = stringResource(R.string.language),
            options = listOf(
                LanguageMode.SYSTEM to stringResource(R.string.system),
                LanguageMode.ENGLISH to stringResource(R.string.english),
                LanguageMode.ARABIC to stringResource(R.string.arabic)
            ),
            selected = languageMode,
            onSelect = {
                languageOpen = false
                onLanguageSelected(it)
            },
            onDismiss = { languageOpen = false }
        )
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text(stringResource(R.string.app_name)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.about_description))
                    Text(
                        stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        stringResource(R.string.privacy_description),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { aboutOpen = false }) {
                    Text(stringResource(R.string.dismiss))
                }
            }
        )
    }

    if (contactOpen) {
        ContactDeveloperDialog(
            onDismiss = { contactOpen = false },
            onFacebook = {
                contactOpen = false
                onOpenUrl(developerFacebookUrl)
            },
            onTelegram = {
                contactOpen = false
                onOpenUrl(developerTelegramUrl)
            },
            onEmail = {
                contactOpen = false
                onContact()
            }
        )
    }
}

@Composable
private fun ContactDeveloperDialog(
    onDismiss: () -> Unit,
    onFacebook: () -> Unit,
    onTelegram: () -> Unit,
    onEmail: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Email, contentDescription = null) },
        title = { Text(stringResource(R.string.contact_developers)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.developer_name))
                SettingsAction(Icons.Default.Language, stringResource(R.string.contact_facebook), onFacebook)
                SettingsAction(Icons.Default.Share, stringResource(R.string.contact_telegram), onTelegram)
                SettingsAction(Icons.Default.Email, stringResource(R.string.contact_email), onEmail)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dismiss))
            }
        }
    )
}

@Composable
private fun OverflowItem(
    text: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(stringResource(text)) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        onClick = onClick
    )
}

private data class DestinationOption(
    val destination: Destination,
    val label: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun destinationOptions() = listOf(
    DestinationOption(Destination.HOME, R.string.home, Icons.Default.Home),
    DestinationOption(Destination.GENERAL, R.string.general_notes, Icons.AutoMirrored.Filled.Note),
    DestinationOption(Destination.SCHEDULED, R.string.scheduled_notes, Icons.Default.Schedule),
    DestinationOption(Destination.FOLDERS, R.string.folders, Icons.Default.Folder),
    DestinationOption(Destination.SETTINGS, R.string.settings, Icons.Default.Settings)
)

@Composable
private fun HomeScreen(
    notes: List<Note>,
    folders: List<Folder>,
    displayedNotes: List<Note>,
    lineSearchResults: List<LineSearchResult>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpen: (Note) -> Unit,
    onLongPress: (Note) -> Unit,
    onEdit: (Note) -> Unit,
    onShare: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onOpenLineResult: (LineSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheduled = displayedNotes.filter {
        it.isScheduled && (it.scheduledAt ?: 0) > System.currentTimeMillis()
    }
        .sortedBy { it.scheduledAt }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange
            )
        }
        if (searchQuery.isNotBlank()) {
            if (lineSearchResults.isEmpty()) {
                item { EmptyState(stringResource(R.string.no_search_results)) }
            } else {
                item { SectionTitle(stringResource(R.string.search_line_results)) }
                items(lineSearchResults, key = { it.line.id }) { result ->
                    SearchLineCard(
                        result = result,
                        folderName = notes.firstOrNull { it.id == result.line.noteId }
                            ?.folderId
                            ?.let { folderId -> folders.firstOrNull { it.id == folderId }?.name },
                        onOpen = onOpenLineResult
                    )
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                    title = pluralStringResource(R.plurals.notes_count, notes.size, notes.size),
                            icon = Icons.AutoMirrored.Filled.Note,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = pluralStringResource(R.plurals.scheduled_count, scheduled.size, scheduled.size),
                    icon = Icons.Default.Notifications,
                    modifier = Modifier.weight(1f)
                )
                }
            }
            item { SectionTitle(stringResource(R.string.upcoming_reminders)) }
            if (scheduled.isEmpty()) {
                item { EmptyState(stringResource(R.string.no_upcoming_reminders)) }
            } else {
                items(scheduled.take(3), key = { "upcoming-${it.id}" }) {
                    NoteCard(it, onOpen, onLongPress, onEdit, onShare, onDelete, onTogglePin)
                }
            }
            item { SectionTitle(stringResource(R.string.recent_notes)) }
            if (displayedNotes.isEmpty()) {
                item {
                    EmptyState(
                        stringResource(R.string.empty_notes),
                        stringResource(R.string.empty_notes_hint)
                    )
                }
            } else {
                items(displayedNotes.take(8), key = { "recent-${it.id}" }) {
                    NoteCard(it, onOpen, onLongPress, onEdit, onShare, onDelete, onTogglePin)
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer
    )) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(
                title,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun NotesScreen(
    notes: List<Note>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpen: (Note) -> Unit,
    onLongPress: (Note) -> Unit,
    onEdit: (Note) -> Unit,
    onShare: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    currentFolderName: String? = null,
    onClearFolder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (notes.isEmpty()) {
        Column(modifier.fillMaxSize().padding(16.dp)) {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange
            )
            if (currentFolderName != null) {
                AssistChip(
                    onClick = onClearFolder,
                    label = { Text(stringResource(R.string.folder_filter, currentFolderName)) },
                    leadingIcon = { Icon(Icons.Default.Close, contentDescription = null) }
                )
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    stringResource(
                        if (searchQuery.isBlank()) R.string.empty_notes
                        else R.string.no_search_results
                    ),
                    if (searchQuery.isBlank()) stringResource(R.string.empty_notes_hint) else null
                )
            }

        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange
            )
        }
        items(notes, key = { it.id }) {
            NoteCard(it, onOpen, onLongPress, onEdit, onShare, onDelete, onTogglePin)
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(R.string.search_notes)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SearchLineCard(
    result: LineSearchResult,
    folderName: String?,
    onOpen: (LineSearchResult) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = { onOpen(result) }, onLongClick = null)
            .semantics(mergeDescendants = true) {
                role = Role.Button
            }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                result.noteTitle.ifBlank { stringResource(R.string.untitled_note) },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            folderName?.let {
                Text(
                    stringResource(R.string.folder_name_value, it),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                result.line.text.ifBlank { stringResource(R.string.empty_line) },
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(R.string.search_line_position, result.line.position + 1),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun FoldersScreen(
    folders: List<Folder>,
    notes: List<Note>,
    onCreate: () -> Unit,
    onRename: (Folder) -> Unit,
    onDelete: (Folder) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                stringResource(R.string.folders),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
        }
        items(folders, key = Folder::id) { folder ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onOpenFolder(folder) },
                        onLongClick = { onRename(folder) }
                    )
            ) {
                ListItem(
                    headlineContent = { Text(folder.name) },
                    supportingContent = {
                        Text(
                            pluralStringResource(
                                R.plurals.notes_count,
                                notes.count { it.folderId == folder.id },
                                notes.count { it.folderId == folder.id }
                            )
                        )
                    },
                    leadingContent = { Icon(Icons.Default.Folder, contentDescription = null) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { onRename(folder) }) {
                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.rename_folder))
                            }
                            IconButton(onClick = { onDelete(folder) }) {
                                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_folder))
                            }
                        }
                    }
                )
            }
        }
        item {
            SettingsAction(Icons.Default.Add, stringResource(R.string.create_folder), onCreate)
        }
    }
}

@Composable
private fun FolderEditorDialog(
    folder: Folder?,
    nextPosition: Int,
    onDismiss: () -> Unit,
    onSave: (Folder) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(folder?.name.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (folder == null) R.string.create_folder else R.string.rename_folder)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                label = { Text(stringResource(R.string.folder_name)) }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        folder?.copy(name = name.trim()) ?: Folder(
                            name = name.trim(),
                            position = nextPosition,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun FolderSelectionDialog(
    folders: List<Folder>,
    selectedFolderId: Long?,
    onSelect: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.move_to_folder)) },
        text = {
            Column {
                ChoiceRow(stringResource(R.string.no_folder), selectedFolderId == null) {
                    onSelect(null)
                }
                folders.forEach { folder ->
                    ChoiceRow(folder.name, selectedFolderId == folder.id) {
                        onSelect(folder.id)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun NoteLinesScreen(
    note: Note,
    lines: List<NoteLine>,
    showLineNumbers: Boolean,
    selectedIds: Set<Long>,
    onOpen: (NoteLine) -> Unit,
    onEdit: (NoteLine) -> Unit,
    onDelete: (NoteLine) -> Unit,
    onMoveUp: (NoteLine) -> Unit,
    onMoveDown: (NoteLine) -> Unit,
    onShare: (NoteLine) -> Unit,
    onImage: (NoteLine) -> Unit,
    onToggleSelected: (NoteLine) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                note.title.ifBlank { stringResource(R.string.untitled_note) },
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        items(lines, key = NoteLine::id) { line ->
            NoteLineCard(
                line = line,
                showLineNumbers = showLineNumbers,
                total = lines.size,
                selected = line.id in selectedIds,
                onOpen = onOpen,
                onEdit = onEdit,
                onDelete = onDelete,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onShare = onShare,
                onImage = onImage,
                onToggleSelected = onToggleSelected
            )
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteLineCard(
    line: NoteLine,
    showLineNumbers: Boolean,
    total: Int,
    selected: Boolean,
    onOpen: (NoteLine) -> Unit,
    onEdit: (NoteLine) -> Unit,
    onDelete: (NoteLine) -> Unit,
    onMoveUp: (NoteLine) -> Unit,
    onMoveDown: (NoteLine) -> Unit,
    onShare: (NoteLine) -> Unit,
    onImage: (NoteLine) -> Unit,
    onToggleSelected: (NoteLine) -> Unit
) {
    val edit = stringResource(R.string.edit_line)
    val delete = stringResource(R.string.delete_line)
    val up = stringResource(R.string.move_line_up)
    val down = stringResource(R.string.move_line_down)
    val share = stringResource(R.string.share_line)
    val image = stringResource(R.string.add_change_image)
    val select = stringResource(R.string.select_line)
    val selectedState = stringResource(
        if (selected) R.string.line_selected else R.string.line_not_selected
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onOpen(line) },
                onLongClick = { onToggleSelected(line) }
            )
            .semantics(mergeDescendants = true) {
                stateDescription = selectedState
                customActions = listOf(
                    CustomAccessibilityAction(edit) { onEdit(line); true },
                    CustomAccessibilityAction(delete) { onDelete(line); true },
                    CustomAccessibilityAction(up) { onMoveUp(line); true },
                    CustomAccessibilityAction(down) { onMoveDown(line); true },
                    CustomAccessibilityAction(share) { onShare(line); true },
                    CustomAccessibilityAction(image) { onImage(line); true },
                    CustomAccessibilityAction(select) { onToggleSelected(line); true }
                )
                role = Role.Button
            }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                line.text.ifBlank { stringResource(R.string.empty_line) },
                style = MaterialTheme.typography.bodyLarge
            )
            if (showLineNumbers) {
                Text(
                    stringResource(R.string.line_position, line.position + 1, total),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (line.imageFile != null) {
                Text(
                    line.imageDescription?.takeIf(String::isNotBlank)
                        ?: stringResource(R.string.image_without_description),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    NavigationBar {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                pluralStringResource(R.plurals.selected_lines_count, count, count),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Row {
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share_selected))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_selected))
                }
                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cancel_selection))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteCard(
    note: Note,
    onOpen: (Note) -> Unit,
    onLongPress: (Note) -> Unit,
    onEdit: (Note) -> Unit,
    onShare: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onTogglePin: (Note) -> Unit
) {
    val title = note.title.ifBlank { stringResource(R.string.untitled_note) }
    val reminderState = stringResource(R.string.reminder_scheduled_state)
    val editLabel = stringResource(R.string.edit_note)
    val shareLabel = stringResource(R.string.share)
    val deleteLabel = stringResource(R.string.delete)
    val pinLabel = stringResource(if (note.isPinned) R.string.unpin_note else R.string.pin_note)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onOpen(note) },
                onLongClick = { onLongPress(note) }
            )
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (note.isScheduled) {
                    stateDescription = reminderState
                }
                customActions = listOf(
                    CustomAccessibilityAction(editLabel) {
                        onEdit(note)
                        true
                    },
                    CustomAccessibilityAction(shareLabel) {
                        onShare(note)
                        true
                    },
                    CustomAccessibilityAction(pinLabel) {
                        onTogglePin(note)
                        true
                    },
                    CustomAccessibilityAction(deleteLabel) {
                        onDelete(note)
                        true
                    }
                )
            }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (note.isPinned) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.note_pinned),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (note.isLocked) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = stringResource(R.string.locked_note),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (note.isScheduled && note.scheduledAt != null) {
                Spacer(Modifier.height(10.dp))
                AssistChip(
                    onClick = { onOpen(note) },
                    label = { Text(formatDateTime(LocalContext.current, note.scheduledAt)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )
}

@Composable
private fun EmptyState(title: String, detail: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Note,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Text(title, style = MaterialTheme.typography.titleMedium)
        detail?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    languageMode: LanguageMode,
    onThemeSelected: (ThemeMode) -> Unit,
    onLanguageSelected: (LanguageMode) -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestExactAlarms: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onChooseBackupFolder: () -> Unit,
    backupFolderUri: String?,
    lastBackupTime: Long,
    lastBackupResult: String,
    permissionRevision: Int,
    showLineNumbers: Boolean,
    shareImagesWithLines: Boolean,
    onShowLineNumbers: (Boolean) -> Unit,
    onShareImagesWithLines: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var notificationRationaleVisible by remember { mutableStateOf(false) }
    val notificationsEnabled = remember(permissionRevision) {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val exactAlarmsEnabled = remember(permissionRevision) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsGroup(stringResource(R.string.theme)) {
            ChoiceRow(
                stringResource(R.string.system),
                selected = themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeSelected(ThemeMode.SYSTEM) }
            )
            ChoiceRow(
                stringResource(R.string.light),
                selected = themeMode == ThemeMode.LIGHT,
                onClick = { onThemeSelected(ThemeMode.LIGHT) }
            )
            ChoiceRow(
                stringResource(R.string.dark),
                selected = themeMode == ThemeMode.DARK,
                onClick = { onThemeSelected(ThemeMode.DARK) }
            )
        }
        SettingsGroup(stringResource(R.string.language)) {
            ChoiceRow(
                stringResource(R.string.system),
                selected = languageMode == LanguageMode.SYSTEM,
                onClick = { onLanguageSelected(LanguageMode.SYSTEM) }
            )
            ChoiceRow(
                stringResource(R.string.english),
                selected = languageMode == LanguageMode.ENGLISH,
                onClick = { onLanguageSelected(LanguageMode.ENGLISH) }
            )
            ChoiceRow(
                stringResource(R.string.arabic),
                selected = languageMode == LanguageMode.ARABIC,
                onClick = { onLanguageSelected(LanguageMode.ARABIC) }
            )
        }
        SettingsGroup(stringResource(R.string.reading_and_sharing)) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.show_line_numbers)) },
                trailingContent = {
                    Switch(
                        checked = showLineNumbers,
                        onCheckedChange = onShowLineNumbers
                    )
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.share_line_images)) },
                supportingContent = {
                    Text(stringResource(R.string.share_line_images_help))
                },
                trailingContent = {
                    Switch(
                        checked = shareImagesWithLines,
                        onCheckedChange = onShareImagesWithLines
                    )
                }
            )
        }
        SettingsGroup(stringResource(R.string.backup_and_restore)) {
            SettingsAction(Icons.Default.Upload, stringResource(R.string.import_notes), onImport)
            SettingsAction(Icons.Default.Download, stringResource(R.string.export_notes), onExport)
            SettingsAction(
                Icons.Default.Settings,
                stringResource(R.string.choose_backup_folder),
                onChooseBackupFolder
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.last_backup)) },
                supportingContent = {
                    Text(
                        if (lastBackupTime > 0) {
                            formatDateTime(context, lastBackupTime)
                        } else stringResource(R.string.no_backup_yet)
                    )
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.backup_status)) },
                supportingContent = { Text(lastBackupResult.ifBlank {
                    stringResource(R.string.waiting_for_backup)
                }) }
            )
        }
        SettingsGroup(stringResource(R.string.reminders_channel)) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.notification_permission)) },
                supportingContent = {
                    Text(
                        stringResource(
                            if (notificationsEnabled) R.string.permission_enabled
                            else R.string.notification_access
                        )
                    )
                },
                leadingContent = {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                },
                trailingContent = {
                    OutlinedButton(
                        onClick = { notificationRationaleVisible = true },
                        enabled = !notificationsEnabled,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            stringResource(
                                if (notificationsEnabled) R.string.permission_enabled
                                else R.string.enable_notifications
                            )
                        )
                    }
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.exact_alarm_permission)) },
                supportingContent = {
                    Text(
                        stringResource(
                            if (exactAlarmsEnabled) R.string.permission_enabled
                            else R.string.exact_alarm_access
                        )
                    )
                },
                leadingContent = {
                    Icon(Icons.Default.Schedule, contentDescription = null)
                },
                trailingContent = {
                    OutlinedButton(
                        onClick = onRequestExactAlarms,
                        enabled = !exactAlarmsEnabled,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            stringResource(
                                if (exactAlarmsEnabled) R.string.permission_enabled
                                else R.string.enable_exact_alarms
                            )
                        )
                    }
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.battery_settings)) },
                supportingContent = { Text(stringResource(R.string.battery_settings_description)) },
                leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                trailingContent = {
                    OutlinedButton(
                        onClick = onOpenBatterySettings,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(stringResource(R.string.open_settings)) }
                }
            )
        }
        SettingsGroup(stringResource(R.string.privacy)) {
            Text(
                stringResource(R.string.privacy_description),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                stringResource(R.string.lock_is_not_encryption),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (notificationRationaleVisible) {
        AlertDialog(
            onDismissRequest = { notificationRationaleVisible = false },
            title = { Text(stringResource(R.string.notification_permission)) },
            text = { Text(stringResource(R.string.notification_permission_rationale)) },
            confirmButton = {
                TextButton(onClick = {
                    notificationRationaleVisible = false
                    onRequestNotifications()
                }) { Text(stringResource(R.string.enable_notifications)) }
            },
            dismissButton = {
                TextButton(onClick = { notificationRationaleVisible = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Card {
        Column {
            Text(
                title,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.RadioButton }
            .combinedClickable(onClick = onClick, onLongClick = null),
        headlineContent = { Text(label) },
        trailingContent = {
            RadioButton(
                selected = selected,
                onClick = null,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    )
}

@Composable
private fun SettingsAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = null),
        headlineContent = { Text(label) },
        leadingContent = { Icon(icon, contentDescription = null) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteActionSheet(
    note: Note,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onMove: () -> Unit,
    onToggleLock: () -> Unit
) {
    val title = note.title.ifBlank { stringResource(R.string.untitled_note) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Text(
            stringResource(R.string.note_actions_for, title),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onEdit, onLongClick = null),
            headlineContent = { Text(stringResource(R.string.edit_note)) },
            leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) }
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onShare, onLongClick = null),
            headlineContent = { Text(stringResource(R.string.share)) },
            leadingContent = { Icon(Icons.Default.Share, contentDescription = null) }
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onTogglePin, onLongClick = null),
            headlineContent = {
                Text(
                    stringResource(
                        if (note.isPinned) R.string.unpin_note else R.string.pin_note
                    )
                )
            },
            leadingContent = { Icon(Icons.Default.PushPin, contentDescription = null) }
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onMove, onLongClick = null),
            headlineContent = { Text(stringResource(R.string.move_to_folder)) },
            leadingContent = { Icon(Icons.Default.Folder, contentDescription = null) }
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onToggleLock, onLongClick = null),
            headlineContent = {
                Text(stringResource(if (note.isLocked) R.string.unlock_setting else R.string.lock_note))
            },
            leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) }
        )
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onDelete, onLongClick = null),
            headlineContent = {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            },
            leadingContent = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LineEditorDialog(
    line: NoteLine?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by rememberSaveable { mutableStateOf(line?.text.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (line == null) R.string.add_line else R.string.edit_line
                )
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(NoteJson.MAX_CONTENT_LENGTH) },
                label = { Text(stringResource(R.string.line_text)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ImageDescriptionDialog(
    initialDescription: String = "",
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var description by rememberSaveable { mutableStateOf(initialDescription) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.image_description_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.image_description_help))
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it.take(NoteJson.MAX_IMAGE_DESCRIPTION_LENGTH)
                    },
                    label = { Text(stringResource(R.string.image_description)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

        },
        confirmButton = {
            Button(
                onClick = { onSave(description.trim()) },
                enabled = description.isNotBlank()
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onSave("") }) {
                    Text(stringResource(R.string.without_description))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun TextImportDialog(
    title: String,
    lineCount: Int,
    onDismiss: () -> Unit,
    onSingle: () -> Unit,
    onSplit: (String) -> Unit
) {
    var delimiter by rememberSaveable { mutableStateOf("---") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.import_text_large)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.import_text_count, title, lineCount))
                if (lineCount > TextNoteParser.LONG_TEXT_LIMIT) {
                    OutlinedTextField(
                        value = delimiter,
                        onValueChange = { delimiter = it },
                        label = { Text(stringResource(R.string.split_delimiter)) },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSingle) {
                Text(stringResource(R.string.one_long_note))
            }
        },
        dismissButton = {
            Row {
                if (lineCount > TextNoteParser.LONG_TEXT_LIMIT) {
                    TextButton(onClick = { onSplit(delimiter) }) {
                        Text(stringResource(R.string.split_notes))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun LineDetailDialog(
    line: NoteLine,
    position: Int,
    total: Int,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onImage: () -> Unit,
    onDeleteImage: () -> Unit,
    onEditImageDescription: () -> Unit
) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(null, line.imageFile) {
        value = line.imageFile?.let { name ->
            withContext(Dispatchers.IO) {
                LineImageStore.file(context, name)
                    .takeIf { it.exists() }
                    ?.let { BitmapFactory.decodeFile(it.absolutePath) }
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.AutoMirrored.Filled.Note, contentDescription = null) },
        title = { Text(stringResource(R.string.line_detail_title, position, total)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(line.text.ifBlank { stringResource(R.string.empty_line) })
                if (bitmap != null) {
                    Text(
                        line.imageDescription?.takeIf(String::isNotBlank)
                            ?: stringResource(R.string.image_without_description),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Image(
                        bitmap = bitmap!!.asImageBitmap(),
                        contentDescription = line.imageDescription?.takeIf(String::isNotBlank)
                            ?: stringResource(R.string.image_without_description),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onEdit) {
                Text(stringResource(R.string.edit_line))
            }
        },
        dismissButton = {
            Row {
                IconButton(onClick = onImage) {
                    Icon(Icons.Default.Image, contentDescription = stringResource(R.string.add_change_image))
                }
                if (line.imageFile != null) {
                    IconButton(onClick = onEditImageDescription) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_image_description))
                    }
                    IconButton(onClick = onDeleteImage) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_image))
                    }
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share_line))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.dismiss))
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteEditorDialog(
    note: Note?,
    defaultScheduled: Boolean,
    loadContent: suspend (Long) -> String,
    onDismiss: () -> Unit,
    onSave: (Note, String) -> Unit
) {
    val context = LocalContext.current
    val existing = note
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var content by rememberSaveable { mutableStateOf("") }
    val existingContent by produceState("", existing?.id) {
        value = existing?.id?.let { loadContent(it) }.orEmpty()
    }
    LaunchedEffect(existingContent, existing?.id) {
        content = existingContent
    }
    var scheduled by rememberSaveable { mutableStateOf(existing?.isScheduled ?: defaultScheduled) }
    var scheduledAt by rememberSaveable {
        mutableLongStateOf(
            existing?.scheduledAt ?: (System.currentTimeMillis() + 60L * 60L * 1000L)
        )
    }
    var scheduledZoneId by rememberSaveable {
        mutableStateOf(existing?.scheduledZoneId ?: ZoneId.systemDefault().id)
    }
    var datePickerOpen by remember { mutableStateOf(false) }
    var timePickerOpen by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }
    var repeatRule by rememberSaveable { mutableStateOf(existing?.repeatRule) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.new_note else R.string.edit_note)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(NoteJson.MAX_TITLE_LENGTH) },
                    label = { Text(stringResource(R.string.note_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it.take(NoteJson.MAX_CONTENT_LENGTH)
                        errorRes = null
                    },
                    label = { Text(stringResource(R.string.note_content)) },
                    minLines = 5,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.schedule_reminder))
                        Text(
                            formatDateTime(context, scheduledAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = scheduled,
                        onCheckedChange = { scheduled = it },
                        modifier = Modifier.semantics {
                            stateDescription = if (scheduled) {
                                context.getString(R.string.reminder_scheduled_state)
                            } else {
                                context.getString(R.string.reminder_not_scheduled_state)
                            }
                        }
                    )
                }
                if (scheduled) {
                    OutlinedButton(onClick = {
                        repeatRule = when (repeatRule) {
                            null -> "DAILY"
                            "DAILY" -> "WEEKLY:${java.time.DayOfWeek.from(java.time.Instant.ofEpochMilli(scheduledAt).atZone(ZoneId.systemDefault())).value}"
                            else -> null
                        }
                    }) {
                        Text(
                            if (repeatRule == null) stringResource(R.string.add_repeat)
                            else RepeatRule.description(repeatRule).ifBlank {
                                stringResource(R.string.cancel_repeat)
                            }
                        )
                    }
                }
                if (scheduled) {
                    OutlinedButton(
                        onClick = { datePickerOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.choose_date))
                    }
                    OutlinedButton(
                        onClick = { timePickerOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.choose_time))
                    }
                }
                errorRes?.let {
                    Text(
                        stringResource(it),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() && content.isBlank()) {
                    errorRes = R.string.required_content
                } else if (scheduled && scheduledAt <= System.currentTimeMillis()) {
                    errorRes = R.string.reminder_in_future
                } else {
                    val base = existing ?: Note(
                        title = "",
                        createdAt = 0,
                        updatedAt = 0
                    )
                    onSave(
                        base.copy(
                            title = title.trim(),
                            isScheduled = scheduled,
                            scheduledAt = if (scheduled) scheduledAt else null,
                            scheduledZoneId = scheduledZoneId,
                            repeatRule = repeatRule?.takeIf { scheduled }
                        ),
                        content
                    )
                }
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )

    if (datePickerOpen) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = scheduledAt)
        DatePickerDialog(
            onDismissRequest = { datePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { date ->
                        scheduledAt = ReminderTime.combineDateAndTime(
                            date,
                            scheduledAt,
                            scheduledZoneId
                        )
                    }
                    datePickerOpen = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerOpen = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) { DatePicker(state = dateState) }
    }

    if (timePickerOpen) {
        val localTime = Instant.ofEpochMilli(scheduledAt)
            .atZone(ReminderTime.zoneOrSystem(scheduledZoneId))
            .toLocalTime()
        val timeState = rememberTimePickerState(
            initialHour = localTime.hour,
            initialMinute = localTime.minute
        )
        AlertDialog(
            onDismissRequest = { timePickerOpen = false },
            title = { Text(stringResource(R.string.reminder_time)) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    scheduledAt = ReminderTime.withLocalTime(
                        scheduledAt,
                        timeState.hour,
                        timeState.minute,
                        scheduledZoneId
                    )
                    timePickerOpen = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { timePickerOpen = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun <T> SelectionDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    ChoiceRow(label, selected == value) { onSelect(value) }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

private fun formatDateTime(context: Context, timestamp: Long): String {
    val date = DateFormat.getMediumDateFormat(context).format(timestamp)
    val time = DateFormat.getTimeFormat(context).format(timestamp)
    return "$date · $time"
}

