package com.example.bookshelf

import android.content.Context
import androidx.room.Room
import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.DefaultBookRepository
import com.example.bookshelf.data.local.BookDatabase
import com.example.bookshelf.data.remote.BookApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(appContext: Context) {

    private val jsonConfig = Json { ignoreUnknownKeys = true }

    private val retrofitClient: Retrofit = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
        .build()

    private val api: BookApiService = retrofitClient.create(BookApiService::class.java)

    private val db: BookDatabase = Room.databaseBuilder(
        appContext,
        BookDatabase::class.java,
        "bookshelf.db"
    ).build()

    val bookRepository: BookRepository = DefaultBookRepository(api, db.bookDao())
}