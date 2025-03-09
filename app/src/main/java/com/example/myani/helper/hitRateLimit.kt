package com.example.myani.helper

import android.content.Context
import android.widget.Toast

fun hitRateLimit(errorMessage: String, context: Context) =
    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
