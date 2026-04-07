package com.example.myani.ui.staff

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.Date
import com.example.myani.data.response.StaffCharactersCharacter
import com.example.myani.data.response.StaffCharactersEdge
import com.example.myani.data.response.StaffDetails
import com.example.myani.data.response.StaffMediaEdge
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// ── Color palette ──────────────────────────────────────────────────────────────
private val Accent      = Color(0xFF5B8DEE)
private val BannerBg    = Color(0xFF1A1A2E)
private val SurfaceSec  = Color(0xFFF5F5F5)
private val TextSec     = Color(0xFF6B7280)
private val TextTert    = Color(0xFF9CA3AF)
private val Divider     = Color(0xFFE5E7EB)
private val FavRed      = Color(0xFFFF5050)

// Gradient pool cycled for cards that have no cover image
private val gradientPool = listOf(
    Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
    Brush.linearGradient(listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))),
    Brush.linearGradient(listOf(Color(0xFFF093FB), Color(0xFFF5576C))),
    Brush.linearGradient(listOf(Color(0xFF43E97B), Color(0xFF38F9D7))),
)
private fun gradientFor(index: Int) = gradientPool[index % gradientPool.size]

// ── Sheet type ─────────────────────────────────────────────────────────────────
private enum class SheetType { NONE, VOICE, MEDIA }

// ── Screen entry point ─────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreenRewrite(
    staffId: Int,
    viewModel: StaffDetailViewModel,
    apolloClient: ApolloClient,
    onBack: () -> Unit = {},
    navController: NavController,
    onCharacterClick: (Int) -> Unit = { navController.navigate("character/$it") },
    onMediaClick: (Int) -> Unit = { navController.navigate("media/$it") }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf(SheetType.NONE) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var directionToLink by remember { mutableStateOf(false) }
    var selectedLink by remember { mutableStateOf("") }

    val maxSize = remember {
        mutableStateOf(false)
    }

    LaunchedEffect(staffId) {
        viewModel.fetchStaffDetails(staffId)
        viewModel.fetchStaffCharacters(staffId)
        viewModel.fetchStaffMedia(staffId)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Accent
                )
            }

            uiState.error != null -> {
                Text(
                    "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            }

            else -> {
                val details = uiState.staffDetails
                val context = LocalContext.current
                var isFavourite by remember(details?.isFavourite) {
                    mutableStateOf(details?.isFavourite ?: false)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {

                    // ── Banner ─────────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(BannerBg)
                    ) {
                        BannerIconBtn(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 44.dp),
                            onClick = onBack
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White.copy(0.9f),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 12.dp, top = 44.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            details?.favourites?.let { fav ->
                                Text(
                                    formatFavourites(fav),
                                    color = Color.White.copy(0.8f),
                                    fontSize = 12.sp
                                )
                            }
                            BannerIconBtn(onClick = {
                                details?.let { d ->
                                    CoroutineScope(Dispatchers.IO).launch {
                                        val toggled = toggleAnimeFavorite(apolloClient, d.id, "STAFF")
                                        if (toggled) withContext(Dispatchers.Main) { isFavourite = !isFavourite }
                                    }
                                }
                            }) {
                                Icon(
                                    if (isFavourite) Icons.Filled.Favorite
                                    else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favourite",
                                    tint = if (isFavourite) FavRed else Color.White.copy(0.9f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            BannerIconBtn(onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, details?.siteUrl)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share staff"))
                            }) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = "Share",
                                    tint = Color.White.copy(0.9f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // ── Profile card ───────────────────────────────────────────
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Avatar — lifted above banner
                            Box(
                                modifier = Modifier
                                    .offset(y = (-28).dp)
                                    .size(72.dp)
                                    .shadow(8.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(gradientFor(0)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (details?.image?.large != null) {
                                    AsyncImage(
                                        model = details.image.large,
                                        contentDescription = details.name.full,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        initials(details?.name?.full),
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    details?.name?.full ?: "—",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                val nativeName = details?.name?.native
                                if (!nativeName.isNullOrBlank()) {
                                    Text(
                                        nativeName,
                                        fontSize = 12.sp,
                                        color = TextSec,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CtaButton(
                                        label = "Voice roles",
                                        modifier = Modifier.weight(1f),
                                        onClick = { activeSheet = SheetType.VOICE }
                                    )
                                    CtaButton(
                                        label = "Other works",
                                        modifier = Modifier.weight(1f),
                                        onClick = { activeSheet = SheetType.MEDIA }
                                    )
                                }
                            }
                        }

                        if (details != null) {
                            InfoGrid(details)
                        }
                    }


                    // ── Description ────────────────────────────────────────────
                    if (!details?.description.isNullOrBlank()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Description",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(4.dp))
                            MarkdownText(
                                markdown = details!!.description.formatCompatibleMarkdown(),
                                linkColor = Color.Blue,
                                onLinkClicked = { link ->
                                    directionToLink = true
                                    selectedLink = link
                                },
                                linkifyMask = 0,
                                style = provideMarkDownTextStyle(color = MaterialTheme.colorScheme.onBackground),
                                maxLines = if (maxSize.value) Int.MAX_VALUE else 3,
                                onClick = { maxSize.value = !maxSize.value }
                            )
                            if (!maxSize.value) {
                                TextButton(onClick = { maxSize.value = true }) {
                                    Text("Show More")
                                }
                            }
                        }
                    }

                    // Spacer so content doesn't hide under nav
                    Spacer(Modifier.height(200.dp))
                }

                // ── Bottom sheet ───────────────────────────────────────────────
                if (activeSheet != SheetType.NONE) {
                    ModalBottomSheet(
                        onDismissRequest = { activeSheet = SheetType.NONE },
                        sheetState = sheetState,
                        containerColor = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        dragHandle = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp, bottom = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Divider)
                                )
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (activeSheet == SheetType.VOICE) "Voice acting roles" else "Other works",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceSec)
                                    .clickable { activeSheet = SheetType.NONE },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Close",
                                    tint = TextSec,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Divider)

                        if (activeSheet == SheetType.VOICE) {
                            VoiceRolesContent(
                                characters = uiState.staffCharacters?.edges ?: emptyList(),
                                onCharacterClick = onCharacterClick
                            )
                        } else {
                            MediaWorksContent(
                                media = uiState.staffMedia?.edges ?: emptyList(),
                                onMediaClick = onMediaClick
                            )
                        }

                        Spacer(Modifier.height(28.dp))
                    }
                }
                if (directionToLink) {
                    LinkDirectDialog(
                        selectedLink = selectedLink,
                        onDismiss = { directionToLink = false }
                    )
                }
            }
        }
    }
}

// ── Info grid ──────────────────────────────────────────────────────────────────
@Composable
private fun InfoGrid(details: StaffDetails) {
    val items = listOf(
        "Gender"        to details.gender.ifBlank { "—" },
        "Age"           to (if (details.age > 0) details.age.toString() else "—"),
        "Blood type"    to details.bloodType.ifBlank { "—" },
        "Home town"     to details.homeTown.ifBlank { "—" },
        "Date of birth" to (formatDate(details.dateOfBirth) ?: "—"),
        "Date of death" to (formatDate(details.dateOfDeath) ?: "Unknown")
    )

    Column(modifier = Modifier.padding(top = 12.dp)) {
        val rows = items.chunked(2)
        rows.forEachIndexed { rowIdx, pair ->
            Row(modifier = Modifier.fillMaxWidth()) {
                pair.forEachIndexed { colIdx, (label, value) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(
                                start = if (colIdx == 1) 10.dp else 0.dp,
                                end   = if (colIdx == 0) 10.dp else 0.dp
                            )
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            label.uppercase(),
                            fontSize = 10.sp,
                            color = TextTert,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            value,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    if (colIdx == 0) {
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .height(52.dp)
                                .background(Divider)
                        )
                    }
                }
            }
            if (rowIdx < rows.size - 1) HorizontalDivider(color = Divider)
        }
    }
}

// ── Voice roles (StaffCharacters) ─────────────────────────────────────────────
@Composable
private fun VoiceRolesContent(
    characters: List<StaffCharactersEdge>,
    onCharacterClick: (Int) -> Unit
) {
    if (characters.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No character roles found", fontSize = 13.sp, color = TextTert)
        }
        return
    }

    // Each edge = one media title; each edge has a list of characters voiced in it
    val cards = characters.flatMapIndexed { edgeIdx, edge ->
        edge.characters.mapIndexed { charIdx, char ->
            Triple(char, edge, edgeIdx * 10 + charIdx) // index for gradient cycling
        }
    }

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        cards.forEach { (char, edge, gradIdx) ->
            CharacterCard(
                character = char,
                mediaTitle = edge.node.title?.romaji ?: edge.node.title?.english ?: "",
                gradient = gradientFor(gradIdx),
                onClick = { onCharacterClick(char.id) }
            )
        }
    }
}

@Composable
private fun CharacterCard(
    character: StaffCharactersCharacter,
    mediaTitle: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(90.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(90.dp, 120.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            if (character.image.large != null) {
                AsyncImage(
                    model = character.image.large,
                    contentDescription = character.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    character.name.firstOrNull()?.toString() ?: "?",
                    color = Color.White,
                    fontSize = 22.sp
                )
            }
            if (character.isFavourite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(0.55f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("♥", color = FavRed, fontSize = 9.sp)
                }
            }
        }
        Text(
            character.name,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 5.dp)
        )
        Text(
            mediaTitle,
            fontSize = 10.sp,
            color = TextTert,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ── Media works (StaffMedia) ──────────────────────────────────────────────────
@Composable
private fun MediaWorksContent(
    media: List<StaffMediaEdge>,
    onMediaClick: (Int) -> Unit
) {
    if (media.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No media works found", fontSize = 13.sp, color = TextTert)
        }
        return
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        media.forEachIndexed { idx, edge ->
            val node  = edge.node
            val title = node.title.romaji ?: node.title.english ?: "Unknown"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMediaClick(node.id) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp, 56.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(gradientFor(idx)),
                    contentAlignment = Alignment.Center
                ) {
                    if (node.coverImage.large != null) {
                        AsyncImage(
                            model = node.coverImage.large,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            node.format.take(2),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        edge.staffRole,
                        fontSize = 11.sp,
                        color = TextSec,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    node.mediaListEntry?.status?.let { status ->
                        Text(status.rawValue, fontSize = 11.sp, color = Accent)
                    }
                    node.averageScore?.let { score ->
                        Text("★ $score", fontSize = 11.sp, color = TextTert)
                    }
                }
            }

            if (idx < media.size - 1) HorizontalDivider(color = Divider)
        }
    }
}

// ── Shared small components ────────────────────────────────────────────────────
@Composable
private fun BannerIconBtn(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(0.12f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun CtaButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Accent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

// ── Helpers ────────────────────────────────────────────────────────────────────

/** Two-letter initials from a full name. */
private fun initials(name: String?): String {
    if (name.isNullOrBlank()) return "?"
    return name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}

/** Compact number formatting for favourites count. */
private fun formatFavourites(count: Int): String = when {
    count >= 1_000_000 -> "${"%.1f".format(count / 1_000_000f)}M"
    count >= 1_000     -> "${"%.1f".format(count / 1_000f)}k"
    else               -> count.toString()
}

/**
 * Formats an AniList fuzzy [Date] (year/month/day can all be null).
 * Returns null when all fields are absent so callers can show a fallback.
 */
private fun formatDate(date: Date?): String? {
    if (date == null) return null
    val y = date.year
    val m = date.month
    val d = date.day
    if (y == 0 && m == 0 && d == 0) return null
    return buildString {
        if (d != 0) append("%02d/".format(d))
        if (m != 0) append("%02d/".format(m))
        if (y != 0) append(y)
    }.trimEnd('/')
}
