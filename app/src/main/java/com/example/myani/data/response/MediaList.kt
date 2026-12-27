package com.example.myani.data.response

data class MediaList(
    val lists: List<Lists>
) {
    fun withoutAdult() = MediaList(lists.map { list ->
        list.copy(entries = list.entries.filter { it.media?.isAdult != true })
    }.filter { it.entries.isNotEmpty() })
}
