package com.example.bookshelf.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bookshelf.BookshelfApplication

object AppViewModelProvider {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            SearchViewModel(bookShelfApplication().appContainer.bookRepository)
        }
        initializer {
            LibraryViewModel(bookShelfApplication().appContainer.bookRepository)
        }
    }
}

private fun CreationExtras.bookShelfApplication(): BookshelfApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BookshelfApplication