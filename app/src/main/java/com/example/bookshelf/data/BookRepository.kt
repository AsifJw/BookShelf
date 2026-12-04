package com.example.bookshelf.data

import com.example.bookshelf.data.local.BookEntity
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    val libraryBooks: Flow<List<BookEntity>>

    suspend fun searchBooks(query: String): List<BookEntity>

    suspend fun saveBook(book: BookEntity)
    suspend fun setCompleted(id: String, completed: Boolean)

    suspend fun deleteBook(id: String)
}