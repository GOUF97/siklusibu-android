package id.siklusibu.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.room.withTransaction
import id.siklusibu.app.R
import id.siklusibu.app.backup.EncryptedBackup
import id.siklusibu.app.backup.ReportExporter
import id.siklusibu.app.backup.SiklusBackup
import id.siklusibu.app.data.AppDatabase
import id.siklusibu.app.data.CycleEntry
import id.siklusibu.app.data.DailyLog
import id.siklusibu.app.data.DoctorSummary
import id.siklusibu.app.reminders.LocalReminderScheduler
import id.siklusibu.app.widget.CycleCoverWidgetProvider
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SiklusIbuHome(
    database: AppDatabase,
    isFlexMode: Boolean = false,
    hingeHeightPx: Int = 0,
    onAllDataDeleted: () -> Unit,
) {
    val cycleDao = database.cycleDao()
    val dailyDao = database.dailyLogDao()
    val entries by cycleDao.observeEntries().collectAsState(initial = emptyList())
    val logs by dailyDao.observeAll().collectAsState(initial = emptyList())
    val activePeriod = entries.firstOrNull { it.endDate == null }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID")) }
    var page by rememberSaveable { mutableStateOf(MainPage.HOME) }
    var selectedDateText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var monthText by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var trendMonths by rememberSaveable { mutableStateOf(6) }
    var showQuickLog by remember { mutableStateOf(false) }
    var backupMode by remember { mutableStateOf<String?>(null) }
    var backupPassword by remember { mutableStateOf("") }
    var pendingRestore by remember { mutableStateOf<SiklusBackup?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val modePrefs = remember(context) {
        context.getSharedPreferences("local_display_preferences", android.content.Context.MODE_PRIVATE)
    }
    var pregnancyMode by rememberSaveable { mutableStateOf(modePrefs.getBoolean("pregnancy_mode", false)) }
    var remindersEnabled by rememberSaveable { mutableStateOf(LocalReminderScheduler.isEnabled(context)) }

    val selectedDate = runCatching { LocalDate.parse(selectedDateText) }.getOrDefault(LocalDate.now())
    val month = runCatching { YearMonth.parse(monthText) }.getOrDefault(YearMonth.now())
    val today = LocalDate.now()
    val canSaveDate = if (activePeriod == null) !selectedDate.isAfter(today) else
        !selectedDate.isBefore(LocalDate.parse(activePeriod.startDate)) && !selectedDate.isAfter(today)
    val invalidDateMessage = stringResource(
        if (activePeriod == null) R.string.invalid_start_date else R.string.invalid_finish_date,
    )
    val reportText = remember(entries, logs) { DoctorSummary.create(entries, logs) }
    val textFileName = stringResource(R.string.report_text_filename)
    val pdfFileName = stringResource(R.string.report_pdf_filename)
    val backupFileName = stringResource(R.string.backup_filename)
    val reportSavedMessage = stringResource(R.string.report_saved)
    val backupSavedMessage = stringResource(R.string.backup_saved)
    val restoreLoadedMessage = stringResource(R.string.restore_loaded)
    val fileErrorMessage = stringResource(R.string.file_operation_error)
    val backupPassError = stringResource(R.string.backup_password_error)
    val reminderPermissionError = stringResource(R.string.reminder_permission_error)
    val startSavedMessage = stringResource(R.string.period_start_saved)
    val finishSavedMessage = stringResource(R.string.period_finish_saved)
    val logSavedMessage = stringResource(R.string.log_saved)
    val restoreSuccessMessage = stringResource(R.string.restore_success)

    val reminderPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            LocalReminderScheduler.setEnabled(context, true)
            remindersEnabled = true
        } else scope.launch { snackbar.showSnackbar(reminderPermissionError) }
    }
    val textExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) scope.launch {
            runCatching { withContext(Dispatchers.IO) { ReportExporter.writeText(context, uri, reportText) } }
                .onSuccess { snackbar.showSnackbar(reportSavedMessage) }
                .onFailure { snackbar.showSnackbar(fileErrorMessage) }
        }
    }
    val pdfExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) scope.launch {
            runCatching { withContext(Dispatchers.IO) { ReportExporter.writePdf(context, uri, reportText) } }
                .onSuccess { snackbar.showSnackbar(reportSavedMessage) }
                .onFailure { snackbar.showSnackbar(fileErrorMessage) }
        }
    }
    val backupExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch {
            val password = backupPassword
            backupPassword = ""
            runCatching {
                val snapshot = withContext(Dispatchers.IO) { SiklusBackup(cycleDao.getAll(), dailyDao.getAll()) }
                val encrypted = withContext(Dispatchers.Default) { EncryptedBackup.encrypt(snapshot, password) }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "w")?.use { it.write(encrypted) }
                        ?: error("File tidak tersedia")
                }
            }.onSuccess { snackbar.showSnackbar(backupSavedMessage) }
                .onFailure { snackbar.showSnackbar(if (password.length < 8) backupPassError else fileErrorMessage) }
        } else backupPassword = ""
    }
    val backupImport = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val password = backupPassword
            backupPassword = ""
            runCatching {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("File tidak tersedia")
                }
                withContext(Dispatchers.Default) { EncryptedBackup.decrypt(bytes, password) }
            }.onSuccess {
                pendingRestore = it
                snackbar.showSnackbar(restoreLoadedMessage)
            }.onFailure { snackbar.showSnackbar(fileErrorMessage) }
        } else backupPassword = ""
    }

    val savePeriod: () -> Unit = {
        scope.launch {
            if (activePeriod == null) {
                cycleDao.save(CycleEntry(startDate = selectedDate.toString()))
                snackbar.showSnackbar(startSavedMessage)
            } else {
                cycleDao.finishPeriod(activePeriod.id, selectedDate.toString())
                snackbar.showSnackbar(finishSavedMessage)
            }
            CycleCoverWidgetProvider.refresh(context)
        }
    }
    val saveQuick: (DailyLog) -> Unit = { quick ->
        scope.launch {
            dailyDao.save(quick)
            snackbar.showSnackbar(logSavedMessage)
        }
    }
    val previousMonth = {
        val previous = month.minusMonths(1)
        monthText = previous.toString()
        selectedDateText = previous.atDay(1).toString()
    }
    val nextMonth = {
        val next = month.plusMonths(1)
        monthText = next.toString()
        selectedDateText = next.atDay(1).toString()
    }
    val changeReminder: (Boolean) -> Unit = { enable ->
        if (!enable) {
            LocalReminderScheduler.setEnabled(context, false)
            remindersEnabled = false
        } else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            reminderPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            LocalReminderScheduler.setEnabled(context, true)
            remindersEnabled = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!isFlexMode) AppNavigationBar(selected = page, onSelect = { page = it })
        },
    ) { insets ->
        if (isFlexMode) {
            FlexModePages(
                modifier = Modifier.fillMaxSize().padding(insets),
                page = page,
                hingeHeightPx = hingeHeightPx,
                entries = entries,
                logs = logs,
                month = month,
                selectedDate = selectedDate,
                activePeriod = activePeriod,
                canSaveDate = canSaveDate,
                trendMonths = trendMonths,
                onPreviousMonth = previousMonth,
                onNextMonth = nextMonth,
                onDateSelected = { selectedDateText = it.toString() },
                onPeriodAction = savePeriod,
                onQuickLog = { showQuickLog = true },
                onSaveQuick = saveQuick,
                onTrendMonths = { trendMonths = it },
            )
        } else {
            when (page) {
                MainPage.HOME -> HomePage(
                    modifier = Modifier.fillMaxSize().padding(insets),
                    entries = entries,
                    logs = logs,
                    selectedDate = selectedDate,
                    activePeriod = activePeriod,
                    formatter = formatter,
                    onPeriodAction = savePeriod,
                    onQuickLog = { showQuickLog = true },
                    onSaveQuick = saveQuick,
                    onOpenCalendar = { page = MainPage.CALENDAR },
                )
                MainPage.CALENDAR -> CalendarPage(
                    modifier = Modifier.fillMaxSize().padding(insets),
                    entries = entries,
                    logs = logs,
                    month = month,
                    selectedDate = selectedDate,
                    activePeriod = activePeriod,
                    canSaveDate = canSaveDate,
                    invalidDateMessage = invalidDateMessage,
                    formatter = formatter,
                    onDateSelected = { selectedDateText = it.toString() },
                    onPreviousMonth = previousMonth,
                    onNextMonth = nextMonth,
                    onPeriodAction = savePeriod,
                    onQuickLog = { showQuickLog = true },
                    onSaveQuick = saveQuick,
                    onOpenTrends = { page = MainPage.TRENDS },
                )
                MainPage.TRENDS -> TrendsPage(
                    modifier = Modifier.fillMaxSize().padding(insets),
                    entries = entries,
                    trendMonths = trendMonths,
                    onTrendMonths = { trendMonths = it },
                )
                MainPage.MORE -> MorePage(
                    modifier = Modifier.fillMaxSize().padding(insets),
                    pregnancyMode = pregnancyMode,
                    remindersEnabled = remindersEnabled,
                    onPregnancyModeChange = { enabled ->
                        pregnancyMode = enabled
                        modePrefs.edit().putBoolean("pregnancy_mode", enabled).apply()
                    },
                    onReminderChange = changeReminder,
                    onExportText = { textExport.launch(textFileName) },
                    onExportPdf = { pdfExport.launch(pdfFileName) },
                    onBackup = { backupMode = "backup" },
                    onRestore = { backupMode = "restore" },
                    onDeleteAll = { showDeleteConfirm = true },
                )
            }
        }
    }

    if (showQuickLog) {
        QuickLogDialog(
            date = selectedDate,
            current = logs.firstOrNull { it.date == selectedDate.toString() },
            onDismiss = { showQuickLog = false },
            onSave = { log ->
                saveQuick(log)
                showQuickLog = false
            },
        )
    }
    backupMode?.let { mode ->
        PassphraseDialog(
            title = stringResource(if (mode == "backup") R.string.backup_create else R.string.backup_restore),
            confirmLabel = stringResource(R.string.continue_label),
            onDismiss = { backupMode = null },
            onConfirm = { password ->
                backupPassword = password
                backupMode = null
                if (mode == "backup") backupExport.launch(backupFileName) else backupImport.launch(arrayOf("*/*"))
            },
        )
    }
    pendingRestore?.let { snapshot ->
        RestoreConfirmDialog(
            onDismiss = { pendingRestore = null },
            onConfirm = {
                scope.launch {
                    runCatching {
                        database.withTransaction {
                            cycleDao.deleteAll()
                            dailyDao.deleteAll()
                            cycleDao.restore(snapshot.cycles)
                            dailyDao.restore(snapshot.dailyLogs)
                        }
                    }.onSuccess {
                        CycleCoverWidgetProvider.refresh(context)
                        snackbar.showSnackbar(restoreSuccessMessage)
                    }.onFailure { snackbar.showSnackbar(fileErrorMessage) }
                    pendingRestore = null
                }
            },
        )
    }
    if (showDeleteConfirm) {
        DeleteAllDialog(
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                scope.launch {
                    runCatching {
                        database.withTransaction {
                            cycleDao.deleteAll()
                            dailyDao.deleteAll()
                        }
                    }.onSuccess {
                        showDeleteConfirm = false
                        CycleCoverWidgetProvider.refresh(context)
                        onAllDataDeleted()
                    }.onFailure { snackbar.showSnackbar(fileErrorMessage) }
                }
            },
        )
    }
}
