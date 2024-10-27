package com.example.myani.ui.character

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.Character
import com.example.myani.data.response.MediaNode
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.helper.formatNumber
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.media.OverviewItem
import com.example.myani.utils.ContextUtils.openActionView
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.regex.Pattern


@SuppressLint("UnrememberedMutableState")
@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onBackPress: () -> Unit,
    viewModel: CharacterDetailViewModel = viewModel(),
    navController: NavHostController,
    apolloClient: ApolloClient,
) {

    val fetchCharacter = remember(characterId) {
        {viewModel.fetchCharacterDetails(characterId)}
    }

    LaunchedEffect(fetchCharacter) {
        fetchCharacter()
    }

    val characterState by viewModel.uiState.collectAsState()

    val character by derivedStateOf { characterState.characterDetails }
    val isLoading by derivedStateOf { characterState.isLoading }

    CharacterDetailContent(
        characterDetails = character,
        isLoading = isLoading,
        onBackPress = onBackPress,
        navController = navController,
        apolloClient = apolloClient
    )
}

@Composable
fun CharacterDetailContent(
    characterDetails: Character?,
    isLoading: Boolean,
    onBackPress: () -> Unit,
    navController: NavHostController,
    apolloClient: ApolloClient
) {

    var showFullscreenImage by remember { mutableStateOf(false) }
    var showFullScreenImageLink by remember { mutableStateOf("") }
    var directionToLink by remember { mutableStateOf(false) }
    var selectedLink by remember { mutableStateOf("") }

    if (isLoading) {
        LoadingScreen()
    } else if (characterDetails != null) {
        Box(modifier = Modifier
            .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                item { TopBars(characterDetails, onBackPress, apolloClient) }
                item { CharacterHeader(characterDetails) }
                item { CharacterInfo(characterDetails) }
                item {
                    CharacterDescription(characterDetails.description, navigateToFullscreenImage = {
                        showFullscreenImage = true
                        showFullScreenImageLink = it
                    }, directionToLinkDialog = {
                        selectedLink = it
                        directionToLink = true
                    })
                }
                item { CharacterMediaAppearances(characterDetails.media, navController) }
            }
        }
    } else {
        ErrorScreen()
    }
    if (showFullscreenImage) {
        FullscreenImageViewer(
            imageUrl = showFullScreenImageLink,
            onDismiss = { showFullscreenImage = false }
        )
    }

    if (directionToLink) {
        LinkDirectDialog(
            selectedLink = selectedLink,
            onDismiss = { directionToLink = false }
        )
    }
}
@Composable
fun ErrorScreen() {
    Text("Error loading anime details")
}

@Composable
fun TopBars(
    characterDetails: Character?,
    onBackPress: () -> Unit,
    apolloClient: ApolloClient
) {
    var isFavorite by remember { mutableStateOf(characterDetails?.isFavourite) }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(top = 40.dp, start = 8.dp)
                .align(Alignment.TopStart)
        ) {
            IconButton(onClick = { onBackPress() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go Back",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Row (modifier = Modifier
            .padding(top = 40.dp, end = 8.dp)
            .align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ){
            if (characterDetails != null) {
                Text(text = formatNumber(characterDetails.favourites.toString()), color = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = {
                if (isFavorite != null) {
                    characterDetails?.let {
                        CoroutineScope(Dispatchers.IO).launch {
                            it.id?.let { it1 -> if (toggleAnimeFavorite(apolloClient, it1, "CHARACTER")) isFavorite = !isFavorite!!}
                        }
                    }
                }
            }, modifier = Modifier.size(20.dp)) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite == true) Color.Red else MaterialTheme.colorScheme.tertiary
                )
            }
            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, characterDetails?.siteUrl)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share image"))
            }) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CharacterHeader(
    characterDetails: Character?,
) {

    var showFullscreen by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .fillMaxWidth()
    ) {

        Row(modifier = Modifier
            .padding(12.dp)
            .padding(top = 8.dp)) {
            if (characterDetails != null) {
                AsyncImage(
                    model = characterDetails.image?.large,
                    contentDescription = "Character Image",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .scale(1.5f)
                        .padding(start = 16.dp, top = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showFullscreen = true },
                )
                Spacer(modifier = Modifier.width(32.dp))
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                ) {
                    Text(
                        text = characterDetails.name?.userPreferred ?: "",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = characterDetails.name?.native ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }

    if (showFullscreen) {
        FullscreenImageViewer(
            imageUrl = characterDetails?.image?.large ?: "",
            onDismiss = { showFullscreen = false }
        )
    }

}

@Composable
fun CharacterInfo(characterDetails: Character?) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        OverviewItem("Gender", characterDetails?.gender ?: "Unknown")
        OverviewItem("Age", characterDetails?.age ?: "Unknown")
        OverviewItem("Blood Type", characterDetails?.bloodType ?: "Unknown")
        OverviewItem(
            label = "Date of Birth",
            value = if (characterDetails?.birthday?.day == 0) "Unknown" else "${characterDetails?.birthday?.day}/${if (characterDetails?.birthday?.month != 0) characterDetails?.birthday?.month else "Unknown"}/${if (characterDetails?.birthday?.year != 0) characterDetails?.birthday?.year else "Unknown"}"
        )
    }
}

@Composable
fun CharacterDescription(
    description: String?,
    navigateToFullscreenImage: (String) -> Unit = {},
    directionToLinkDialog: (String) -> Unit = {},
) {

    val maxSize = remember {
        mutableStateOf(false)
    }

    var spoilerText by remember { mutableStateOf<String?>(null) }

    spoilerText?.let {
        SpoilerDialog(
            text = it,
            onDismiss = {
                spoilerText = null
            }
        )
    }

    if(!description.isNullOrEmpty()) {
        val context = LocalContext.current
        Column(modifier = Modifier
            .padding(16.dp)
            .animateContentSize()
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    painter = painterResource(id = R.drawable.ic_copy),
                    contentDescription = "Copy",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            copyToClipboard(context, description)
                        }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                MarkdownText(
                    markdown = description.formatCompatibleMarkdown(),
                    linkColor = Color.Blue,
                    onLinkClicked = { link ->
                        link.onMarkdownLinkClicked(
                            onSpoilerClicked = { spoilerText = it },
                            onImageClicked = { navigateToFullscreenImage(it) },
                            onLinkClicked = { directionToLinkDialog(it) }
                        )
                    },
                    color = MaterialTheme.colorScheme.onBackground,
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
    }
}

@Composable
fun SpoilerDialog(
    text: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Spoiler") },
        text = {
            MarkdownText(
                markdown = text.formatCompatibleMarkdown(),
                linkColor = Color.Blue,
                onLinkClicked = { link ->
                    link.onMarkdownLinkClicked(
                        onSpoilerClicked = { onDismiss() },
                        onImageClicked = {},
                        onLinkClicked = {}
                    )
                },
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        confirmButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Close")
            }
        }
    )
}

@Composable
fun LinkDirectDialog(
    selectedLink: String,
    onDismiss: () -> Unit,
) {

    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Open Link") },
        text = {
            Column {
                Text("Would you like to open this link?")
                Text(
                    text = selectedLink,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    context.openActionView(selectedLink)
                }
            ) {
                Text("Open")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}


@SuppressLint("MutableCollectionMutableState")
@Composable
fun SpoilerText(
    text: String,
    spoilerStartTag: String = "~!",
    spoilerEndTag: String = "!~",
    hiddenText: String = "Spoiler",
    maxLines: Int = 5,
) {
    var isExpanded by remember { mutableStateOf(false) }
    var selectedSpoiler by remember { mutableStateOf<String?>(null) }
    var selectedLink by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Updated regex patterns
    val spoilerRegex = "(?s)${Pattern.quote(spoilerStartTag)}(.*?)${Pattern.quote(spoilerEndTag)}".toRegex()
    val labelRegex = "__(.+?):__".toRegex()
    val linkRegex = "\\[(.+?)]\\((https?://\\S+)\\)".toRegex()
    val boldRegex = "\\*\\*(.+?)\\*\\*".toRegex()
    val matches = spoilerRegex.findAll(text)

    val context = LocalContext.current

    val textColor = MaterialTheme.colorScheme.onBackground
    val linkColor = MaterialTheme.colorScheme.primary

    val annotatedText = buildAnnotatedString {
        var currentIndex = 0
        withStyle(style = SpanStyle(color = textColor)) {
            matches.forEachIndexed { index, match ->
                // Process text before the spoiler
                val beforeSpoiler = text.substring(currentIndex, match.range.first)
                appendStyledText(beforeSpoiler, labelRegex, linkRegex, boldRegex, linkColor)

                // Annotate the spoiler text
                val spoilerContent = match.groupValues[1]
                pushStringAnnotation(
                    tag = "spoiler",
                    annotation = spoilerContent
                )
                withStyle(
                    style = SpanStyle(
                        color = Color.Blue,
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(hiddenText)
                }
                pop()

                // Update the current index
                currentIndex = match.range.last + 1
            }

            // Add remaining text after the last spoiler
            if (currentIndex < text.length) {
                appendStyledText(text.substring(currentIndex), labelRegex, linkRegex, boldRegex, linkColor)
            }
        }
    }

    Column {
        ClickableText(
            text = annotatedText,
            style = TextStyle(fontSize = 16.sp),
            maxLines = if (isExpanded) Int.MAX_VALUE else maxLines,
            overflow = TextOverflow.Ellipsis,
            onClick = { offset ->
                annotatedText.getStringAnnotations("spoiler", offset, offset).firstOrNull()?.let { annotation ->
                    selectedSpoiler = annotation.item
                } ?: annotatedText.getStringAnnotations("link", offset, offset).firstOrNull()?.let { annotation ->
                    // Instead of opening directly, store the link info for the dialog
                    val linkText = linkRegex.find(text)?.groupValues?.get(1) ?: "Link"
                    selectedLink = Pair(linkText, annotation.item)
                } ?: run {
                    // If click is not on a spoiler or link, toggle expand/collapse
                    isExpanded = !isExpanded
                }
            }
        )

        if (!isExpanded && maxLines < Int.MAX_VALUE && annotatedText.text != "No Description Available") {
            TextButton(onClick = { isExpanded = true }) {
                Text("Show More")
            }
        }
    }

    // Spoiler Dialog
    if (selectedSpoiler != null) {
        AlertDialog(
            onDismissRequest = { selectedSpoiler = null },
            title = { Text("Spoiler") },
            text = {
                Text(
                    buildAnnotatedString {
                        appendStyledText(selectedSpoiler!!, labelRegex, linkRegex, boldRegex, linkColor)
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedSpoiler = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Link Dialog
    if (selectedLink != null) {
        AlertDialog(
            onDismissRequest = { selectedLink = null },
            title = { Text("Open Link") },
            text = {
                Column {
                    Text("Would you like to open this link?")
                    Text(
                        text = selectedLink!!.first,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = selectedLink!!.second,
                        style = TextStyle(
                            color = linkColor,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        context.openActionView(selectedLink!!.second)
                        selectedLink = null
                    }
                ) {
                    Text("Open")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedLink = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

fun AnnotatedString.Builder.appendStyledText(
    text: String,
    labelRegex: Regex,
    linkRegex: Regex,
    boldRegex: Regex,
    linkColor: Color
) {
    var lastIndex = 0

    fun appendTextUntil(endIndex: Int) {
        if (lastIndex < endIndex) {
            val remainingText = text.substring(lastIndex, endIndex)
            // Process bold text in the remaining text
            var boldLastIndex = 0
            val boldMatches = boldRegex.findAll(remainingText)

            for (boldMatch in boldMatches) {
                // Append text before bold
                append(remainingText.substring(boldLastIndex, boldMatch.range.first))

                // Append bold text
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(boldMatch.groupValues[1])
                }

                boldLastIndex = boldMatch.range.last + 1
            }

            // Append any remaining text after last bold match
            if (boldLastIndex < remainingText.length) {
                append(remainingText.substring(boldLastIndex))
            }
        }
    }

    // Process labels
    for (labelMatch in labelRegex.findAll(text)) {
        appendTextUntil(labelMatch.range.first)

        val labelText = labelMatch.groupValues[1].removeSuffix(":")
        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
            append(labelText)
        }
        append(": ")

        lastIndex = labelMatch.range.last + 1
    }

    // Process links
    for (linkMatch in linkRegex.findAll(text)) {
        appendTextUntil(linkMatch.range.first)

        val (linkText, linkUrl) = linkMatch.destructured
        pushStringAnnotation("link", linkUrl)
        withStyle(style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)) {
            append(linkText)
        }
        pop()

        lastIndex = linkMatch.range.last + 1
    }

    // Append any remaining text
    appendTextUntil(text.length)
}

@Composable
fun CharacterMediaAppearances(
    mediaNodes: List<MediaNode>,
    navController: NavHostController,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Appearances",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mediaNodes) { node ->
                MediaAppearanceItem(node, navController)
            }
        }
    }
}

@Composable
fun MediaAppearanceItem(
    node: MediaNode,
    navController: NavHostController,
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150), label = ""
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 5.dp,
        animationSpec = tween(durationMillis = 150), label = ""
    )

    Card(
        modifier = Modifier
            .size(width = 148.dp, height = 210.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shadowElevation = elevation.toPx()
            }
            .detectPressAndNavigate(onPress = { isPressed = true },
                onRelease = { isPressed = false }) {
                navigateToAnimeDetails(node.id, navController)
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(node.coverImage.large)
                        .crossfade(true)
                        .build(),
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                            startY = 100f
                        )
                    )
            )

            // Title and Score
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = node.title.userPreferred ?: "",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (node.averageScore != 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color.Yellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${node.averageScore}%",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                        )
                    }
                }
            }
        }
    }
}
