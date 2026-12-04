package com.example.bookshelf.data

import com.example.bookshelf.data.local.BookDao
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.remote.BookApiService
import com.example.bookshelf.data.remote.BookDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DefaultBookRepository(
    private val api: BookApiService,
    private val dao: BookDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BookRepository {

    override val libraryBooks: Flow<List<BookEntity>> = dao.getAllBooks()

    override suspend fun searchBooks(query: String): List<BookEntity> =
        withContext(ioDispatcher) {
            api.searchBooks(query).docs.map { it.toEntity() }
        }

    override suspend fun saveBook(book: BookEntity) =
        withContext(ioDispatcher) { dao.insertBook(book) }

    override suspend fun setCompleted(id: String, completed: Boolean) =
        withContext(ioDispatcher) { dao.setCompleted(id, completed) }

    override suspend fun deleteBook(id: String) =
        withContext(ioDispatcher) { dao.deleteBook(id) }
}

private fun BookDto.toEntity(): BookEntity = BookEntity(
    id = key,
    title = title,
    authorname = authorNames?.joinToString(", ") ?: "Author not found",
    coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
)