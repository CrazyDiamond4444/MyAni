package com.example.myani.ui.reviews

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController

@Composable
fun ReviewsView(navController: NavHostController) {
    Text("Reviews Screen", modifier = Modifier.fillMaxSize().wrapContentSize())
}