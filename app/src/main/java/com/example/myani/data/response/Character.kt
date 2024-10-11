package com.example.myani.data.response


data class Character(
    val age: String?,
    val id: Int?,
    val bloodType: String?,
    val description: String?,
    val gender: String?,
    val isFavourite: Boolean?,
    val isFavouriteBlocked: Boolean?,
    val siteUrl: String?,
    val favourites: Int?,
    val modNotes: String?,
    var birthday: Date?,
    val name: CharacterName?,
    val image: CharacterImage?,
    val media: List<MediaNode>
)
