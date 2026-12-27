package com.example.myani.ui.items

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apollographql.apollo.api.Optional
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaListEntry
import com.example.type.FuzzyDateInput
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Start date, finish date and notes, shared by the three list editors. */
@Composable
internal fun EntryDatesAndNotes(
    entry: MediaListEntry?,
    onStartedAt: (DateNullable) -> Unit,
    onCompletedAt: (DateNullable) -> Unit,
    onNotes: (String) -> Unit
) {
    Column {
        DateRow("Start date", Icons.Default.DateRange, entry?.startedAt, onStartedAt)
        DateRow("Finish date", Icons.Default.EventAvailable, entry?.completedAt, onCompletedAt)
        NotesRow(entry?.notes.orEmpty(), onNotes)
    }
}

@Composable
private fun DateRow(label: String, icon: ImageVector, date: DateNullable?, onChange: (DateNullable) -> Unit) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val shown = date.label()
    EditorRow(label, shown ?: "Not set", icon, onClick = { picking = true }) {
        if (shown != null) IconButton(onClick = { onChange(DateNullable(null, null, null)) }) {
            Icon(Icons.Default.Close, "Clear ${label.lowercase()}")
        }
    }
    if (picking) DateDialog(date, onDismiss = { picking = false }) {
        onChange(DateNullable(it.dayOfMonth, it.monthValue, it.year))
        picking = false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(date: DateNullable?, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    // The picker works in UTC.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = date.toPickerDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let {
                        onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) { DatePicker(state) }
}

@Composable
private fun NotesRow(notes: String, onChange: (String) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    EditorRow("Notes", notes.ifBlank { "None" }, Icons.AutoMirrored.Filled.Notes, onClick = { editing = true })
    if (editing) {
        var text by rememberSaveable { mutableStateOf(notes) }
        val focus = remember { FocusRequester() }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Notes") },
            text = {
                LaunchedEffect(Unit) { focus.requestFocus() }
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus), minLines = 3, maxLines = 8
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onChange(text)
                    editing = false
                }) { Text("Done") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EditorRow(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        trailing()
    }
}

/** AniList allows dates without a day or a month. */
internal fun DateNullable?.label(): String? {
    val year = this?.year ?: return null
    if (month == null) return year.toString()
    return try {
        if (day == null) YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("MMM yyyy"))
        else LocalDate.of(year, month, day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    } catch (_: DateTimeException) {
        listOfNotNull(year, month, day).joinToString("-")
    }
}

/** Where the picker opens: the date with any missing part filled in, or today. */
private fun DateNullable?.toPickerDate(): LocalDate {
    val year = this?.year?.takeIf { it in DatePickerDefaults.YearRange } ?: return LocalDate.now()
    return try {
        LocalDate.of(year, month ?: 1, day ?: 1)
    } catch (_: DateTimeException) {
        LocalDate.now()
    }
}

/**
 * A date to save. Without one, explicit nulls clear the date AniList has [saved]. If it has none
 * either the field is left out, so AniList can still fill it in itself.
 */
internal fun dateToSave(date: DateNullable?, saved: DateNullable?): Optional<FuzzyDateInput?> {
    val none = DateNullable(null, null, null)
    if ((date ?: none) == none && (saved ?: none) == none) return Optional.absent()
    return Optional.present(
        FuzzyDateInput(
            year = Optional.present(date?.year),
            month = Optional.present(date?.month),
            day = Optional.present(date?.day)
        )
    )
}
