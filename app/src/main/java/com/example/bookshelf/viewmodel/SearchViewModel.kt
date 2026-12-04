package com.example.bookshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.local.BookEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val savedBookIds: StateFlow<Set<String>> = bookRepository.libraryBooks
        .map { books -> books.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var previousQuery = ""

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        previousQuery = trimmed
        _uiState.value = SearchUiState.Loading
        viewModelScope.launch {
            try {
                _uiState.value = SearchUiState.Success(bookRepository.searchBooks(trimmed))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error(
                    "Unable to load results. Please check your internet connection and try again."
                )
            }
        }
    }

    fun retry() {
        search(previousQuery)
    }

    fun saveBook(book: BookEntity) {
        viewModelScope.launch { bookRepository.saveBook(book) }
    }
}