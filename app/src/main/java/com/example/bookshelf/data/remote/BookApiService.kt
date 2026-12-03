package com.example.bookshelf.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface BookApiService {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = "key,title,name_author,cover_i",
        @Query("limit") limit: Int = 20
    ): SearchResponse
}