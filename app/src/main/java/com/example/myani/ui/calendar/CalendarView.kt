package com.example.myani.ui.calendar

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController

@Composable
fun CalendarView(navController: NavHostController) {
    Text("Calendar Screen", modifier = Modifier.fillMaxSize().wrapContentSize())
}