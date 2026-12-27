package com.example.myani.ui.items

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.User
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.RateReview
import com.example.myani.ui.character.SpoilerDialog
import com.example.myani.ui.media.review.formatCount
import com.example.myani.ui.moderation.ModerationMenu
import com.example.myani.ui.moderation.Reportable
import com.example.myani.ui.theme.appColors
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import com.example.type.ReviewRating
import dev.jeziellago.compose.markdowntext.MarkdownText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Shared parts of the review and thread pages.

internal fun postedOn(timestamp: Int, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochSecond(timestamp.toLong()).atZone(zone)
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))

private val spoilers = Regex("~!.*?(!~|$)", RegexOption.DOT_MATCHES_ALL)
private val media = Regex("""(img\d*%?|youtube|webm)\([^)]*\)|!\[[^]]*]\([^)]*\)""", RegexOption.IGNORE_CASE)
private val links = Regex("""\[([^]]*)]\([^)]*\)""")
private val htmlTags = Regex("""</?[a-zA-Z][^>]*>""")
private val lineMarks = Regex("""^\s*(#{1,6}|>|[-*])\s+""", RegexOption.MULTILINE)
private val textMarks = Regex("""~~~|~~|\*+|__|`+""")
private val whitespace = Regex("""\s+""")

/** AniList markdown as one line of plain text for a list preview. Spoilers stay hidden. */
internal fun String.plainPreview(): String = this
    .replace(spoilers, " [spoiler] ")
    .replace(media, " ")
    .replace(links, "$1")
    .replace(htmlTags, " ")
    .replace(lineMarks, "")
    .replace(textMarks, "")
    .replace(whitespace, " ")
    .trim()

@Composable
internal fun AuthorLine(
    user: User?,
    caption: String?,
    modifier: Modifier = Modifier,
    /** What the author wrote, to put a menu at the end for reporting it or blocking them. */
    report: Reportable? = null,
    onOpen: (Int) -> Unit
) {
    val name = user?.name.usable() ?: "Unknown user"
    Row(
        modifier.clip(PosterShape)
            .clickable(enabled = user?.id != null, onClickLabel = "Open profile") { user?.id?.let(onOpen) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(user?.avatar?.large.usable() ?: user?.avatar?.medium, name, Modifier.size(40.dp).clip(CircleShape))
        Column(Modifier.weight(1f)) {
            Text(
                name, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            caption?.let {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (report != null) ModerationMenu(user, report, Modifier.offset(x = 12.dp))
    }
}

/** A reviewer's score, coloured from good to bad. */
@Composable
internal fun ScorePill(score: Int, modifier: Modifier = Modifier, outOf100: Boolean = false) {
    val colors = MaterialTheme.appColors
    val color = when {
        score >= 90 -> colors.scoreExcellent
        score >= 76 -> colors.scoreGood
        score >= 70 -> colors.scoreAverage
        score >= 60 -> colors.scoreMixed
        else -> colors.scorePoor
    }
    Text(
        if (outOf100) "$score/100" else "$score",
        modifier.clip(CircleShape).background(color.copy(alpha = 0.14f)).padding(horizontal = 12.dp, vertical = 5.dp),
        color = color, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold
    )
}

@Composable
internal fun ActionPill(
    icon: ImageVector,
    label: String,
    description: String?,
    selected: Boolean = false,
    enabled: Boolean = true,
    iconTint: Color? = null,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val content = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    Surface(
        selected = selected, onClick = onClick, enabled = enabled, shape = CircleShape,
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        contentColor = content
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, description, Modifier.size(17.dp), tint = iconTint ?: content)
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Runs one request at a time and tells the user when it didn't go through. */
@Composable
private fun rememberVoter(failure: String): Pair<Boolean, (suspend () -> Boolean, () -> Unit) -> Unit> {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    return busy to { request, onDone ->
        if (!busy) {
            busy = true
            scope.launch {
                try {
                    if (request()) onDone()
                    else Toast.makeText(context, failure, Toast.LENGTH_SHORT).show()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    Toast.makeText(context, failure, Toast.LENGTH_SHORT).show()
                } finally {
                    busy = false
                }
            }
        }
    }
}

@Composable
internal fun VoteButtons(
    reviewId: Int,
    userRating: ReviewRating?,
    helpful: Int,
    votes: Int,
    client: ApolloClient,
    modifier: Modifier = Modifier
) {
    val up = ReviewRating.UP_VOTE
    val down = ReviewRating.DOWN_VOTE
    val before = userRating?.rawValue
    var vote by rememberSaveable(reviewId, before) { mutableStateOf(before) }
    val (busy, send) = rememberVoter("Couldn’t save your vote. Check your sign-in.")

    fun count(base: Int, side: ReviewRating): String {
        val change = (if (vote == side.rawValue) 1 else 0) - (if (before == side.rawValue) 1 else 0)
        return formatCount((base + change).coerceAtLeast(0))
    }
    fun cast(side: ReviewRating) {
        val next = if (vote == side.rawValue) ReviewRating.NO_VOTE else side
        send({ RateReview(reviewId, next, client) }) { vote = next.rawValue }
    }

    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionPill(
            if (vote == up.rawValue) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
            count(helpful, up), "Helpful", vote == up.rawValue, !busy
        ) { cast(up) }
        ActionPill(
            if (vote == down.rawValue) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
            count(votes - helpful, down), "Not helpful", vote == down.rawValue, !busy
        ) { cast(down) }
    }
}

@Composable
internal fun LikePill(id: Int, liked: Boolean, likes: Int, toggle: suspend () -> Boolean) {
    var isLiked by rememberSaveable(id, liked) { mutableStateOf(liked) }
    val (busy, send) = rememberVoter("Couldn’t save your like. Check your sign-in.")
    val change = (if (isLiked) 1 else 0) - (if (liked) 1 else 0)
    ActionPill(
        if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
        formatCount((likes + change).coerceAtLeast(0)),
        if (isLiked) "Unlike" else "Like",
        enabled = !busy,
        iconTint = if (isLiked) MaterialTheme.appColors.favorite else null
    ) { send(toggle) { isLiked = !isLiked } }
}

/** AniList markdown with its spoiler, image and link dialogs. */
@Composable
internal fun RichText(text: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    var image by remember { mutableStateOf<String?>(null) }
    var link by remember { mutableStateOf<String?>(null) }
    var spoiler by remember { mutableStateOf<String?>(null) }
    MarkdownText(
        markdown = remember(text) { text.formatCompatibleMarkdown() },
        modifier = modifier.fillMaxWidth(),
        style = style.copy(color = MaterialTheme.colorScheme.onBackground),
        linkColor = MaterialTheme.appColors.link,
        linkifyMask = 0,
        onLinkClicked = { target ->
            target.onMarkdownLinkClicked(
                onSpoilerClicked = { spoiler = it },
                onImageClicked = { image = it },
                onLinkClicked = { link = it }
            )
        }
    )
    image?.let { FullscreenImageViewer(it) { image = null } }
    link?.let { LinkDirectDialog(it) { link = null } }
    spoiler?.let { SpoilerDialog(it) { spoiler = null } }
}
