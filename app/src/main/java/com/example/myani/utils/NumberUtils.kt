package com.example.myani.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.ParseException

object NumberUtils {

    private val defaultNumberFormat: NumberFormat = NumberFormat.getInstance()
    private val defaultDecimalFormat = DecimalFormat()


    fun Number.format(): String? = try {
        defaultNumberFormat.format(this)
    } catch (e: IllegalArgumentException) {
        null
    }

    fun Double.format(decimalLength: Int): String? {
        var pattern = "0"
        if (decimalLength > 0) {
            pattern = "0."
            pattern += "#".repeat(decimalLength)
        }
        return try {
            defaultDecimalFormat.applyPattern(pattern)
            defaultDecimalFormat.format(this)
        } catch (e: IllegalArgumentException) {
            null
        } catch (e: ArithmeticException) {
            null
        }
    }

    /**
     * Parses the string as a [Double] number and returns the result.
     * It uses the default locale to parse the input
     */
    fun String.toDoubleLocaleInvariant() = try {
        defaultNumberFormat.parse(this)?.toDouble()
    } catch (e: ParseException) {
        null
    }


}