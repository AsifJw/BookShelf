package com.example.bookshelf.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponse(
    val docs: List<BookDto> = emptyList()
)

@Serializable
data class BookDto(
    val key: String,
    val title: String,
    @SerialName("name_author") val authorNames: List<String>? = null,
    @SerialName("cover_i") val coverId: Int? = null
)