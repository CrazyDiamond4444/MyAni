package com.example.myani.ui.items

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apollographql.apollo.ApolloClient
import com.example.myani.helper.formatNumberToK
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.theme.appColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal data class DetailActions(
    val id: Int,
    val type: String,
    val siteUrl: String?,
    val favourites: Int?,
    val favourite: Boolean,
    val blocked: Boolean = false
)

/** Background, insets and top bar shared by every detail page. */
@Composable
internal fun PageFrame(
    label: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                label, Modifier.weight(1f).padding(start = 4.dp),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            actions()
        }
        content()
    }
}

@Composable
internal fun DetailScaffold(
    label: String,
    actions: DetailActions?,
    client: ApolloClient,
    onBack: () -> Unit,
    failed: Boolean,
    onRetry: () -> Unit,
    content: @Composable () -> Unit
) {
    PageFrame(label, onBack, { if (actions != null) DetailButtons(actions, client) }) {
        if (actions == null) {
            PageAction(loading = !failed, failed = failed, onLoad = onRetry, modifier = Modifier.fillMaxSize())
        } else {
            content()
        }
    }
}

@Composable
private fun DetailButtons(actions: DetailActions, client: ApolloClient) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var favourite by rememberSaveable(actions.id, actions.favourite) { mutableStateOf(actions.favourite) }
    var busy by remember { mutableStateOf(false) }
    val delta = when {
        favourite == actions.favourite -> 0
        favourite -> 1
        else -> -1
    }
    Row(
        Modifier.heightIn(min = 48.dp).clip(CircleShape)
            .clickable(enabled = !busy && !actions.blocked, role = Role.Button) {
                busy = true
                scope.launch {
                    try {
                        if (toggleAnimeFavorite(client, actions.id, actions.type)) {
                            favourite = !favourite
                        } else {
                            Toast.makeText(context, "Couldn’t update favourites. Check your sign-in.", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        Toast.makeText(context, "Couldn’t update favourites. Try again.", Toast.LENGTH_SHORT).show()
                    } finally {
                        busy = false
                    }
                }
            }.padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(21.dp), strokeWidth = 2.dp)
        } else {
            Icon(
                if (favourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                if (favourite) "Remove from favourites" else "Add to favourites",
                tint = if (favourite) MaterialTheme.appColors.favorite else MaterialTheme.colorScheme.onBackground
            )
        }
        actions.favourites?.let {
            Text(formatNumberToK((it + delta).coerceAtLeast(0)), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground)
        }
    }
    val url = actions.siteUrl.usable() ?: "https://anilist.co/${actions.type.lowercase()}/${actions.id}"
    IconButton(onClick = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        context.startActivity(Intent.createChooser(intent, "Share link"))
    }) {
        Icon(Icons.Filled.Share, "Share", tint = MaterialTheme.colorScheme.onBackground)
    }
}
