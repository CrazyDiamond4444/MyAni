package com.example.myani.ui.adult

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myani.data.user.datastore.AdultAccess
import com.example.myani.data.user.datastore.isAdult
import com.example.myani.ui.items.PageFrame
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Whether 18+ titles may be shown, for every screen that shows titles. */
data class AdultContent(
    val access: AdultAccess = AdultAccess.LOGGED_OUT,
    val onAgeChecked: (isAdult: Boolean) -> Unit = {}
) {
    val allowed get() = access == AdultAccess.ALLOWED

    /** Whether to offer switches for 18+ titles at all. */
    val offered get() = allowed || access == AdultAccess.AGE_UNKNOWN
}

val LocalAdultContent = compositionLocalOf { AdultContent() }

/** Returns a function that runs what it's given, after asking for a date of birth if that wasn't done yet. */
@Composable
internal fun rememberAgeCheck(): (() -> Unit) -> Unit {
    val adult = LocalAdultContent.current
    val context = LocalContext.current
    var waiting by remember { mutableStateOf<(() -> Unit)?>(null) }
    var confirmed by remember { mutableStateOf<(() -> Unit)?>(null) }
    // Only once the answer is stored: until then 18+ is still off, and would be switched back.
    LaunchedEffect(adult.allowed, confirmed) {
        if (adult.allowed) confirmed?.let { action ->
            confirmed = null
            action()
        }
    }
    waiting?.let { action ->
        BirthDateDialog(onClose = { waiting = null }) { birth ->
            waiting = null
            val passed = isAdult(birth, LocalDate.now())
            adult.onAgeChecked(passed)
            if (passed) confirmed = action
            else Toast.makeText(context, "18+ titles stay hidden.", Toast.LENGTH_LONG).show()
        }
    }
    return { action ->
        when {
            adult.allowed -> action()
            adult.offered -> waiting = action
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDateDialog(onClose: () -> Unit, onDate: (LocalDate) -> Unit) {
    val today = remember { LocalDate.now() }
    val state = rememberDatePickerState(
        yearRange = 1900..today.year,
        initialDisplayMode = DisplayMode.Input,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = !utcTimeMillis.toDate().isAfter(today)
        }
    )
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onDate(it.toDate()) } },
                enabled = state.selectedDateMillis != null
            ) { Text("Continue") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            DatePicker(
                state,
                title = {
                    Text(
                        "This decides which titles MyAni can show you. The date isn’t saved or sent anywhere.",
                        Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                headline = {
                    Text(
                        "Your date of birth", Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            )
        }
    }
}

private fun Long.toDate(): LocalDate = LocalDate.ofEpochDay(TimeUnit.MILLISECONDS.toDays(this))

/** In place of the page of an 18+ title, which a link can open whatever the lists leave out. */
@Composable
internal fun AdultTitleNotice(onBack: () -> Unit) {
    val checkAge = rememberAgeCheck()
    val access = LocalAdultContent.current.access
    PageFrame("", onBack) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "This title is 18+", color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                when (access) {
                    AdultAccess.LOGGED_OUT -> "To see it, log in with an AniList account that allows 18+ content."
                    AdultAccess.OFF_ON_ANILIST ->
                        "To see it, turn on 18+ content in your settings on AniList, then restart MyAni."
                    AdultAccess.TOO_YOUNG -> "It isn’t available to you."
                    AdultAccess.AGE_UNKNOWN, AdultAccess.ALLOWED -> "Enter your date of birth to continue."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center
            )
            if (access == AdultAccess.AGE_UNKNOWN) Button(onClick = { checkAge {} }) { Text("Continue") }
        }
    }
}
