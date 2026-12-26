package id.siklusibu.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.siklusibu.app.R
import id.siklusibu.app.data.CycleEntry
import id.siklusibu.app.data.DailyLog
import id.siklusibu.app.domain.CycleTrendCalculator
import id.siklusibu.app.domain.CycleForecastCalculator
import java.time.LocalDate
import java.util.Locale

@Composable
fun QuickLogDialog(date: LocalDate, current: DailyLog?, onDismiss: () -> Unit, onSave: (DailyLog) -> Unit) {
    var flow by remember(date) { mutableFloatStateOf((current?.flow ?: 0).toFloat()) }
    var pain by remember(date) { mutableFloatStateOf((current?.pain ?: 0).toFloat()) }
    var energy by remember(date) { mutableFloatStateOf((current?.energy ?: 0).toFloat()) }
    var mood by remember(date) { mutableStateOf(current?.mood.orEmpty()) }
    var sleep by remember(date) { mutableStateOf(current?.sleepHours?.toString().orEmpty()) }
    var note by remember(date) { mutableStateOf(current?.note.orEmpty()) }
    val moods = stringArrayResource(R.array.mood_options)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_log_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.quick_log_for_date, date.toString()))
                RatingInput(stringResource(R.string.flow_label), flow) { flow = it }
                RatingInput(stringResource(R.string.pain_label), pain) { pain = it }
                RatingInput(stringResource(R.string.energy_label), energy) { energy = it }
                Text(stringResource(R.string.mood_label), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    moods.take(3).forEach { option ->
                        FilterChip(selected = mood == option, onClick = { mood = option }, label = { Text(option) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    moods.drop(3).forEach { option ->
                        FilterChip(selected = mood == option, onClick = { mood = option }, label = { Text(option) })
                    }
                }
                OutlinedTextField(
                    value = sleep,
                    onValueChange = { sleep = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(4) },
                    label = { Text(stringResource(R.string.sleep_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(400) },
                    label = { Text(stringResource(R.string.note_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    DailyLog(
                        id = current?.id ?: 0,
                        date = date.toString(),
                        flow = flow.toInt().takeIf { it > 0 },
                        pain = pain.toInt().takeIf { it > 0 },
                        mood = mood.takeIf(String::isNotBlank),
                        energy = energy.toInt().takeIf { it > 0 },
                        sleepHours = sleep.replace(',', '.').toFloatOrNull()?.coerceIn(0f, 24f),
                        note = note.trim().takeIf(String::isNotEmpty),
                    ),
                )
            }) { Text(stringResource(R.string.save_log)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun RatingInput(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Text(stringResource(R.string.rating_value, label, value.toInt()), style = MaterialTheme.typography.bodyLarge)
        Slider(value = value, onValueChange = onChange, valueRange = 0f..5f, steps = 4)
    }
}

@Composable
fun TrendsPanel(entries: List<CycleEntry>, months: Int, onMonthsChange: (Int) -> Unit) {
    val trend = remember(entries, months) { CycleTrendCalculator.calculate(entries, months) }
    val forecast = remember(entries) { CycleForecastCalculator.calculate(entries) }
    val dateFormatter = remember { java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID")) }
    val locale = Locale("id", "ID")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.trends_title), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 6).forEach { option ->
                    FilterChip(
                        selected = months == option,
                        onClick = { onMonthsChange(option) },
                        label = { Text(stringResource(R.string.month_count, option)) },
                    )
                }
            }
            Text(
                trend.averageCycleDays?.let { String.format(locale, "%.1f hari", it) }
                    ?: stringResource(R.string.not_enough_cycle_data),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(stringResource(R.string.average_cycle_label), style = MaterialTheme.typography.bodyLarge)
            Text(
                forecast.expectedNextStart?.let { stringResource(R.string.next_period_estimate, it.format(dateFormatter)) }
                    ?: stringResource(R.string.next_period_not_enough_data),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (trend.shortestCycleDays != null && trend.longestCycleDays != null) {
                Text(stringResource(R.string.cycle_range, trend.shortestCycleDays, trend.longestCycleDays))
            }
            trend.averagePeriodDays?.let {
                Text(stringResource(R.string.average_period, String.format(locale, "%.1f", it)))
            }
            Text(stringResource(R.string.trend_disclaimer), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PassphraseDialog(
    title: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.backup_password_hint))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.take(128) },
                    label = { Text(stringResource(R.string.backup_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password) }, enabled = password.length >= 8) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun RestoreConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.restore_title)) },
        text = { Text(stringResource(R.string.restore_replace_warning)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.restore_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun DeleteAllDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_all_title)) },
        text = { Text(stringResource(R.string.delete_all_warning)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete_all_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun OneTapActions(date: java.time.LocalDate, existing: DailyLog?, onSave: (DailyLog) -> Unit) {
    val neutralMood = stringArrayResource(R.array.mood_options)[2]
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.quick_one_tap_title), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                stringResource(R.string.quick_pain) to (existing?.copy(date = date.toString(), pain = 2) ?: DailyLog(date = date.toString(), pain = 2)),
                stringResource(R.string.quick_low_energy) to (existing?.copy(date = date.toString(), energy = 2) ?: DailyLog(date = date.toString(), energy = 2)),
            ).forEach { (label, log) ->
                FilterChip(selected = false, onClick = { onSave(log) }, label = { Text(label) })
            }
        }
        FilterChip(
            selected = false,
            onClick = { onSave(existing?.copy(date = date.toString(), mood = neutralMood) ?: DailyLog(date = date.toString(), mood = neutralMood)) },
            label = { Text(stringResource(R.string.quick_neutral_mood)) },
        )
    }
}

@Composable
fun RedFlagCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.red_flag_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.red_flag_body), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
