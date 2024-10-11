package com.example.myani.helper

import java.text.DecimalFormat

fun formatNumberToK(number: Int): String {
    return when {
        number < 1000 -> number.toString()
        number < 1000000 -> {
            val formatted = number / 1000.0
            DecimalFormat("#.#").format(formatted) + "K"
        }
        else -> {
            val formatted = number / 1000000.0
            DecimalFormat("#.#").format(formatted) + "M"
        }
    }
}