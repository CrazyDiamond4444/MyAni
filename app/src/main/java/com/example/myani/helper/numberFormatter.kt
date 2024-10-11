package com.example.myani.helper

import java.text.NumberFormat
import java.util.Locale


fun formatNumber(value: String): String {
    return try {
        val number = value.toDouble()
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        formatter.maximumFractionDigits = 1
        formatter.format(number)
    } catch (e: NumberFormatException) {
        value // Return the original string if it's not a valid number
    }
}