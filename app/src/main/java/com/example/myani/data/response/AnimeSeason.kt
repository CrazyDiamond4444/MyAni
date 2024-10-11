package com.example.myani.data.response

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.myani.R

import com.example.myani.data.model.Localizable
import com.example.type.MediaSeason

data class AnimeSeason(
    val year: Int,
    val season: MediaSeason
) : Localizable {
    @Composable
    override fun localized() = "${season.localized()} $year"
}

@Composable
fun MediaSeason.localized() = when (this) {
    MediaSeason.WINTER -> stringResource(R.string.winter)
    MediaSeason.SPRING -> stringResource(R.string.spring)
    MediaSeason.SUMMER -> stringResource(R.string.summer)
    MediaSeason.FALL -> stringResource(R.string.fall)
    MediaSeason.UNKNOWN__ -> stringResource(R.string.unknown)
}