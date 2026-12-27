package com.example.myani.ui.items

import android.text.Selection
import android.text.Spannable
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myani.data.response.Date
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.copyToClipboard
import com.example.myani.ui.character.SpoilerDialog
import com.example.myani.ui.theme.appColors
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import dev.jeziellago.compose.markdowntext.MarkdownText
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

internal fun Date?.profileDate(): String? {
    if (this == null) return null
    val monthName = month.takeIf { it in 1..12 }
        ?.let { Month.of(it).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) }
    return listOfNotNull(day.takeIf { it in 1..31 }, monthName, year.takeIf { it > 0 })
        .joinToString(" ").ifBlank { null }
}

@Composable
internal fun ProfileIdentity(
    name: String,
    nativeName: String?,
    image: String?,
    facts: List<Pair<String, String?>>,
    occupation: String? = null
) {
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val portrait = image.usable()
    Column(
        Modifier.fillMaxWidth().padding(horizontal = CatalogGutter)
            .clip(FeatureShape)
            .background(Brush.linearGradient(listOf(
                colors.primaryContainer.copy(alpha = 0.8f), colors.surfaceContainerLow,
                colors.surfaceContainerLow
            ))).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Artwork(
                url = portrait, name = name, alignment = Alignment.TopCenter,
                modifier = Modifier.weight(0.36f, fill = false).widthIn(max = 144.dp).fillMaxWidth()
                    .aspectRatio(0.72f).clip(PosterShape)
                    .border(1.dp, colors.outline.copy(alpha = 0.2f), PosterShape)
                    .clickable(enabled = portrait != null, onClickLabel = "View portrait") { fullscreen = true }
            )
            Column(Modifier.weight(0.64f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(name, color = colors.onBackground, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp)
                nativeName.usable()?.takeIf { it != name }?.let {
                    Text(it, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                }
                occupation.usable()?.let {
                    Text(it, color = colors.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        val visible = facts.mapNotNull { (label, value) -> value.usable()?.let { label to it } }
        if (visible.isNotEmpty()) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.65f))
            visible.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { (label, value) ->
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.onBackground,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
    if (fullscreen && portrait != null) FullscreenImageViewer(portrait) { fullscreen = false }
}

@Composable
internal fun Biography(text: String) {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var image by remember { mutableStateOf<String?>(null) }
    var link by remember { mutableStateOf<String?>(null) }
    var spoiler by remember { mutableStateOf<String?>(null) }
    val markdown = remember(text) { text.formatCompatibleMarkdown() }
    val collapsible = markdown.length > 180 || markdown.count { it == '\n' } >= 5

    Column(Modifier.padding(horizontal = CatalogGutter).animateContentSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CatalogHeading("About", Modifier.weight(1f))
            IconButton(onClick = { copyToClipboard(context, text) }) {
                Icon(Icons.Outlined.ContentCopy, "Copy description", Modifier.size(19.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        MarkdownText(
            markdown = markdown,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onBackground, letterSpacing = 0.1.sp
            ),
            maxLines = if (collapsible && !expanded) 5 else Int.MAX_VALUE,
            linkifyMask = 0,
            linkColor = MaterialTheme.appColors.link,
            afterSetMarkdown = { view ->
                // compose-markdown puts an unset cursor at the end on touch. Android then
                // scrolls the five-line preview to that cursor, hiding the opening lines.
                (view.text as? Spannable)?.let { Selection.setSelection(it, 0) }
            },
            onLinkClicked = { target ->
                target.onMarkdownLinkClicked(
                    onSpoilerClicked = { spoiler = it },
                    onImageClicked = { image = it },
                    onLinkClicked = { link = it }
                )
            }
        )
        if (collapsible) {
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                Text(if (expanded) "Show less" else "Read more")
            }
        }
    }
    image?.let { FullscreenImageViewer(it) { image = null } }
    link?.let { LinkDirectDialog(it) { link = null } }
    spoiler?.let { SpoilerDialog(it) { spoiler = null } }
}

internal data class Credit(
    val id: Int,
    val name: String,
    val image: String?,
    val caption: String?,
    val score: Int? = null
)

@Composable
internal fun CreditShelf(
    title: String,
    credits: List<Credit>,
    loading: Boolean,
    failed: Boolean,
    hasMore: Boolean,
    onMore: () -> Unit,
    onOpen: (Int) -> Unit
) {
    if (credits.isEmpty() && !loading && !failed && !hasMore) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CatalogHeading(title, Modifier.padding(horizontal = CatalogGutter))
        LazyRow(
            contentPadding = PaddingValues(horizontal = CatalogGutter),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(credits) { credit ->
                CatalogPoster(
                    title = credit.name, image = credit.image, caption = credit.caption,
                    score = credit.score, modifier = Modifier.width(124.dp)
                ) { onOpen(credit.id) }
            }
            if (loading || failed || hasMore) item {
                PageAction(
                    loading, failed, onMore,
                    Modifier.size(144.dp, 177.dp).clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                )
            }
        }
    }
}
