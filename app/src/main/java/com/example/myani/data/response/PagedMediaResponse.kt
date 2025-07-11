package com.example.myani.data.response

data class PagedMediaResponse<T>(
    val pageInfo: PageInfo,
    val media: List<Media>
) : List<Media> {
    override val size: Int
        get() = media.size

    override fun contains(element: Media): Boolean {
        return media.contains(element)
    }

    override fun containsAll(elements: Collection<Media>): Boolean {
        return media.containsAll(elements)
    }

    override fun get(index: Int): Media {
        return media.get(index)
    }

    override fun indexOf(element: Media): Int {
        return element.id!!
    }

    override fun isEmpty(): Boolean {
        return media.isEmpty()
    }

    override fun iterator(): Iterator<Media> {
        return media.iterator()
    }

    override fun lastIndexOf(element: Media): Int {
        return media.lastIndexOf(element)
    }

    override fun listIterator(): ListIterator<Media> {
        return media.listIterator()
    }

    override fun listIterator(index: Int): ListIterator<Media> {
        return media.listIterator(index)
    }

    override fun subList(fromIndex: Int, toIndex: Int): List<Media> {
        return media.subList(fromIndex, toIndex)
    }
}