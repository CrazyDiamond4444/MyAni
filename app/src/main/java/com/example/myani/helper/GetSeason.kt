package com.example.myani.helper

import com.example.type.MediaSeason
import java.time.LocalDate

fun getSeason(): MediaSeason {
    val currentDate = LocalDate.now()
    val getMonth = currentDate.monthValue
    return when (getMonth) {
        in 4..6 -> MediaSeason.SPRING
        in 7..9 -> MediaSeason.SUMMER
        in 10..12 -> MediaSeason.FALL
        else -> MediaSeason.WINTER
    }
}
fun getNextSeason(): MediaSeason {
    val currentDate = LocalDate.now()
    val getMonth = currentDate.monthValue
    return when (getMonth) {
        in 4..6 -> MediaSeason.SUMMER
        in 7..9 -> MediaSeason.FALL
        in 10..12 -> MediaSeason.WINTER
        else -> MediaSeason.SPRING
    }
}
fun getSeasonYear(season: MediaSeason): Int {
    val currentDate = LocalDate.now()
    val getYear = currentDate.year
    return when (season) {
        MediaSeason.SPRING -> getYear
        MediaSeason.SUMMER -> getYear
        MediaSeason.FALL -> getYear
        MediaSeason.WINTER -> if(currentDate.monthValue>=10) getYear+1 else getYear
        else -> 0
    }
}