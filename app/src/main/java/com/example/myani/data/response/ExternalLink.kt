package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class ExternalLink (
    val color: String,
    val icon: String,
    val site: String,
    val siteId: Int,
    val url: String,
    val type: String,
    val language: String

)