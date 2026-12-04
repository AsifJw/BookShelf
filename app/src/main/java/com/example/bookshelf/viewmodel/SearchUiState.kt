package com.example.bookshelf.viewmodel

import com.example.bookshelf.data.local.BookEntity

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val books: List<BookEntity>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}
