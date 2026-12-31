package com.mindnote.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindnote.app.data.LanguageMode
import com.mindnote.app.data.Note
import com.mindnote.app.reminder.ReminderReceiver
import com.mindnote.app.ui.MindNoteViewModel
import com.mindnote.app.ui.theme.MindNoteTheme
import com.mindnote.app.ui.screens.MindNoteApp
import com.mindnote.app.MindNoteApplication

class MainActivity : AppCompatActivity() {
    private var pendingImportUri by mutableStateOf<Uri?>(null)
    private var requestedNoteId by mutableStateOf<Long?>(null)
    private var permissionRevision by mutableStateOf(0)
    private var pendingImageUri by mutableStateOf<Uri?>(null)
    private var pendingImageLineId by mutableStateOf<Long?>(null)
    private lateinit var noteViewModel: MindNoteViewModel

    private val importLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { pendingImportUri = it }
        }

    private val exportLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/x-mindnote")) { uri ->
            uri?.let { noteViewModel.exportNotes(this, it) }
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            permissionRevision++
        }

    private val imageLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            pendingImageUri = uri
            if (uri == null) pendingImageLineId = null
        }

    private val folderLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                (application as MindNoteApplication).preferences.backupFolderUri = uri.toString()
            }
        }

    private val exactAlarmLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            permissionRevision++
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        processIntent(intent)
        applySavedLanguage()
        setContent {
            val app = application as MindNoteApplication
            val factory = MindNoteViewModel.Companion.Factory(app)
            noteViewModel = viewModel(factory = factory)
            val theme by noteViewModel.themeMode.collectAsStateWithLifecycle()
            MindNoteTheme(themeMode = theme) {
                MindNoteApp(
                    viewModel = noteViewModel,
                    pendingImportUri = pendingImportUri,
                    requestedNoteId = requestedNoteId,
                    onConsumeImport = { pendingImportUri = null },
                    onConsumeRequestedNote = { requestedNoteId = null },
                    onImport = { importLauncher.launch(arrayOf("application/json", "application/x-mindnote", "application/zip", "text/plain")) },
                    onExport = { exportLauncher.launch("mindnote-${System.currentTimeMillis()}.mindnote") },
                    onLanguageSelected = ::changeLanguage,
                    onShareApp = ::shareApp,
                    onOpenUrl = ::openUrl,
                    onContact = ::contactDeveloper,
                    onRequestNotifications = ::requestNotificationPermission,
                    onRequestExactAlarms = ::requestExactAlarmPermission,
                    onOpenBatterySettings = ::openBatterySettings,
                    pendingImageUri = pendingImageUri,
                    pendingImageLineId = pendingImageLineId,
                    onConsumeImage = {
                        pendingImageUri = null
                        pendingImageLineId = null
                    },
                    onPickImage = ::pickImage,
                    onChooseBackupFolder = { folderLauncher.launch(null) },
                    backupFolderUri = (application as MindNoteApplication).preferences.backupFolderUri,
                    lastBackupTime = (application as MindNoteApplication).preferences.lastBackupTime,
                    lastBackupResult = (application as MindNoteApplication).preferences.lastBackupResult,
                    onAuthenticate = ::authenticate,
                    permissionRevision = permissionRevision
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processIntent(intent)
    }

    private fun processIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW && intent.data != null) {
            pendingImportUri = intent.data
        }
        intent.getLongExtra(ReminderReceiver.EXTRA_NOTE_ID, -1L)
            .takeIf { it > 0 }
            ?.let { requestedNoteId = it }
    }

    private fun applySavedLanguage() {
        val mode = (application as MindNoteApplication).preferences.languageMode
        AppCompatDelegate.setApplicationLocales(
            if (mode.tag == null) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(mode.tag)
        )
    }

    private fun changeLanguage(mode: LanguageMode) {
        noteViewModel.setLanguage(mode)
        AppCompatDelegate.setApplicationLocales(
            if (mode.tag == null) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(mode.tag)
        )
        recreate()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            exactAlarmLauncher.launch(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    "package:$packageName".toUri()
                )
            )
        }
    }

    private fun pickImage(lineId: Long) {
        pendingImageLineId = lineId
        imageLauncher.launch(arrayOf("image/*"))
    }

    private fun authenticate(note: Note, onSuccess: () -> Unit) {
        if (!note.isLocked) {
            onSuccess()
            return
        }
        val authenticators =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val manager = BiometricManager.from(this)
        if (
            manager.canAuthenticate(authenticators) !=
                BiometricManager.BIOMETRIC_SUCCESS
        ) {
            noteViewModel.showLockUnavailable()
            return
        }
        BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    onSuccess()
                }
            }
        ).authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.unlock_note))
                .setAllowedAuthenticators(authenticators)
                .build()
        )
    }

    private fun openBatterySettings() {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }

    private fun shareApp() {
        val text = getString(R.string.share_app_text)
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                getString(R.string.share_app)
            )
        )
    }

    private fun contactDeveloper() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.developer_email)))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_subject))
        }
        startActivity(
            Intent.createChooser(intent, getString(R.string.contact_developers))
        )
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
