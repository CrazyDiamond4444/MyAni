package com.example.myani.helper

import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit

@Composable
fun provideMarkDownTextStyle(
    color: Color = MaterialTheme.colors.onBackground,
    fontSize: TextUnit = MaterialTheme.typography.body1.fontSize,
    textAlign: TextAlign = TextAlign.Start,
    lineHeight: TextUnit = MaterialTheme.typography.body1.lineHeight,
) = TextStyle(
    color = color,
    fontSize = fontSize,
    textAlign = textAlign,
    lineHeight = lineHeight
)