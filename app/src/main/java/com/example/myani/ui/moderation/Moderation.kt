package com.example.myani.ui.moderation

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.myani.R
import com.example.myani.data.response.Comment
import com.example.myani.data.response.User
import com.example.myani.data.user.datastore.BlockedUser
import com.example.myani.data.user.datastore.BlockedUsersRepository
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.items.usable
import com.example.myani.utils.ANILIST_URL
import com.example.myani.utils.ContextUtils.showToast
import android.content.ActivityNotFoundException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/** Who is blocked, for every screen that shows what other people wrote. */
data class Moderation(
    /** Null when logged out. You can't report or block yourself. */
    val viewerId: Int? = null,
    val blocked: List<BlockedUser> = emptyList(),
    val onBlock: (BlockedUser) -> Unit = {},
    val onUnblock: (Int) -> Unit = {}
) {
    private val ids = blocked.mapTo(HashSet()) { it.id }

    fun hides(userId: Int?): Boolean = userId != null && userId != viewerId && userId in ids
}

val LocalModeration = compositionLocalOf { Moderation() }

@Composable
fun ProvideModeration(viewerId: Int?, content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val people = remember { BlockedUsersRepository(context.dataStore) }
    val blocked by people.blocked.collectAsStateWithLifecycle(emptyList())
    val moderation = remember(viewerId, blocked) {
        Moderation(
            viewerId, blocked,
            onBlock = { scope.launch { people.block(it) } },
            onUnblock = { scope.launch { people.unblock(it) } }
        )
    }
    CompositionLocalProvider(LocalModeration provides moderation, content = content)
}

/** Something that can be reported: "post" or "review", and its page on AniList. */
data class Reportable(val what: String, val url: String)

/** Drops blocked people's comments. One that others replied to stays, to be shown without its text. */
internal fun List<Comment>.without(hides: (Int?) -> Boolean): List<Comment> = mapNotNull { comment ->
    val replies = comment.childComments.without(hides)
    if (hides(comment.user.id) && replies.isEmpty()) null else comment.copy(childComments = replies)
}

private enum class Asking { REPORT, BLOCK }

/** The menu to report something or block who wrote it. Not there for what is your own. */
@Composable
internal fun ModerationMenu(
    user: User?,
    report: Reportable,
    modifier: Modifier = Modifier,
    button: @Composable (onClick: () -> Unit) -> Unit = { onClick ->
        IconButton(onClick = onClick, modifier = modifier) {
            Icon(
                Icons.Filled.MoreVert, "More about this ${report.what}", Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
) {
    val moderation = LocalModeration.current
    val id = user?.id
    if (id != null && id == moderation.viewerId) return
    val person = id?.let { BlockedUser(it, user.name.usable() ?: "this person") }
    var open by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf<Asking?>(null) }

    Box {
        button { open = true }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(
                text = { Text("Report") },
                leadingIcon = { Icon(Icons.Outlined.Flag, null) },
                onClick = {
                    open = false
                    asking = Asking.REPORT
                }
            )
            if (person != null) {
                val isBlocked = moderation.hides(person.id)
                DropdownMenuItem(
                    text = { Text((if (isBlocked) "Unblock " else "Block ") + person.name) },
                    leadingIcon = { Icon(Icons.Outlined.Block, null) },
                    onClick = {
                        open = false
                        if (isBlocked) moderation.onUnblock(person.id) else asking = Asking.BLOCK
                    }
                )
            }
        }
    }
    when (asking) {
        Asking.REPORT -> ReportDialog(report, person?.takeUnless { moderation.hides(it.id) }) { asking = null }
        Asking.BLOCK -> person?.let { BlockDialog(it) { asking = null } }
        null -> Unit
    }
}

/** AniList takes reports only on its site, so this explains that and opens the right page. */
@Composable
private fun ReportDialog(report: Reportable, person: BlockedUser?, onClose: () -> Unit) {
    val context = LocalContext.current
    val moderation = LocalModeration.current
    var alsoBlock by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Report this ${report.what}?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "AniList’s moderators review reports and can remove what breaks the rules. " +
                        "This ${report.what} opens on AniList, where you choose Report in " +
                        (if (report.what == "profile") "the menu behind the small arrow at the top left. " else "its menu. ") +
                        "You need to be logged in there."
                )
                if (person != null) CheckRow("Also block ${person.name}", alsoBlock) { alsoBlock = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onClose()
                context.openInBrowser(report.url)
                if (alsoBlock && person != null) moderation.block(person, context)
            }) { Text("Continue on AniList") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    )
}

@Composable
private fun BlockDialog(person: BlockedUser, onClose: () -> Unit) {
    val context = LocalContext.current
    val moderation = LocalModeration.current
    var alsoOnAniList by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Block ${person.name}?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "MyAni will hide their posts, comments, reviews and notifications. They aren’t told.\n\n" +
                        "To stop them from contacting you, block them on AniList too. " +
                        "It’s in the menu behind the small arrow at the top left of their profile there."
                )
                CheckRow("Open their AniList profile", alsoOnAniList) { alsoOnAniList = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onClose()
                if (alsoOnAniList) context.openInBrowser(userUrl(person))
                moderation.block(person, context)
            }) { Text("Block", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) = Row(
    Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
        .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Checkbox(checked, null)
    Text(label)
}

private fun Moderation.block(person: BlockedUser, context: Context) {
    onBlock(person)
    Toast.makeText(context, "${person.name} is blocked. You can undo this in Settings.", Toast.LENGTH_LONG).show()
}

/** In place of something by a person you blocked, when you open it anyway. */
@Composable
internal fun BlockedNotice(userId: Int?, name: String?, modifier: Modifier = Modifier) {
    val moderation = LocalModeration.current
    val who = name.usable() ?: "this person"
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Block, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "You blocked $who", color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center
        )
        if (userId != null) OutlinedButton(onClick = { moderation.onUnblock(userId) }) { Text("Unblock") }
    }
}

/** The row in Settings, which opens the list of blocked people. */
@Composable
internal fun BlockedPeopleSetting() {
    val moderation = LocalModeration.current
    var open by remember { mutableStateOf(false) }
    val people = moderation.blocked
    Column(
        Modifier.fillMaxWidth().clickable(onClickLabel = "See blocked people") { open = true }
            .padding(vertical = 8.dp)
    ) {
        Text("Blocked people", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground)
        Text(
            when (people.size) {
                0 -> "You haven’t blocked anyone"
                1 -> "1 person"
                else -> "${people.size} people"
            },
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text("Blocked people") },
        text = {
            if (people.isEmpty()) Text("You haven’t blocked anyone. You can do that in the menu on a profile or post.")
            else LazyColumn {
                items(people, key = { it.id }) { person ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(person.name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        TextButton(onClick = { moderation.onUnblock(person.id) }) { Text("Unblock") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Done") } }
    )
}

internal fun userUrl(person: BlockedUser) = "$ANILIST_URL/user/${person.id}"

/** Opens [url] in the browser even when AniList links are set to open in this app. */
private fun Context.openInBrowser(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        selector = Intent(Intent.ACTION_VIEW, "https://".toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        showToast(getString(R.string.no_app_found_for_this_action))
    }
}
