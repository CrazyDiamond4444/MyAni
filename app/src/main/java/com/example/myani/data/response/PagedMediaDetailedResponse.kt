package com.example.myani.data.response

data class PagedMediaDetailedResponse<T>(
    val pageInfo: PageInfo,
    val media: List<MediaDetails>
) : List<MediaDetails> {
    override val size: Int
        get() = media.size

    override fun get(index: Int): MediaDetails {
        return media[index]
    }

    override fun isEmpty(): Boolean {
        return media.isEmpty()
    }

    override fun iterator(): Iterator<MediaDetails> {
        return media.iterator()
    }

    override fun listIterator(): ListIterator<MediaDetails> {
        return media.listIterator()
    }

    override fun listIterator(index: Int): ListIterator<MediaDetails> {
        return media.listIterator(index)
    }

    override fun subList(fromIndex: Int, toIndex: Int): List<MediaDetails> {
        return media.subList(fromIndex, toIndex)
    }

    override fun lastIndexOf(element: MediaDetails): Int {
        return media.lastIndexOf(element)
    }

    override fun indexOf(element: MediaDetails): Int {
        return media.indexOf(element)
    }

    override fun containsAll(elements: Collection<MediaDetails>): Boolean {
        return media.containsAll(elements)
    }

    override fun contains(element: MediaDetails): Boolean {
        return media.contains(element)
    }


}