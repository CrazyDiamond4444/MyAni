package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class CharacterNode(
    val name: CharacterName,
    val age: String,
    val description: String,
    val gender: String,
    val id: Int,
    val favourites: Int,
    val image : CharacterImage,
    val isFavourite: Boolean
)
