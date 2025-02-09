package com.example.myani.helper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ColoredProgress(
    total: Int?,
    part1: Int?,
    part2: Int
) {
    val lineHeight = 2.dp

    val color = when(total) {
        0 -> MaterialTheme.colorScheme.background
        null -> MaterialTheme.colorScheme.background
        else -> Color.Gray
    }

    // Gray Line
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(lineHeight)
            .background(color)
    ) {
        // Blue Line
        Box(
            Modifier
                .fillMaxWidth(if (total == null) 0.5f else part1!!.toFloat() / total)
                .height(lineHeight)
                .background(Color.Blue)
        )

        // Green Line
        Box(
            Modifier
                .fillMaxWidth(if (total == null) (part2.toFloat() / 2) / part1!! else part2.toFloat() / total)
                .height(lineHeight)
                .background(Color.Green)
        )
    }
}