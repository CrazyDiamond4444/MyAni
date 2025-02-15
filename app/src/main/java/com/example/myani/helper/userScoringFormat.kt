package com.example.myani.helper

import com.example.type.ScoreFormat

fun userScoringFormat(s: String?): ScoreFormat {
    return when (s) {
        "POINT_10" -> ScoreFormat.POINT_10
        "POINT_10_DECIMAL" -> ScoreFormat.POINT_10_DECIMAL
        "POINT_5" -> ScoreFormat.POINT_5
        "POINT_3" -> ScoreFormat.POINT_3
        else -> ScoreFormat.POINT_10
    }
}