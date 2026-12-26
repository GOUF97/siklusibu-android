package id.siklusibu.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.siklusibu.app.R
import id.siklusibu.app.data.CycleEntry
import id.siklusibu.app.data.DailyLog
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

internal enum class MainPage { HOME, CALENDAR, TRENDS, MORE }

@Composable
internal fun AppNavigationBar(selected: MainPage, onSelect: (MainPage) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = selected == MainPage.HOME,
            onClick = { onSelect(MainPage.HOME) },
            icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
        )
        NavigationBarItem(
            selected = selected == MainPage.CALENDAR,
            onClick = { onSelect(MainPage.CALENDAR) },
            icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_calendar)) },
        )
        NavigationBarItem(
            selected = selected == MainPage.TRENDS,
            onClick = { onSelect(MainPage.TRENDS) },
            icon = { Icon(Icons.AutoMirrored.Outlined.ShowChart, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_trends)) },
        )
        NavigationBarItem(
            selected = selected == MainPage.MORE,
            onClick = { onSelect(MainPage.MORE) },
            icon = { Icon(Icons.Outlined.MoreHoriz, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_more)) },
        )
    }
}

@Composable
internal fun HomePage(
    modifier: Modifier,
    entries: List<CycleEntry>,
    logs: List<DailyLog>,
    selectedDate: LocalDate,
    activePeriod: CycleEntry?,
    formatter: DateTimeFormatter,
    onPeriodAction: () -> Unit,
    onQuickLog: () -> Unit,
    onSaveQuick: (DailyLog) -> Unit,
    onOpenCalendar: () -> Unit,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.home_greeting), style = MaterialTheme.typography.bodyLarge)
        CycleStatusCard(activePeriod)
        val forecast = remember(entries) { id.siklusibu.app.domain.CycleForecastCalculator.calculate(entries) }
        Text(
            forecast.expectedNextStart?.let {
                stringResource(
                    R.string.next_period_estimate,
                    it.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID"))),
                )
            } ?: stringResource(R.string.next_period_not_enough_data),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onPeriodAction, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(if (activePeriod == null) R.string.start_period else R.string.finish_period))
        }
        OneTapActions(selectedDate, logs.firstOrNull { it.date == selectedDate.toString() }, onSaveQuick)
        OutlinedButton(onClick = onQuickLog, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.quick_log_title))
        }
        OutlinedButton(onClick = onOpenCalendar, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.open_calendar))
        }
        Text(stringResource(R.string.recent_records), style = MaterialTheme.typography.titleLarge)
        if (entries.isEmpty() && logs.isEmpty()) {
            Text(stringResource(R.string.empty_history), style = MaterialTheme.typography.bodyLarge)
        } else {
            entries.take(3).forEach { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(LocalDate.parse(entry.startDate).format(formatter), style = MaterialTheme.typography.titleMedium)
                        Text(
                            entry.endDate?.let { stringResource(R.string.period_finished, LocalDate.parse(it).format(formatter)) }
                                ?: stringResource(R.string.period_ongoing),
                        )
                    }
                }
            }
            logs.take(3).forEach { log ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(LocalDate.parse(log.date).format(formatter), style = MaterialTheme.typography.titleMedium)
                        val summary = listOfNotNull(
                            log.mood,
                            log.pain?.let { stringResource(R.string.pain_summary, it) },
                            log.energy?.let { stringResource(R.string.energy_summary, it) },
                        ).joinToString(" · ")
                        Text(summary.ifBlank { stringResource(R.string.symptom_log) }, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CalendarPage(
    modifier: Modifier,
    entries: List<CycleEntry>,
    logs: List<DailyLog>,
    month: YearMonth,
    selectedDate: LocalDate,
    activePeriod: CycleEntry?,
    canSaveDate: Boolean,
    invalidDateMessage: String,
    formatter: DateTimeFormatter,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPeriodAction: () -> Unit,
    onQuickLog: () -> Unit,
    onSaveQuick: (DailyLog) -> Unit,
    onOpenTrends: () -> Unit,
) {
    val currentLog = logs.firstOrNull { it.date == selectedDate.toString() }
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.nav_calendar), style = MaterialTheme.typography.headlineMedium)
        CycleCalendar(entries, logs, month, selectedDate, onDateSelected, onPreviousMonth, onNextMonth)
        Text(
            stringResource(R.string.selected_date, selectedDate.format(formatter)),
            style = MaterialTheme.typography.titleMedium,
        )
        Button(onClick = onPeriodAction, enabled = canSaveDate, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(if (activePeriod == null) R.string.start_period else R.string.finish_period))
        }
        if (!canSaveDate) Text(invalidDateMessage, style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = onQuickLog, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.quick_log_title))
        }
        OneTapActions(selectedDate, currentLog, onSaveQuick)
        if (currentLog != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.symptom_log), style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(
                            currentLog.mood,
                            currentLog.flow?.let { stringResource(R.string.flow_summary, it) },
                            currentLog.pain?.let { stringResource(R.string.pain_summary, it) },
                            currentLog.energy?.let { stringResource(R.string.energy_summary, it) },
                            currentLog.sleepHours?.let { stringResource(R.string.sleep_summary, it) },
                            currentLog.note,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        OutlinedButton(onClick = onOpenTrends, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.open_trends))
        }
    }
}

@Composable
internal fun TrendsPage(modifier: Modifier, entries: List<CycleEntry>, trendMonths: Int, onTrendMonths: (Int) -> Unit) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(stringResource(R.string.nav_trends), style = MaterialTheme.typography.headlineMedium)
        TrendsPanel(entries, trendMonths, onTrendMonths)
        RedFlagCard()
    }
}

@Composable
internal fun MorePage(
    modifier: Modifier,
    pregnancyMode: Boolean,
    remindersEnabled: Boolean,
    onPregnancyModeChange: (Boolean) -> Unit,
    onReminderChange: (Boolean) -> Unit,
    onExportText: () -> Unit,
    onExportPdf: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onDeleteAll: () -> Unit,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.nav_more), style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.display_mode_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !pregnancyMode,
                        onClick = { onPregnancyModeChange(false) },
                        label = { Text(stringResource(R.string.mode_cycle)) },
                    )
                    FilterChip(
                        selected = pregnancyMode,
                        onClick = { onPregnancyModeChange(true) },
                        label = { Text(stringResource(R.string.mode_pregnancy)) },
                    )
                }
                Text(
                    stringResource(if (pregnancyMode) R.string.mode_pregnancy_description else R.string.mode_cycle_description),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.reminder_schedule), style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = remindersEnabled, onCheckedChange = onReminderChange)
            }
        }
        Text(stringResource(R.string.doctor_summary_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.doctor_summary_description), style = MaterialTheme.typography.bodyLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onExportText, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Text(stringResource(R.string.export_text))
            }
            OutlinedButton(onClick = onExportPdf, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Text(stringResource(R.string.export_pdf))
            }
        }
        Text(stringResource(R.string.backup_title), style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBackup, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Text(stringResource(R.string.backup_create))
            }
            OutlinedButton(onClick = onRestore, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Text(stringResource(R.string.backup_restore))
            }
        }
        OutlinedButton(onClick = onDeleteAll, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.delete_all_data))
        }
        Text(stringResource(R.string.local_privacy_note), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun FlexModePages(
    modifier: Modifier,
    page: MainPage,
    hingeHeightPx: Int,
    entries: List<CycleEntry>,
    logs: List<DailyLog>,
    month: YearMonth,
    selectedDate: LocalDate,
    activePeriod: CycleEntry?,
    canSaveDate: Boolean,
    trendMonths: Int,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPeriodAction: () -> Unit,
    onQuickLog: () -> Unit,
    onSaveQuick: (DailyLog) -> Unit,
    onTrendMonths: (Int) -> Unit,
) {
    val hingeHeight = with(LocalDensity.current) { hingeHeightPx.toDp() }.coerceAtMost(72.dp)
    Column(modifier) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.flex_mode_title), style = MaterialTheme.typography.titleMedium)
            if (page == MainPage.TRENDS) TrendsPanel(entries, trendMonths, onTrendMonths)
            else CycleCalendar(entries, logs, month, selectedDate, onDateSelected, onPreviousMonth, onNextMonth)
        }
        Spacer(Modifier.height(hingeHeight))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CycleStatusCard(activePeriod)
            Text(stringResource(R.string.selected_date, selectedDate.toString()))
            Button(onClick = onPeriodAction, enabled = canSaveDate, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(if (activePeriod == null) R.string.start_period else R.string.finish_period))
            }
            OutlinedButton(onClick = onQuickLog, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.quick_log_title))
            }
            OneTapActions(selectedDate, logs.firstOrNull { it.date == selectedDate.toString() }, onSaveQuick)
        }
    }
}

@Composable
private fun CycleStatusCard(activePeriod: CycleEntry?) {
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID")) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.cycle_status), style = MaterialTheme.typography.titleMedium)
            if (activePeriod != null) {
                val day = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(activePeriod.startDate), LocalDate.now()).toInt() + 1
                Text(stringResource(R.string.period_day, day), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.period_started, LocalDate.parse(activePeriod.startDate).format(formatter)))
            } else Text(stringResource(R.string.no_active_period), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun CycleCalendar(
    entries: List<CycleEntry>,
    logs: List<DailyLog>,
    month: YearMonth,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID")) }
    val weekdays = stringArrayResource(R.array.week_days_short)
    val spans = remember(entries) {
        entries.mapNotNull { entry ->
            runCatching { LocalDate.parse(entry.startDate) to (entry.endDate?.let(LocalDate::parse) ?: LocalDate.now()) }.getOrNull()
        }
    }
    val loggedDates = remember(logs) { logs.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.toSet() }
    val leadingBlanks = month.atDay(1).dayOfWeek.value - 1
    val cells: List<Int?> = List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { it } +
        List(42 - leadingBlanks - month.lengthOfMonth()) { null }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onPreviousMonth, modifier = Modifier.size(48.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text("‹", style = MaterialTheme.typography.headlineSmall)
                }
                Text(month.atDay(1).format(monthFormatter), style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = onNextMonth, modifier = Modifier.size(48.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text("›", style = MaterialTheme.typography.headlineSmall)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach { weekday -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(weekday) } }
            }
            LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth().height(312.dp), userScrollEnabled = false) {
                items(cells) { day ->
                    if (day == null) Box(Modifier.size(48.dp)) else {
                        val date = month.atDay(day)
                        val period = spans.any { (start, end) -> !date.isBefore(start) && !date.isAfter(end) }
                        val logged = date in loggedDates
                        val selected = date == selectedDate
                        val desc = stringResource(if (period) R.string.calendar_day_period else R.string.calendar_day, day)
                        Box(
                            Modifier.padding(2.dp).size(48.dp).clip(CircleShape)
                                .background(when {
                                    selected -> MaterialTheme.colorScheme.primary
                                    period -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                })
                                .clickable { onDateSelected(date) }
                                .semantics { contentDescription = desc },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(day.toString(), color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                if (logged) Box(Modifier.size(4.dp).clip(CircleShape).background(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                }
            }
            Text(stringResource(R.string.calendar_legend_period), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
