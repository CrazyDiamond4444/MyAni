package com.example.myani.helper

fun canChangeProgressTo(value: Int?, limit: Int?) = when {
    value == null -> true //allow to set empty
    value < 0 -> false //progress must be positive
    value == 0 -> true //allow set to 0
    limit == null -> true //no limitations
    limit <= 0 -> true //no limitations
    value <= limit -> true //progress must be below total
    else -> false
}