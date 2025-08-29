package com.example.myani.data.response

import com.example.myani.data.converter.PageInfo

data class MediaThreads(
    val pageInfo: PageInfo,
    val threads: List<MediaThread>?,
)