package com.example.myani.ui.items

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Counts down until AniList accepts requests again; shows nothing when not rate limited. */
@Composable
fun RateLimitBanner(blockedUntilMillis: Long, modifier: Modifier = Modifier) {
    var secondsLeft by remember { mutableLongStateOf(0L) }
    LaunchedEffect(blockedUntilMillis) {
        while (true) {
            val millisLeft = blockedUntilMillis - System.currentTimeMillis()
            if (millisLeft <= 0) break
            secondsLeft = (millisLeft + 999) / 1000
            delay(millisLeft - (secondsLeft - 1) * 1000)
        }
        secondsLeft = 0
    }
    AnimatedVisibility(secondsLeft > 0, modifier, enter = fadeIn(), exit = fadeOut()) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            shadowElevation = 6.dp
        ) {
            Text(
                if (secondsLeft > 0) "AniList’s request limit was reached. Try again in ${secondsLeft}s."
                else "You can try again now.",
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
