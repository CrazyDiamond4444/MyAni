package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class CharacterRole(
    val MAIN: String = "MAIN",
    val SUPPORTING: String = "SUPPORTING",
    val BACKGROUND: String = "BACKGROUND",
    val UNKNOWN__: String = "UNKNOWN__"
)
