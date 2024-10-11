package com.example.myani.helper

import androidx.navigation.NavController

fun navigateToAnimeDetails(mediaId: Int, navController: NavController) {
    navController.navigate("animeDetails/$mediaId")
}