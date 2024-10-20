package com.example.myani.ui.animeitems

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.myani.R
import com.example.myani.data.model.maxValue
import com.example.myani.data.model.smileyIcon
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.helper.colorFromString
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.utils.NumberUtils.format
import com.example.myani.utils.NumberUtils.toDoubleLocaleInvariant
import com.example.myani.utils.UNKNOWN_CHAR
import com.example.myani.utils.statusList
import com.example.type.ScoreFormat

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListEditor(
    media: MediaDetails,
    viewModel: AnimeDetailsViewModel,
    onDismiss: () -> Unit
) {


    val listStatusTemp = remember {
        mutableStateOf(media.mediaListEntry?.status)
    }

    if (listStatusTemp.value.isNullOrEmpty())
        listStatusTemp.value = "PLANNING"


    val context = LocalContext.current

    val userScoring = UserPreferencesRepository(context.dataStore).userScoreFormat.collectAsState(initial = "POINT_10").value

    val savingState = viewModel.isSaving.collectAsState(initial = false)

    val isKeyboardVisible = WindowInsets.isImeVisible
    val keyboardController = LocalSoftwareKeyboardController.current

    ModalBottomSheet(
        onDismissed = { onDismiss() },
        windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false,
            securePolicy = SecureFlagPolicy.Inherit,
            isFocusable = true
        ),
    ) { dismiss ->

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
                if (!savingState.value) {
                    dismiss()
                }
            }) {
                Text(text = "Save")
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = media.title.userPreferred.toString(),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = if (colorFromString(media.coverImage.color.toString()) == Color.Gray) Color.White else colorFromString(
                    media.coverImage.color.toString()
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            CompactFilterSection2(title = "Status", options = statusList, selectedOption = listStatusTemp.value!!) {
                listStatusTemp.value = it
            }
            Spacer(modifier = Modifier.height(8.dp))

            EditMediaProgressRow(
                label = if (media.type == "ANIME") "Episodes" else "Chapters",
                icon = if (media.type == "ANIME") R.drawable.ic_play_arrow else R.drawable.ic_chapter,
                progress = media.mediaListEntry?.progress,
                totalProgress = if(media.type == "ANIME") media.episodes else media.chapters,
                onValueChange = {
                    when(media.type) {
                        "ANIME" -> {
                            viewModel.setProgress(it.toIntOrNull(), media.episodes)
                        }
                        "MANGA" -> {
                            viewModel.setProgress(it.toIntOrNull(), media.chapters)
                        }
                    }
                },
                onMinusClick = {
                    when(media.type) {
                        "ANIME" -> {
                            viewModel.setProgressMinus(media.episodes)
                        }
                        "MANGA" -> {
                            viewModel.setProgressMinus(media.chapters)

                        }
                    }
                },
                onPlusClick = {
                    when(media.type) {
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
                    modifier = Modifier.padding(end = 16.dp, top = 8.dp),
                    totalProgress = media.volumes,
                    onValueChange = { viewModel.changeVolumeProgress(it.toIntOrNull(), media.volumes) },
                    onMinusClick = {
                        viewModel.changeVolumeProgress(media.mediaListEntry?.progressVolumes?.minus(1), media.volumes)
                    },
                    onPlusClick = {
                        viewModel.changeVolumeProgress(media.mediaListEntry?.progressVolumes?.plus(1), media.volumes)
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))

            // Score
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ScoreView(
                    format = ScoreFormat.safeValueOf(userScoring.toString()),
                    rating = media.mediaListEntry?.score,
                    onRatingChanged = { viewModel.onChangeScore(it) }
                )
            }
        }
    }
}

@Composable
fun ScoreView(
    format: ScoreFormat,
    rating: Double?,
    onRatingChanged: (Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    when (format) {
        ScoreFormat.POINT_10,
        ScoreFormat.POINT_10_DECIMAL,
        ScoreFormat.POINT_100 -> {
            RatingView(
                maxValue = format.maxValue(),
                modifier = modifier,
                showIcon = true,
                rating = rating,
                showAsDecimal = format == ScoreFormat.POINT_10_DECIMAL,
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


@Composable
fun CompactFilterSection2(title: String, options: List<String>, selectedOption: String, onOptionSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Text(
                    selectedOption,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    fontSize = 14.sp
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .heightIn(max = 200.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 14.sp) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
