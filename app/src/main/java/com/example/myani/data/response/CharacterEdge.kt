package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class CharacterEdge(
    val node: CharacterNode?,
    val id: Int?,
    val role: String?,
    val voiceActors: List<VoiceActorNode>?
)
