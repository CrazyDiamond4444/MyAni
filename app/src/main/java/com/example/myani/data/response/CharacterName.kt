package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class CharacterName(
    val full: String?,
    val native: String?,
    val userPreferred: String?
)
