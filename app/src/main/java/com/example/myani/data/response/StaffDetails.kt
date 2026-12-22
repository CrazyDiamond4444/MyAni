package com.example.myani.data.response

data class StaffDetails(
    val id: Int,
    val image: CharacterImage,
    val isFavourite: Boolean,
    val isFavouriteBlocked: Boolean,
    val occupations: List<String>,
    val language: String?,
    val name: StaffName,
    val favourites: Int,
    val age: Int,
    val bloodType: String,
    val description: String,
    val gender: String,
    val homeTown: String,
    val siteUrl: String,
    val dateOfBirth: Date,
    val dateOfDeath: Date
)
