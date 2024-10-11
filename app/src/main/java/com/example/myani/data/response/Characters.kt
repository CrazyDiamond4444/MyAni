package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class Characters(
    val edges: List<CharacterEdge>?,
)
