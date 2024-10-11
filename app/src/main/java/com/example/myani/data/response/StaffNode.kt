package com.example.myani.data.response

data class StaffNode (
    val id: Int,
    val image: CharacterImage,
    val isFavourite: Boolean,
    val name: String,
    val favourites: Int,
    val languageV2: String
)
