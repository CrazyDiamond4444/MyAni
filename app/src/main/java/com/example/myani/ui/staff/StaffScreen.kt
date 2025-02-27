package com.example.myani.ui.staff

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffCharactersCharacter
import com.example.myani.data.response.StaffDetails
import com.example.myani.data.response.StaffMedia
import com.example.myani.data.response.StaffMediaNode
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.formatNumber
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.character.ErrorScreen
import com.example.myani.ui.media.ButtonInfo
import com.example.myani.ui.media.OverviewItem
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun StaffScreen(
    staffId: Int,
    onBackPress: () -> Unit,
    viewModel: StaffDetailViewModel = viewModel(),
    navController: NavHostController,
    apolloClient: ApolloClient,
) {
    val fetchStaff = remember(staffId) {
        {
            viewModel.fetchStaffDetails(staffId)
        }
    }
    val fetchStaffCharacters = remember(staffId) {
        { viewModel.fetchStaffCharacters(staffId) }
    }
    val fetchStaffMedia = remember(staffId) {
        { viewModel.fetchStaffMedia(staffId) }
    }

    LaunchedEffect(staffId) {
        fetchStaff()
    }

    val staffState by viewModel.uiState.collectAsState()

    StaffDetailContent(
        staffState = staffState,
        onBackPress = onBackPress,
        navController = navController,
        apolloClient = apolloClient
    )
}

@Composable
fun StaffDetailContent(
    staffState: StaffUIState,
    onBackPress: () -> Unit,
    navController: NavHostController,
    apolloClient: ApolloClient,
) {
    var directionToLink by remember { mutableStateOf(false) }
    var selectedLink by remember { mutableStateOf("") }

    // Track which content to show
    var showVoiceActings by remember { mutableStateOf(false) }
    var showOther by remember { mutableStateOf(false) }

    if (staffState.isLoading) {
        LoadingScreen()
    } else if (staffState.staffDetails != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                item { TopBarsStaff(staffState.staffDetails, onBackPress, apolloClient) }
                item {
                    StaffHeader(
                        staffDetails = staffState.staffDetails,
                        onShowVoice = {
                            showVoiceActings = true
                            showOther = false
                        },
                        onShowOther = {
                            showVoiceActings = false
                            showOther = true
                        }
                    )
                }
                item { StaffInfo(staffState.staffDetails) }
                item {
                    StaffDescription(staffState.staffDetails.description, directionToLinkDialog = {
                        selectedLink = it
                        directionToLink = true
                    })
                }

                // Display staff media or characters based on button selection
                when {
                    showVoiceActings && staffState.staffCharacters != null -> {
                        item {
                            Text(
                                text = "Voice Acting Roles",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        item { StaffCharactersSection(staffState.staffCharacters, navController) }
                    }
                    showOther && staffState.staffMedia != null -> {
                        item {
                            Text(
                                text = "Other Works",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        item { StaffMediaSection(staffState.staffMedia, navController) }
                    }
                }
            }
        }
    } else {
        ErrorScreen()
    }

    if (directionToLink) {
        LinkDirectDialog(
            selectedLink = selectedLink,
            onDismiss = { directionToLink = false }
        )
    }
}


@Composable
fun TopBarsStaff(staffDetails: StaffDetails, onBackPress: () -> Unit, apolloClient: ApolloClient) {
    var isFavorite by remember { mutableStateOf(staffDetails.isFavourite) }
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
        Row(
            modifier = Modifier
                .padding(top = 40.dp, end = 8.dp)
                .align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatNumber(staffDetails.favourites.toString()),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = {
                staffDetails.let {
                    CoroutineScope(Dispatchers.IO).launch {
                        it.id.let { it1 ->
                            if (toggleAnimeFavorite(
                                    apolloClient,
                                    it1,
                                    "STAFF"
                                )
                            ) isFavorite = !isFavorite
                        }
                    }
                }
            }, modifier = Modifier.size(20.dp)) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.tertiary
                )
            }
            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, staffDetails.siteUrl)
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
fun StaffHeader(staffDetails: StaffDetails, onShowVoice: () -> Unit, onShowOther: () -> Unit) {

    var showFullscreen by remember { mutableStateOf(false) }

    val buttons = listOf(
        ButtonInfo(painterResource(id = R.drawable.ic_voice), "voice actings"),
        ButtonInfo(painterResource(id = R.drawable.ic_film), "other")
    )

    val onShowVoiceBool = remember { mutableStateOf(false) }
    val onShowOtherBool = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .padding(top = 8.dp)
        ) {
            AsyncImage(
                model = staffDetails.image.large,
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
                    text = staffDetails.name.userPreferred,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = staffDetails.name.native,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    buttons.forEachIndexed { index, buttonInfo ->
                        key(index) {
                            AnimatedButton(
                                buttonInfo,
                                index,
                                onShowVoice,
                                onShowOther
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullscreen) {
        FullscreenImageViewer(
            imageUrl = staffDetails.image.large,
            onDismiss = { showFullscreen = false }
        )
    }
}

@Composable
fun StaffInfo(staffDetails: StaffDetails) {
    Column(modifier = Modifier.padding(16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))

        OverviewItem("Gender", staffDetails.gender)
        OverviewItem("Age", if (staffDetails.age == 0) "Unknown" else staffDetails.age.toString())
        OverviewItem("Blood Type", staffDetails.bloodType)
        OverviewItem("Home Town", staffDetails.homeTown)
        OverviewItem(
            "Date of Birth",
            if (staffDetails.dateOfBirth.day == 0) "Unknown" else "${staffDetails.dateOfBirth.day}/${staffDetails.dateOfBirth.month}/${staffDetails.dateOfBirth.year}"
        )
        OverviewItem(
            "Date of Death",
            if (staffDetails.dateOfDeath.day == 0) "Unknown" else "${staffDetails.dateOfDeath.day}/${staffDetails.dateOfDeath.month}/${staffDetails.dateOfDeath.year}"
        )
    }

}

@Composable
fun StaffDescription(description: String?, directionToLinkDialog: (String) -> Unit) {
    if (!description.isNullOrEmpty()) {

        val maxSize = remember {
            mutableStateOf(false)
        }

        val context = LocalContext.current
        Column(
            modifier = Modifier
                .padding(16.dp)
                .animateContentSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

            MarkdownText(
                markdown = description.formatCompatibleMarkdown(),
                linkColor = Color.Blue,
                onLinkClicked = { link ->
                    directionToLinkDialog(link)
                },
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

}


@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun AnimatedButton(
    buttonInfo: ButtonInfo,
    index: Int,
    onShowVoice: () -> Unit,
    onShowOther: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val offsetX by animateFloatAsState(
        targetValue = if (visible) 0f else 100f,
        animationSpec = tween(durationMillis = 360, delayMillis = index * 80, easing = EaseOutBack),
        label = ""
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .offset(x = offsetX.dp)
            .size(36.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
    ) {
        IconButton(
            onClick = {
                when(buttonInfo.contentDescription) {
                    "voice actings" -> onShowVoice()
                    "other" -> onShowOther()
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            when (buttonInfo.icon) {
                is ImageVector -> Icon(
                    imageVector = buttonInfo.icon,
                    contentDescription = buttonInfo.contentDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
                is Painter -> Icon(
                    painter = buttonInfo.icon,
                    contentDescription = buttonInfo.contentDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


@Composable
fun StaffCharactersSection(staffCharacters: StaffCharacters, navController: NavHostController) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (staffCharacters.edges.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                items(staffCharacters.edges.size) { index ->
                    val edge = staffCharacters.edges[index]
                    edge.characters.forEach { character ->
                        CharacterItem(
                            character = character,
                            mediaTitle = edge.node.title.toString(),
                            onClick = {
                                character.id.let { characterId ->
                                    navController.navigate("character_details/$characterId")
                                }
                            }
                        )
                    }
                }
            }

            staffCharacters.pageInfo.let { pageInfo ->
                if (pageInfo.hasNextPage) {
                    TextButton(
                        onClick = { /* Implement pagination if needed */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            "Show More",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No voice acting roles found",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun CharacterItem(
    character: StaffCharactersCharacter,
    mediaTitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = character.image.medium,
            contentDescription = character.name,
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = character.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = mediaTitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}


@Composable
fun StaffMediaSection(staffMedia: StaffMedia, navController: NavHostController) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (staffMedia.edges.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                items(staffMedia.edges.size) { index ->
                    val edge = staffMedia.edges[index]
                    MediaItem(
                        media = edge.node,
                        staffRole = edge.staffRole,
                        onClick = {
                            // Navigate to media details screen
                            navController.navigate("media_details/${edge.node.id}")
                        }
                    )
                }
            }

            // Show pagination info if available
            staffMedia.pageInfo.let { pageInfo ->
                if (pageInfo.hasNextPage) {
                    TextButton(
                        onClick = { /* Implement pagination if needed */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            "Show More",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No other works found",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun MediaItem(
    media: StaffMediaNode,
    staffRole: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.height(200.dp)) {
            AsyncImage(
                model = media.coverImage.large,
                contentDescription = media.title.userPreferred,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            )

            // Score badge
            media.averageScore?.let {
                if (it > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${media.averageScore}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = media.title.userPreferred ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = staffRole,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )

        // Format badge
        Text(
            text = media.format,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .padding(top = 4.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}