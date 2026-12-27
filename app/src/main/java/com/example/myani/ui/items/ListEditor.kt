package com.example.myani.ui.items

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.myani.R
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.SegmentedButton
import com.example.myani.ui.media.SegmentedButtonItem
import com.example.myani.utils.statusList
import com.example.type.ScoreFormat

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListEditor(
    media: MediaDetails,
    viewModel: AnimeDetailsViewModel,
    onDismiss: () -> Unit,
) {


    val listStatusTemp = remember {
        mutableStateOf(media.mediaListEntry?.status?.rawValue)
    }

    if (listStatusTemp.value.isNullOrEmpty())
        listStatusTemp.value = "PLANNING"


    val context = LocalContext.current

    val userScoring =
        UserPreferencesRepository(context.dataStore).userScoreFormat.collectAsState(initial = "POINT_10").value

    val savingState = viewModel.isSaving.collectAsState(initial = true)

    LaunchedEffect(viewModel) {
        viewModel.saveErrors.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    val isKeyboardVisible = WindowInsets.isImeVisible
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedIndex by rememberSaveable { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissed = { onDismiss() },
        windowInsets = WindowInsets(0, 0, 0, 0),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
    ) { dismiss ->

        if (!savingState.value) {
            dismiss()
        }

        BackHandler(enabled = true) {
            if (isKeyboardVisible) keyboardController?.hide()
            else dismiss()
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = {
                viewModel.cancel()
                dismiss()
            }) {
                Text(text = "Cancel")
            }

            Button(onClick = {
                viewModel.save()
            }) {
                Text(text = "Save")
            }
        }

        when (selectedIndex) {
            0 -> {
                ListSettingsSection(media = media, viewModel = viewModel)
            }

            1 -> {
                // Scrolls where the screen is too short for it, such as in landscape.
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    ListStatusSection(media = media, viewModel = viewModel)
                }
            }

            2 -> {
                ScoreView(
                    format = userScoringFormat(userScoring),
                    rating = media.mediaListEntry?.score,
                    onRatingChanged = {
                        when (userScoringFormat(userScoring)) {
                            ScoreFormat.POINT_10 -> it?.toInt()
                                ?.let { it1 -> viewModel.setScore10(it1) }

                            ScoreFormat.POINT_100 -> it?.toInt()
                                ?.let { it1 -> viewModel.setScore100(it1) }

                            ScoreFormat.POINT_10_DECIMAL -> it?.let { it1 ->
                                viewModel.setScore10Decimal(
                                    it1
                                )
                            }

                            ScoreFormat.POINT_5 -> it?.toInt()
                                ?.let { it1 -> viewModel.setScore5(it1) }

                            ScoreFormat.POINT_3 -> it?.toInt()
                                ?.let { it1 -> viewModel.setScore3(it1) }

                            else -> it?.toInt()?.let { it1 -> viewModel.setScore10(it1) }
                        }
                    }
                )
            }

        }

        SegmentedButton(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            items = listOf(
                SegmentedButtonItem(R.drawable.ic_setting, "Settings"),
                SegmentedButtonItem(R.drawable.bookmark_24, "Progress"),
                SegmentedButtonItem(R.drawable.star_24, "Rating")
            ),
            selectedItemIndex = selectedIndex,
            onItemSelected = { selectedIndex = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

    }
}


@Composable
fun ListSettingsSection(media: MediaDetails, viewModel: AnimeDetailsViewModel) {

    val deleteDialog = remember { mutableStateOf(false) }

    SwitchPreference(
        title = "Hide from status lists",
        preferenceValue = media.mediaListEntry?.hiddenFromStatusLists,
        icon = R.drawable.ic_non_visible,
        iconTint = LocalContentColor.current,
        iconPadding = PaddingValues(
            start = 16.dp,
            top = 16.dp,
            bottom = 16.dp
        ),
        onValueChange = { viewModel.setHiddenFromStatusList(it) },
    )
    SwitchPreference(
        title = "Private",
        preferenceValue = media.mediaListEntry?.private,
        icon = R.drawable.ic_lock,
        iconTint = LocalContentColor.current,
        iconPadding = PaddingValues(
            start = 16.dp,
            top = 16.dp,
            bottom = 16.dp
        ),
        onValueChange = { viewModel.setPrivate(it) },
    )
    if (media.mediaListEntry?.id != null) {
        OutlinedButton(
            onClick = { deleteDialog.value = true },
            shape = RoundedCornerShape(92.dp),
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Delete",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.Red
            )
        }
    }

    if (deleteDialog.value) {
        Dialog(onDismissRequest = { deleteDialog.value = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .wrapContentHeight()
                        .fillMaxWidth()
                        .padding(16.dp)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(text = "Are you sure you want to delete this media from your list?")

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewModel.delete()
                                deleteDialog.value = false
                            },
                            shape = RoundedCornerShape(92.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Red,
                                containerColor = Color.Transparent
                            ),
                            border = ButtonDefaults.outlinedButtonBorder(
                                enabled = true
                            )
                        ) {
                            Text(text = "Delete", color = Color.Red)
                        }

                        TextButton(onClick = { deleteDialog.value = false }) {
                            Text(text = "Cancel")
                        }

                    }
                }
            }
        }
    }

}

@Composable
fun ListStatusSection(
    media: MediaDetails,
    viewModel: AnimeDetailsViewModel,
) {
    var isDialogOpen by remember { mutableStateOf(false) }
    var customListsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedButton(
            onClick = { isDialogOpen = true },
            shape = RoundedCornerShape(92.dp),

            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = (media.mediaListEntry?.status ?: "PLANNING").toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        EditMediaProgressRow(
            label = if (media.type == "ANIME") "Episodes" else "Chapters",
            icon = if (media.type == "ANIME") R.drawable.ic_play_arrow else R.drawable.ic_chapter,
            progress = media.mediaListEntry?.progress,
            totalProgress = if (media.type == "ANIME") media.episodes else media.chapters,
            onValueChange = {
                when (media.type) {
                    "ANIME" -> {
                        viewModel.setProgress(it.toIntOrNull(), media.episodes)
                    }

                    "MANGA" -> {
                        viewModel.setProgress(it.toIntOrNull(), media.chapters)
                    }
                }
            },
            onMinusClick = {
                when (media.type) {
                    "ANIME" -> {
                        viewModel.setProgressMinus(media.episodes)
                    }

                    "MANGA" -> {
                        viewModel.setProgressMinus(media.chapters)

                    }
                }
            },
            onPlusClick = {
                when (media.type) {
                    "ANIME" -> {
                        viewModel.setProgressPlus(media.episodes)
                    }

                    "MANGA" -> {
                        viewModel.setProgressPlus(media.chapters)
                    }
                }
            }
        )

        if (media.type == "MANGA") {
            EditMediaProgressRow(
                label = "Volumes",
                icon = R.drawable.bookmark_24,
                progress = media.mediaListEntry?.progressVolumes,
                totalProgress = media.volumes,
                onValueChange = { viewModel.changeVolumeProgress(it.toIntOrNull(), media.volumes) },
                onMinusClick = {
                    viewModel.changeVolumeProgress(
                        media.mediaListEntry?.progressVolumes?.minus(1),
                        media.volumes
                    )
                },
                onPlusClick = {
                    viewModel.changeVolumeProgress(
                        media.mediaListEntry?.progressVolumes?.plus(1),
                        media.volumes
                    )
                }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
                .height(48.dp)
                .clickable {
                    customListsDialog = true
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = "Custom Lists")
            Text(text = "Custom lists",color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        EntryDatesAndNotes(
            entry = media.mediaListEntry,
            onStartedAt = viewModel::setStartedAt,
            onCompletedAt = viewModel::setCompletedAt,
            onNotes = viewModel::setNotes
        )

        if (isDialogOpen) {
            StatusSelectionDialog(
                statuses = statusList,
                selectedStatus = media.mediaListEntry?.status,
                onStatusSelected = { newStatus ->
                    println("Selected status: $newStatus")
                    viewModel.setStatus(newStatus)
                    isDialogOpen = false
                },
                onDismiss = { isDialogOpen = false }
            )
        }

        if (customListsDialog) {
            CustomListDialog(
                onDismiss = { customListsDialog = false },
                customLists = media.mediaListEntry?.customLists,
                changeCustomListEntry = { list, value ->
                    viewModel.changeCustomListEntry(list, value)
                }
            )
        }
    }
}
