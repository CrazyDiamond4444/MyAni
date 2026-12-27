package com.example.myani.ui.items

import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityTest {
    @Test
    fun previewHidesSpoilersEvenWhenCutOff() {
        assertEquals("Great, but [spoiler] so sad", "Great, but ~!he\ndies!~ so sad".plainPreview())
        assertEquals("The end: [spoiler]", "The end: ~!everyone di".plainPreview())
    }

    @Test
    fun previewDropsMarkupAndKeepsWords() {
        assertEquals("Title bold and a link", "# Title\n**bold** and [a link](https://x.test)".plainPreview())
        assertEquals("before after", "before img220(https://x.test/a.png) youtube(abc) after".plainPreview())
        assertEquals("centred text", "~~~<b>centred</b> text~~~".plainPreview())
        assertEquals("I <3 snake_case", "I <3 snake_case".plainPreview())
    }

    @Test
    fun datesAreSpelledOut() {
        assertEquals("30 Nov 2014", postedOn(1417305600, ZoneOffset.UTC))
    }
}
