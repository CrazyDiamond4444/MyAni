package com.example.myani.ui.lists

import com.example.myani.data.response.Entry
import com.example.myani.data.response.MediaList
import com.example.type.MediaListStatus

/** +1 taps AniList hasn't accepted yet, by list entry id. They stay until saved or superseded. */
internal class PendingProgress {
    data class Edit(val progress: Int, val status: MediaListStatus?, val repeat: Int?)

    private val edits = linkedMapOf<Int, Edit>()

    val isEmpty: Boolean get() = edits.isEmpty()

    fun all(): Map<Int, Edit> = edits.toMap()

    fun plusOne(id: Int, entry: Entry) {
        val progress = entry.progress + 1
        val finished = entry.media.episodes == progress
        edits[id] = Edit(
            progress = progress,
            status = if (finished) MediaListStatus.COMPLETED else null,
            repeat = if (finished && entry.status == "REPEATING") (entry.repeat ?: 0) + 1 else null
        )
    }

    /** Forgets [edit] once saved, unless the user has tapped +1 again since it was sent. */
    fun saved(id: Int, edit: Edit) {
        if (edits[id] == edit) edits.remove(id)
    }

    /** The entry was saved or deleted some other way. */
    fun discard(id: Int) {
        edits.remove(id)
    }

    /**
     * [loaded] with the unsaved taps put back on top. Taps for entries that are gone, or that
     * AniList is already level with, are dropped so they can't overwrite newer edits.
     */
    fun reconcile(loaded: MediaList): MediaList {
        val entries = loaded.lists.flatMap { it.entries }.associateBy { it.media.mediaListEntry?.id }
        edits.entries.removeAll { (id, edit) ->
            val entry = entries[id]
            entry == null || (entry.progress >= edit.progress &&
                (edit.status == null || entry.status == edit.status.rawValue))
        }
        return showOn(loaded)
    }

    /** An entry can be in several lists (its status and custom ones); all of them are updated. */
    fun showOn(list: MediaList): MediaList = list.copy(lists = list.lists.map { section ->
        section.copy(entries = section.entries.map { entry ->
            val saved = entry.media.mediaListEntry
            val edit = edits[saved?.id] ?: return@map entry
            entry.copy(
                progress = edit.progress,
                status = edit.status?.rawValue ?: entry.status,
                repeat = edit.repeat ?: entry.repeat,
                // What the editor shows and sends.
                media = entry.media.copy(
                    mediaListEntry = saved?.copy(
                        progress = edit.progress,
                        status = edit.status ?: saved.status,
                        repeat = edit.repeat ?: saved.repeat
                    )
                )
            )
        })
    })
}
