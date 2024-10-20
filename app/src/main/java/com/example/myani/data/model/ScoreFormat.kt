package com.example.myani.data.model

import com.example.myani.R
import com.example.type.ScoreFormat

fun ScoreFormat.maxValue() = when (this) {
    ScoreFormat.POINT_100 -> 100.0
    ScoreFormat.POINT_10_DECIMAL -> 10.0
    ScoreFormat.POINT_10 -> 10.0
    ScoreFormat.POINT_5 -> 5.0
    ScoreFormat.POINT_3 -> 3.0
    ScoreFormat.UNKNOWN__ -> 0.0
}

fun Int.smileyIcon(filled: Boolean) = when (this) {
    1 -> if (filled) R.drawable.sentiment_dissatisfied_filled_24 else R.drawable.sentiment_dissatisfied_24
    2 -> if (filled) R.drawable.sentiment_neutral_filled_24 else R.drawable.sentiment_neutral_24
    3 -> if (filled) R.drawable.sentiment_satisfied_filled_24 else R.drawable.sentiment_satisfied_24
    else -> R.drawable.error_24
}