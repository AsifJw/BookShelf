package com.example.bookshelf

import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.local.BookEntity
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeBookRepository : BookRepository {

    private val library = MutableStateFlow<List<BookEntity>>(emptyList())
    override val libraryBooks: Flow<List<BookEntity>> = library

    var fakeBooksToReturn: List<BookEntity> = emptyList()
    var shouldFail = false
    var searchCallCount = 0
    var recordedQuery: String? = null

    override suspend fun searchBooks(query: String): List<BookEntity> {
        searchCallCount++
        recordedQuery = query
        if (shouldFail) throw IOException("Network fail in test")
        return fakeBooksToReturn
    }

    override suspend fun saveBook(book: BookEntity) {
        if (library.value.none { it.id == book.id }) {
            library.value = library.value + book
        }
    }

    override suspend fun setCompleted(id: String, completed: Boolean) {
        library.value = library.value.map {
            if (it.id == id) it.copy(isCompleted = completed) else it
        }
    }

    override suspend fun deleteBook(id: String) {
        library.value = library.value.filter { it.id != id }
    }
}

fun testBook(id: String, title: String = "Title $id") = BookEntity(
    id = id,
    title = title,
    authorname = "Author",
    coverUrl = null
)