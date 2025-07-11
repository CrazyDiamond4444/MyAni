package com.example.myani.helper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.myani.data.response.Media

fun colorFromString(colorString: String): Color {
    return try {
        val colorInt = android.graphics.Color.parseColor(colorString)
        Color(colorInt)
    } catch (e: Exception) {
        println(e.localizedMessage)
        Color.Gray
    }
}

fun colorFromString(colorString: String?, except: Color): Color {
    return try {
        val colorInt = android.graphics.Color.parseColor(colorString)
        Color(colorInt)
    } catch (e: Exception) {
        println(e.localizedMessage)
        except
    }
}

fun colorFromStringBanner(colorString: String, background: Color): Color {
    return try {
        val colorInt = android.graphics.Color.parseColor(colorString)
        Color(colorInt)
    } catch (e: Exception) {
        println(e.localizedMessage)
        return background
    }
}

fun getColorHex(colorName: String): Color {
    return when (colorName.lowercase()) {
        "blue" -> Color(0xFF0000FF)
        "purple" -> Color(0xFF800080)
        "pink" -> Color(0xFFFFC0CB)
        "orange" -> Color(0xFFFFA500)
        "red" -> Color(0xFFFF0000)
        "green" -> Color(0xFF008000)
        "gray" -> Color(0xFF808080)
        else -> Color.White
    }
}
fun getColorHex(colorName: String, except: Color): Color {
    return when (colorName.lowercase()) {
        "blue" -> Color(0xFF0000FF)
        "purple" -> Color(0xFF800080)
        "pink" -> Color(0xFFFFC0CB)
        "orange" -> Color(0xFFFFA500)
        "red" -> Color(0xFFFF0000)
        "green" -> Color(0xFF008000)
        "gray" -> Color(0xFF808080)
        else -> except
    }
}


@Composable
fun animeColor(media: Media): Color {
    val animeColor = remember(media.coverImage?.color) {
        if (media.coverImage?.color?.isNotBlank() == true && media.coverImage.color != "null") {
            media.coverImage.color.toString()
        } else {
            ""
        }
    }

    val finalColor = if (animeColor.isNotEmpty()) {
        colorFromString(animeColor)
    } else {
        Color.LightGray
    }
    return finalColor
}