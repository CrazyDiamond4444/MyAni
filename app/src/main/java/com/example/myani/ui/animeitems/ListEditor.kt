package com.example.myani.ui.animeitems

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.myani.R
import com.example.myani.data.model.maxValue
import com.example.myani.data.model.smileyIcon
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.helper.NameBooleanPair
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.SegmentedButton
import com.example.myani.ui.media.SegmentedButtonItem
import com.example.myani.utils.NumberUtils.format
import com.example.myani.utils.NumberUtils.toDoubleLocaleInvariant
import com.example.myani.utils.UNKNOWN_CHAR
import com.example.myani.utils.statusList
import com.example.type.MediaListStatus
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

    val isKeyboardVisible = WindowInsets.isImeVisible
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedIndex by rememberSaveable { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissed = { onDismiss() },
        windowInsets = WindowInsets(0, 0, 0, 0),
        sheetState = rememberModalBottomSheetState(),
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
                viewModel.setStatus(listStatusTemp.value!!)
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
                ListStatusSection(media = media, viewModel = viewModel)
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

fun userScoringFormat(s: String?): ScoreFormat {
    return when (s) {
        "POINT_10" -> ScoreFormat.POINT_10
        "POINT_10_DECIMAL" -> ScoreFormat.POINT_10_DECIMAL
        "POINT_5" -> ScoreFormat.POINT_5
        "POINT_3" -> ScoreFormat.POINT_3
        else -> ScoreFormat.POINT_10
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


        if (isDialogOpen) {
            StatusSelectionDialog(
                statuses = statusList,
                selectedStatus = media.mediaListEntry?.status,
                onStatusSelected = { newStatus ->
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

@Composable
fun CustomListDialog(onDismiss: () -> Unit, customLists: List<NameBooleanPair>?, changeCustomListEntry: (String, Boolean) -> Unit) {
    if(!customLists.isNullOrEmpty()) {
        Dialog(onDismissRequest = { onDismiss() }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .animateContentSize(),
                ) {
                    Text(text = "Custom Lists", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    customLists.forEach {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
                                changeCustomListEntry(it.name.toString(), it.value?.not() != false)
                            }) {
                                RadioButton(
                                    selected = it.value == true,
                                    onClick = {
                                        changeCustomListEntry(it.name.toString(),
                                            it.value?.not() != false
                                        )
                                    }
                                )
                                Spacer(modifier = Modifier.width(16.dp))

                                Text(text = it.name.toString())

                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { onDismiss() }, modifier = Modifier.align(Alignment.End)) {
                        Text(text = "Close")
                    }
                }
            }
        }
    }
    else {
        Toast.makeText(LocalContext.current, "No Custom Lists", Toast.LENGTH_SHORT).show()
        onDismiss()
    }
}

@Composable
fun StatusSelectionDialog(
    statuses: List<String>,
    selectedStatus: MediaListStatus?,
    onStatusSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                statuses.forEach { status ->
                    StatusCard(
                        status = status,
                        isSelected = selectedStatus?.rawValue == status,
                        onSelected = { onStatusSelected(status) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { onDismiss() },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    status: String,
    isSelected: Boolean,
    onSelected: () -> Unit,
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onSelected,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = status,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor
            )

        }
    }
}


@Composable
fun SwitchPreference(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    preferenceValue: Boolean?,
    @DrawableRes icon: Int? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconPadding: PaddingValues = PaddingValues(16.dp),
    onValueChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onValueChange(preferenceValue?.not() == true)
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = title,
                    modifier = Modifier.padding(iconPadding),
                    tint = iconTint
                )
            } else {
                Spacer(
                    modifier = Modifier
                        .padding(iconPadding)
                        .size(24.dp)
                )
            }

            Column(
                modifier = if (subtitle != null)
                    Modifier.padding(16.dp)
                else Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 14.sp
                    )
                }
            }//: Column
        }//: Row

        Switch(
            checked = preferenceValue == true,
            onCheckedChange = {
                onValueChange(it)
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }//: Row
}

@Composable
fun ScoreView(
    format: ScoreFormat,
    rating: Double?,
    onRatingChanged: (Double?) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (format) {
        ScoreFormat.POINT_10_DECIMAL,
        ScoreFormat.POINT_100,
            -> {
            RatingView(
                maxValue = format.maxValue(),
                modifier = modifier,
                showIcon = true,
                rating = rating,
                showAsDecimal = format == ScoreFormat.POINT_10_DECIMAL,
                onRatingChanged = onRatingChanged
            )
        }

        ScoreFormat.POINT_10 -> {
            SliderRatingView(
                modifier = modifier,
                value = rating?.toFloat(),
                onRatingChanged = onRatingChanged
            )
        }

        ScoreFormat.POINT_5 -> {
            FiveStarRatingView(
                modifier = modifier,
                rating = rating ?: 0.0,
                onRatingChanged = onRatingChanged
            )
        }

        ScoreFormat.POINT_3 -> {
            SmileyRatingView(
                modifier = modifier,
                rating = rating ?: 0.0,
                onRatingChanged = onRatingChanged
            )
        }

        else -> {}
    }
}

@SuppressLint("DefaultLocale", "UnusedBoxWithConstraintsScope")
@Composable
fun SliderRatingView(modifier: Modifier, value: Float?, onRatingChanged: (Double?) -> Unit) {

    var sliderValue by remember { mutableFloatStateOf(value ?: 0.0f) }
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Slider(
                value = sliderValue,
                onValueChange = { newValue ->
                    sliderValue = newValue
                    onRatingChanged(newValue.toDouble())
                },
                valueRange = 0f..10f,
                steps = 9,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = when (value?.toInt() == 0 || value == null) {
                    true -> {
                        SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.surfaceVariant,
                            activeTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f),
                            activeTickColor = MaterialTheme.colorScheme.surfaceVariant,
                            inactiveTickColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    false -> {
                        SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                        )
                    }
                },
            )


            // Label below thumb
            if (sliderValue > 0) {
                val sliderWidth =
                    with(density) { maxWidth.toPx() - 16.dp.toPx() } // Account for horizontal padding
                val thumbOffset = (sliderValue / 10f) * sliderWidth

                Text(
                    text = String.format("%.0f", sliderValue),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (thumbOffset - with(density) { 12.dp.toPx() }).toInt(),
                                y = with(density) { 32.dp.toPx() }.toInt() // Position text below slider
                            )
                        }
                )
            }
        }
    }
}


@Composable
fun RatingView(
    maxValue: Double,
    modifier: Modifier = Modifier,
    label: String = "",
    showIcon: Boolean = false,
    rating: Double? = null,
    showAsDecimal: Boolean = false,
    decimalLength: Int = if (showAsDecimal) 1 else 0,
    increments: Double = if (showAsDecimal) 0.5 else 1.0,
    onRatingChanged: (Double?) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var ratingString by remember(rating) {
        mutableStateOf(rating?.format(decimalLength).orEmpty())
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            Icon(
                painter = painterResource(R.drawable.star_24),
                contentDescription = "Score",
                modifier = modifier.padding(end = 12.dp),
            )
        } else {
            Spacer(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(24.dp)
            )
        }
        BasicTextField(
            value = ratingString,
            onValueChange = { value ->
                if (value.isEmpty()) {
                    ratingString = value
                    onRatingChanged(null)
                } else if (value.endsWith('.')) {
                    ratingString = value
                } else {
                    val doubleValue = value.toDoubleLocaleInvariant()
                    if (doubleValue != null) {
                        val doubleValueRoundedString = doubleValue.format(decimalLength)
                        val doubleValueRounded = doubleValueRoundedString?.toDoubleLocaleInvariant()
                        if (doubleValueRounded != null && doubleValueRounded <= maxValue) {
                            ratingString = doubleValueRoundedString
                            onRatingChanged(doubleValueRounded)
                        }
                    }
                }
            },
            modifier = Modifier.width(IntrinsicSize.Min),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textIndent = TextIndent(firstLine = 2.sp)
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ratingString.isEmpty()) {
                        Text(
                            text = UNKNOWN_CHAR,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )
        Text(
            text = "/${maxValue.format(decimalLength = 0)} $label",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val newValue = (rating ?: 0.0) - increments
                if (newValue >= 0) onRatingChanged(newValue)
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.remove_24),
                contentDescription = "Minus One"
            )
        }
        FilledTonalIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val newValue = (rating ?: 0.0) + increments
                if (newValue <= maxValue) onRatingChanged(newValue)
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.add_24),
                contentDescription = "Plus One"
            )
        }
    }
}

@Composable
fun FiveStarRatingView(
    modifier: Modifier = Modifier,
    rating: Double = 0.0,
    onRatingChanged: (Double) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRatingChanged(
                        if (rating.toInt() == i) 0.0 else i.toDouble()
                    )
                }
            ) {
                Icon(
                    painter = painterResource(
                        if (rating >= i) R.drawable.star_filled_24
                        else R.drawable.star_24
                    ),
                    contentDescription = "star$i",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SmileyRatingView(
    modifier: Modifier = Modifier,
    rating: Double,
    onRatingChanged: (Double) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (rateInt in 1..3) {
            val rate = rateInt.toDouble()
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRatingChanged(
                        if (rating == rate) 0.0 else rate
                    )
                }
            ) {
                Icon(
                    painter = painterResource(rateInt.smileyIcon(filled = rating == rate)),
                    contentDescription = "smile$rateInt",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}