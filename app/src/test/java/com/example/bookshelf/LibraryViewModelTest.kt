package com.example.bookshelf

import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.viewmodel.LibraryViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeBookRepository
    private lateinit var viewModel: LibraryViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeBookRepository()
        viewModel = LibraryViewModel(fakeRepository)
    }

    private fun TestScope.startCollectingBooks() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.books.collect { }
        }
    }

    @Test
    fun books_startsEmpty() = runTest {
        startCollectingBooks()

        assertEquals(emptyList<BookEntity>(), viewModel.books.value)
    }

    @Test
    fun books_reflectsSavedBooks() = runTest {
        startCollectingBooks()

        fakeRepository.saveBook(testBook("1"))
        fakeRepository.saveBook(testBook("2"))
        advanceUntilIdle()

        assertEquals(listOf("1", "2"), viewModel.books.value.map { it.id })
    }

    @Test
    fun setCompleted_updatesReadStatus() = runTest {
        startCollectingBooks()
        fakeRepository.saveBook(testBook("1"))
        advanceUntilIdle()
        assertFalse(viewModel.books.value.first().isCompleted)

        viewModel.updateCompletedStatus("1", true)
        advanceUntilIdle()

        assertTrue(viewModel.books.value.first().isCompleted)
    }

    @Test
    fun removeBook_deletesTargetBookOnly() = runTest {
        startCollectingBooks()
        fakeRepository.saveBook(testBook("1"))
        fakeRepository.saveBook(testBook("2"))
        advanceUntilIdle()

        viewModel.removeBook("1")
        advanceUntilIdle()

        assertEquals(listOf("2"), viewModel.books.value.map { it.id })
    }
}