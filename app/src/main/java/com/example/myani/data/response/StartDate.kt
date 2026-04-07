package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class StartDate(
    val day: String?,
    val month: String?,
    val year: String?
)
