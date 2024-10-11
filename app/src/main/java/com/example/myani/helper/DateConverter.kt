package com.example.myani.helper


import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun timeConverter(anime: Long): Pair<Long, String> {
    val minutes = anime / 60
    val hour = anime / 3600
    val day = hour / 24

    return if (minutes<60) {
        Pair(minutes, "minute")
    }
    else if (hour<24) {
        Pair(hour, "hour")
    }
    else {
        Pair(day, "day")
    }
}

//Not sure if it's correct, but it works
fun getTimeAgo(timestampInSeconds: Long): String {
    val now = Instant.now()
    val pastTime = Instant.ofEpochSecond(timestampInSeconds).atZone(ZoneId.systemDefault())
    val duration = Duration.between(pastTime, now)

    return when {
        duration.toMinutes() < 3 -> "just now"
        duration.toMinutes() < 60 -> "${duration.toMinutes()} minutes ago"
        duration.toHours() < 48 -> "${duration.toHours()} hours ago"
        duration.toDays() < 7 -> "${duration.toDays()} days ago"
        else -> "${duration.toDays() / 7} weeks ago"
    }
}


fun airingAt(time: Int): LocalDateTime? {
    val readableDate = Instant.ofEpochSecond(time.toLong())
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    return readableDate
}