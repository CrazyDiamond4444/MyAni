package com.example.myani.helper

import android.content.ClipData
import android.content.Context
import android.widget.Toast

fun copyToClipboard(context: Context, text: String) {
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clipData = ClipData.newPlainText("Text", text)
    clipboardManager.setPrimaryClip(clipData)
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}