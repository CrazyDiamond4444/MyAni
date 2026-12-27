package com.example.myani.ui.lists

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Counts list edits made outside the Anime and Manga tabs (Home cards, detail pages). The tabs stay
 * in memory while you're elsewhere, so this is how they learn that what they show is outdated.
 */
object ListEdits {
    private val _anime = MutableStateFlow(0)
    private val _manga = MutableStateFlow(0)
    val anime: StateFlow<Int> = _anime.asStateFlow()
    val manga: StateFlow<Int> = _manga.asStateFlow()

    fun changed(mediaType: String?) {
        if (mediaType != "MANGA") _anime.update { it + 1 }
        if (mediaType != "ANIME") _manga.update { it + 1 }
    }
}

/** Tracks whether a tab's list is older than the latest edit, and whether it's safe to replace it. */
internal class ListFreshness(private val edits: StateFlow<Int>) {
    /** Taken before a request, so an edit made while it runs still counts as newer. */
    class Snapshot(val edits: Int, val touches: Int)

    private var loadedEdits = edits.value
    private var touches = 0

    val isStale: Boolean get() = edits.value != loadedEdits

    fun snapshot() = Snapshot(edits.value, touches)

    fun loaded(snapshot: Snapshot) {
        loadedEdits = snapshot.edits
    }

    /** The user started editing an entry. Edits refer to list positions, which a reload can shift. */
    fun touched() {
        touches++
    }

    fun untouchedSince(snapshot: Snapshot) = touches == snapshot.touches
}
