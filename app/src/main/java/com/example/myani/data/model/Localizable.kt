package com.example.myani.data.model

import androidx.compose.runtime.Composable

fun interface Localizable {
    @Composable
    fun localized(): String
}