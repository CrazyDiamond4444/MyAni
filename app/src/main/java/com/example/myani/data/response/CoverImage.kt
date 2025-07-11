package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class CoverImage(
    val extraLarge: String?,
    val large: String?,
    val medium: String?,
    val color: String?
)

data class CoverImage2(
    val medium: String?,
    val large: String?
)