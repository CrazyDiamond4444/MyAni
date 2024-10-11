package com.example.myani.data.response

data class Staff(
    val id: Int,
    val image: CharacterImage,
    val isFavourite: Boolean,
    val name: StaffName,
    val favourites: Int,
)
