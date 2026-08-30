package com.example.myani.utils

import java.net.URLDecoder
import java.net.URLEncoder

object MarkDownUtils {
    private const val ANIHYOU_IMAGE_SCHEME = "anihyouimage"
    private const val ANIHYOU_SPOILER_SCHEME = "anihyouspoiler://"

    private val imageRegex = Regex("(img\\d*%*)\\(([^)]+)\\)")
    private val spoilerRegex = Regex("~!(.*?)!~", RegexOption.DOT_MATCHES_ALL)
    private val centerRegex = Regex("~~~(.*?)~~~", RegexOption.DOT_MATCHES_ALL)

    private val image2Regex = Regex("img\\d+\\(([^)]+)\\)")


    fun String.formatCompatibleMarkdown() = this
        .removeCenterMarkdown()
        .formatImageTags()
        .formatSpoilerTags()


    private fun String.formatImageTags() =
        replace(imageRegex, " [View image]($ANIHYOU_IMAGE_SCHEME\$2) ")

    private fun String.formatImageTags2() =
        replace(image2Regex, " [View image]($ANIHYOU_IMAGE_SCHEME\$1) ")



    private fun String.formatSpoilerTags() =
        replace(spoilerRegex) {
            val spoilerEncoded = URLEncoder.encode(it.groupValues[1], "UTF-8")
            " [Spoiler]($ANIHYOU_SPOILER_SCHEME$spoilerEncoded) "
        }

    private fun String.removeCenterMarkdown() =
        // First strip paired ~~~ ... ~~~ center markers (keeping their content), then drop any
        // leftover/unbalanced ~~~ so they aren't parsed as CommonMark fenced code blocks.
        replace(centerRegex, "\$1")
            .replace("~~~", "")

    fun String.onMarkdownLinkClicked(
        onImageClicked: (String) -> Unit,
        onSpoilerClicked: (String) -> Unit,
        onLinkClicked: (String) -> Unit,
    ) {
        when {
            startsWith(ANIHYOU_IMAGE_SCHEME) -> onImageClicked(removePrefix(ANIHYOU_IMAGE_SCHEME))
            startsWith(ANIHYOU_SPOILER_SCHEME) ->
                onSpoilerClicked(
                    URLDecoder.decode(removePrefix(ANIHYOU_SPOILER_SCHEME), "UTF-8")
                )
            else -> onLinkClicked(this)
        }
    }
}