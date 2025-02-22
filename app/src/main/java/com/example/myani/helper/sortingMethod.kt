package com.example.myani.helper

import com.example.type.MediaListSort

fun sortBy(value: Boolean) = if (value) listOf(MediaListSort.UPDATED_TIME_DESC) else listOf(
    MediaListSort.SCORE_DESC, MediaListSort.UPDATED_TIME_DESC
)