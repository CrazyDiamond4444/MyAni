package com.example.myani.ui.staff

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffCharactersCharacter
import com.example.myani.data.response.StaffDetails
import com.example.myani.data.response.StaffMedia
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.items.StaffCharacterCard
import com.example.myani.ui.items.StaffMediaCard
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
                            .height(96.dp)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        IconButton(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 16.dp, top = 48.dp)
                                .size(20.dp),
                            onClick = onBack,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 16.dp, top = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            details?.favourites?.let { fav ->
                                Text(
                                    formatFavourites(fav),
                                    color = Color.White.copy(0.8f),
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    details?.let { d ->
                                        CoroutineScope(Dispatchers.IO).launch {
                                            val toggled = toggleAnimeFavorite(apolloClient, d.id, "STAFF")
                                            if (toggled) withContext(Dispatchers.Main) { isFavourite = !isFavourite }
                                        }
                                    }
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    if (isFavourite) Icons.Filled.Favorite
                                    else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favourite",
                                    tint = if (isFavourite) FavRed else MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, details?.siteUrl)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share staff"))
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = "Share",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.fillMaxSize()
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
                            Box(
                                modifier = Modifier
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
                                    .padding(top = 16.dp, bottom = 4.dp),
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
                        if (activeSheet == SheetType.VOICE) {
                            uiState.staffCharacters?.let {
                                VoiceRolesContent(
                                    characters = it,
                                    navController = navController,
                                    viewModel = viewModel,
                                    staffId = staffId
                                )
                            }
                        } else {
                            uiState.staffMedia?.let {
                                MediaWorksContent(
                                    media = it,
                                    navController = navController,
                                    viewModel = viewModel,
                                    staffId = staffId
                                )
                            }
                        }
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
                }
            }
        }
    }
}

// ── Voice roles (StaffCharacters) ─────────────────────────────────────────────
@Composable
private fun VoiceRolesContent(
    characters: StaffCharacters,
    navController: NavController,
    viewModel: StaffDetailViewModel,
    staffId: Int
) {
    if (characters.edges.isEmpty()) {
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

    var isLoadingMore by remember { mutableStateOf(false) }
    val hasNextPage = characters.pageInfo?.hasNextPage
    val currentPage = remember { mutableIntStateOf(1) }


    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(characters.edges.size) { index ->
            val edge = characters.edges[index]
            edge.characters.forEach { character ->
                StaffCharacterCard(
                    characterId = character.id,
                    characterName = character.name,
                    animeTitle = edge.node.title?.userPreferred,
                    navController = navController,
                    context = LocalContext.current,
                    coverImage = character.image.large.toString()
                )
            }
        }
        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .width(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        if (hasNextPage == true && !isLoadingMore) {
            item {
                LoadMoreButton(
                    onClick = {
                        isLoadingMore = true
                        viewModel.fetchStaffCharacters(
                            staffId,
                            currentPage.intValue + 1
                        )
                        currentPage.intValue++
                        isLoadingMore = false
                    }
                )
            }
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
    media: StaffMedia,
    navController: NavController,
    viewModel: StaffDetailViewModel,
    staffId: Int
) {
    if (media.edges.isEmpty()) {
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

    var isLoadingMore by remember { mutableStateOf(false) }
    val hasNextPage = media.pageInfo?.hasNextPage
    val currentPage = remember { mutableIntStateOf(1) }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(media.edges.size) {
            val node  = media.edges[it].node
            val title = node.title.romaji ?: node.title.english ?: "Unknown"

            StaffMediaCard(
                anime = node,
                navController = navController,
                context = LocalContext.current,
                staffRole = title
            )

        }
        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .width(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        if (hasNextPage == true && !isLoadingMore) {
            item {
                LoadMoreButton(
                    onClick = {
                        isLoadingMore = true
                        CoroutineScope(Dispatchers.IO).launch {
                            // Load more media
                            viewModel.fetchStaffMedia(
                                staffId,
                                currentPage.intValue + 1
                            )
                            currentPage.intValue++
                            isLoadingMore = false
                        }
                    }
                )
            }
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
