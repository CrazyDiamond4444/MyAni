package com.example.myani.utils

import java.text.NumberFormat

object NumberUtils {

    private val defaultNumberFormat: NumberFormat = NumberFormat.getInstance()

    fun Number.format(): String? = try {
        defaultNumberFormat.format(this)
    } catch (e: IllegalArgumentException) {
        null
    }
}