package com.example.myani.data.response

data class PageInfo(
    val total: Int?,
    val currentPage: Int?,
    val lastPage: Int?,
    val hasNextPage: Boolean?,
    val perPage: Int?
)