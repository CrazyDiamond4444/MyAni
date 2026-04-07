package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class StartDate(
    val day: Int?,
    val month: Int?,
    val year: Int?
)
