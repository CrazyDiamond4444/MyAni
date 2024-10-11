package com.example.myani.helper

import android.text.Html
import android.text.Spanned

fun htmlToSpanned(htmlText: String?): Spanned? {
    return Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY)
}
