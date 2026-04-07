package com.example.myani.ui.character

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.Character
import com.example.myani.data.response.Date
import com.example.myani.data.response.MediaNode
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ── Color palette (mirrors StaffScreenRewrite) ─────────────────────────────────
private val Accent     = Color(0xFF5B8DEE)
private val BannerBg   = Color(0xFF1A1A2E)
private val SurfaceSec = Color(0xFFF5F5F5)
private val TextSec    = Color(0xFF6B7280)
private val TextTert   = Color(0xFF9CA3AF)
private val Divider    = Color(0xFFE5E7EB)
private val FavRed     = Color(0xFFFF5050)

private val gradientPool = listOf(
    Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
    Brush.linearGradient(listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))),
    Brush.linearGradient(listOf(Color(0xFFF093FB), Color(0xFFF5576C))),
    Brush.linearGradient(listOf(Color(0xFF43E97B), Color(0xFF38F9D7))),
)
private fun gradientFor(index: Int) = gradientPool[index % gradientPool.size]

// ── Entry point ────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreenRewrite(
    characterId: Int,
    onBackPress: () -> Unit,
    viewModel: CharacterDetailViewModel,
    navController: NavHostController,
    apolloClient: ApolloClient,
) {
    LaunchedEffect(characterId) {
        viewModel.fetchCharacterDetails(characterId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Accent
                )
            }
            uiState.characterDetails == null -> {
                Text(
                    "Error loading character",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
            }
            else -> {
                CharacterDetailContent(
                    character = uiState.characterDetails!!,
                    onBackPress = onBackPress,
                    navController = navController,
                    apolloClient = apolloClient,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterDetailContent(
    character: Character,
    onBackPress: () -> Unit,
    navController: NavHostController,
    apolloClient: ApolloClient,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isFavourite by remember(character.isFavourite) { mutableStateOf(character.isFavourite ?: false) }
    var showAppearancesSheet by remember { mutableStateOf(false) }
    var showFullscreenImage by remember { mutableStateOf(false) }
    var directionToLink by remember { mutableStateOf(false) }
    var selectedLink by remember { mutableStateOf("") }
    var spoilerText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Banner ─────────────────────────────────────────────────────────────
        CharacterBanner(
            character = character,
            isFavourite = isFavourite,
            onBack = onBackPress,
            onToggleFavourite = {
                character.id?.let { id ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val toggled = toggleAnimeFavorite(apolloClient, id, "CHARACTER")
                        if (toggled) withContext(Dispatchers.Main) { isFavourite = !isFavourite }
                    }
                }
            },
            onShare = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, character.siteUrl)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share character"))
            }
        )

        // ── Profile card ───────────────────────────────────────────────────────
        CharacterProfileCard(
            character = character,
            onAppearancesClick = { showAppearancesSheet = true },
            onAvatarClick = { showFullscreenImage = true }
        )

        // ── Info grid ──────────────────────────────────────────────────────────
        CharacterInfoGrid(character)

        // ── Description ────────────────────────────────────────────────────────
        CharacterDescriptionSection(
            description = character.description,
            navigateToFullscreenImage = { showFullscreenImage = true; selectedLink = it },
            directionToLinkDialog = { selectedLink = it; directionToLink = true },
            onSpoilerClicked = { spoilerText = it }
        )

        Spacer(Modifier.height(200.dp))
    }

    // ── Appearances bottom sheet ───────────────────────────────────────────────
    if (showAppearancesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearancesSheet = false },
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
                    "Appearances",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SurfaceSec)
                        .clickable { showAppearancesSheet = false },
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

            if (character.media.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No appearances found", fontSize = 13.sp, color = TextTert)
                }
            } else {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    character.media.forEach { node ->
                        AppearanceCard(node = node, navController = navController)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    // ── Dialogs ────────────────────────────────────────────────────────────────
    if (showFullscreenImage) {
        FullscreenImageViewer(
            imageUrl = character.image?.large ?: "",
            onDismiss = { showFullscreenImage = false }
        )
    }

    if (directionToLink) {
        LinkDirectDialog(
            selectedLink = selectedLink,
            onDismiss = { directionToLink = false }
        )
    }

    spoilerText?.let {
        SpoilerDialog(text = it, onDismiss = { spoilerText = null })
    }
}

// ── Banner ─────────────────────────────────────────────────────────────────────
@Composable
private fun CharacterBanner(
    character: Character,
    isFavourite: Boolean,
    onBack: () -> Unit,
    onToggleFavourite: () -> Unit,
    onShare: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(BannerBg)
    ) {
        BannerIconBtn(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 44.dp),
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
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            character.favourites?.let { fav ->
                Text(formatFavourites(fav), color = Color.White.copy(0.8f), fontSize = 12.sp)
            }
            BannerIconBtn(onClick = onToggleFavourite) {
                Icon(
                    if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favourite",
                    tint = if (isFavourite) FavRed else Color.White.copy(0.9f),
                    modifier = Modifier.size(16.dp)
                )
            }
            BannerIconBtn(onClick = onShare) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = "Share",
                    tint = Color.White.copy(0.9f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ── Profile card ───────────────────────────────────────────────────────────────
@Composable
private fun CharacterProfileCard(
    character: Character,
    onAppearancesClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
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
            // Avatar lifted above banner
            Box(
                modifier = Modifier
                    .offset(y = (-28).dp)
                    .size(72.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(gradientFor(0))
                    .clickable { onAvatarClick() },
                contentAlignment = Alignment.Center
            ) {
                if (character.image?.large != null) {
                    AsyncImage(
                        model = character.image.large,
                        contentDescription = character.name?.full,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        initials(character.name?.full ?: character.name?.userPreferred),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    character.name?.full ?: character.name?.userPreferred ?: "—",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val nativeName = character.name?.native
                if (!nativeName.isNullOrBlank()) {
                    Text(
                        nativeName,
                        fontSize = 12.sp,
                        color = TextSec,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (character.media.isNotEmpty()) {
                    CtaButton(
                        label = "Appearances",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAppearancesClick
                    )
                }
            }
        }
    }
}

// ── Info grid ──────────────────────────────────────────────────────────────────
@Composable
private fun CharacterInfoGrid(character: Character) {
    val items = listOf(
        "Gender"        to (character.gender?.ifBlank { "—" } ?: "—"),
        "Age"           to (character.age?.ifBlank { "—" } ?: "—"),
        "Blood type"    to (character.bloodType?.ifBlank { "—" } ?: "—"),
        "Date of birth" to (formatCharacterDate(character.birthday) ?: "—"),
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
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

// ── Description ────────────────────────────────────────────────────────────────
@Composable
private fun CharacterDescriptionSection(
    description: String?,
    navigateToFullscreenImage: (String) -> Unit,
    directionToLinkDialog: (String) -> Unit,
    onSpoilerClicked: (String) -> Unit,
) {
    if (description.isNullOrBlank()) return

    val context = LocalContext.current
    var maxSize by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Description",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_copy),
                contentDescription = "Copy",
                tint = TextSec,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { copyToClipboard(context, description) }
            )
        }
        Spacer(Modifier.height(4.dp))
        MarkdownText(
            markdown = description.formatCompatibleMarkdown(),
            linkColor = Color.Blue,
            onLinkClicked = { link ->
                link.onMarkdownLinkClicked(
                    onSpoilerClicked = onSpoilerClicked,
                    onImageClicked = navigateToFullscreenImage,
                    onLinkClicked = directionToLinkDialog
                )
            },
            linkifyMask = 0,
            style = provideMarkDownTextStyle(color = MaterialTheme.colorScheme.onBackground),
            maxLines = if (maxSize) Int.MAX_VALUE else 3,
            onClick = { maxSize = !maxSize }
        )
        if (!maxSize) {
            TextButton(onClick = { maxSize = true }) {
                Text("Show More")
            }
        }
    }
}

// ── Appearance card (in bottom sheet) ─────────────────────────────────────────
@Composable
private fun AppearanceCard(node: MediaNode, navController: NavHostController) {
    Column(
        modifier = Modifier
            .width(90.dp)
            .clickable { navController.navigate("anime/${node.id}") }
    ) {
        Box(
            modifier = Modifier
                .size(90.dp, 120.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(gradientFor(node.id % gradientPool.size)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = node.coverImage.large,
                contentDescription = node.title.userPreferred,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (node.averageScore != 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(0.55f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("★ ${node.averageScore}", color = Color.White, fontSize = 9.sp)
                }
            }
        }
        Text(
            node.title.userPreferred ?: "—",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            modifier = Modifier.padding(top = 5.dp)
        )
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
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
    }
}

// ── Helpers ────────────────────────────────────────────────────────────────────
private fun initials(name: String?): String {
    if (name.isNullOrBlank()) return "?"
    return name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}

private fun formatFavourites(count: Int): String = when {
    count >= 1_000_000 -> "${"%.1f".format(count / 1_000_000f)}M"
    count >= 1_000     -> "${"%.1f".format(count / 1_000f)}k"
    else               -> count.toString()
}

private fun formatCharacterDate(date: Date?): String? {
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
