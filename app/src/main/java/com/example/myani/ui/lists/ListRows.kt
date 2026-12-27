package com.example.myani.ui.lists

import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.Entry
import com.example.myani.data.response.MediaList
import com.example.myani.data.response.MediaListEntry
import com.example.myani.ui.items.displayTitle

enum class ListSort(val label: String) {
    UPDATED("Last updated"),
    TITLE("Title"),
    SCORE("Score"),
    ADDED("Date added"),
    STARTED("Start date"),
    FINISHED("Finish date")
}

/** An entry to show. [list] and [position] say where it sits in the loaded list, which is what edits use. */
internal data class ListRow(val list: Int, val position: Int, val entry: Entry)

/**
 * The entries of the [selected] list or, with a [query], the matches from every list. A title that
 * is also in a custom list is only found once.
 *
 * Sorts on the entry's own fields rather than the ones in `media.mediaListEntry`: those change while
 * the editor is open, and would move the card being edited.
 */
internal fun MediaList.rows(selected: Int, query: String, sort: ListSort): List<ListRow> {
    val wanted = query.trim()
    if (wanted.isEmpty()) return sorted(selected, sort)
    return lists.indices.flatMap { index -> sorted(index, sort).filter { it.entry.matches(wanted) } }
        .distinctBy { it.entry.media.id }
}

private fun MediaList.sorted(list: Int, sort: ListSort): List<ListRow> {
    val rows = lists.getOrNull(list)?.entries.orEmpty()
        .mapIndexed { position, entry -> ListRow(list, position, entry) }
        .sortedByDescending { it.entry.updatedAt ?: 0 }
    return when (sort) {
        ListSort.UPDATED -> rows
        ListSort.TITLE -> rows.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.entry.media.title.displayTitle() })
        ListSort.SCORE -> rows.sortedByDescending { it.entry.score ?: 0.0 }
        ListSort.ADDED -> rows.sortedByDescending { it.entry.createdAt ?: 0 }
        ListSort.STARTED -> rows.sortedByDescending { it.entry.startedAt.sortKey() }
        ListSort.FINISHED -> rows.sortedByDescending { it.entry.completedAt.sortKey() }
    }
}

private fun Entry.matches(query: String): Boolean = media.title?.run {
    listOf(userPreferred, romaji, english, native).any { it?.contains(query, ignoreCase = true) == true }
} == true

/** Month and day can be missing. No year at all sorts last. */
private fun DateNullable?.sortKey(): Int =
    this?.year?.let { it * 10_000 + (month ?: 0) * 100 + (day ?: 0) } ?: 0

/** Changes the viewer's entry shown at [position] of [list]. */
internal fun MediaList.editEntry(list: Int, position: Int, change: (MediaListEntry) -> MediaListEntry): MediaList =
    copy(lists = lists.mapIndexed { l, group ->
        if (l != list) group else group.copy(entries = group.entries.mapIndexed { p, entry ->
            if (p != position) entry
            else entry.copy(media = entry.media.copy(mediaListEntry = entry.media.mediaListEntry?.let(change)))
        })
    })
