package com.example.bookshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.local.BookEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {

    val books: StateFlow<List<BookEntity>> = bookRepository.libraryBooks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun updateCompletedStatus(id: String, completed: Boolean) {
        viewModelScope.launch { bookRepository.setCompleted(id, completed) }
    }

    fun removeBook(id: String) {
        viewModelScope.launch { bookRepository.deleteBook(id) }
    }
}