package com.example.myani.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.myani.R

object ContextUtils {

    fun Context.showToast(message: String?) =
        message?.let { Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }

    fun Context.openActionView(url: String) {
        openActionView(Uri.parse(url))
    }
    fun Context.openActionView(uri: Uri) {
        try {
            Intent(Intent.ACTION_VIEW, uri).apply {
                startActivity(this)
            }
        } catch (e: ActivityNotFoundException) {
            showToast(getString(R.string.no_app_found_for_this_action))
        }
    }
}