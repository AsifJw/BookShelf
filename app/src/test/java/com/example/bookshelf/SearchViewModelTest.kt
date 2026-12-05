package com.example.bookshelf

import com.example.bookshelf.viewmodel.SearchUiState
import com.example.bookshelf.viewmodel.SearchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeBookRepository
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        repository = FakeBookRepository()
        viewModel = SearchViewModel(repository)
    }

    @Test
    fun initialState_isIdle() = runTest {
        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun search_showsLoading_thenSuccess() = runTest {
        val books = listOf(testBook("1"), testBook("2"))
        repository.fakeBooksToReturn = books

        viewModel.search("harry potter")
        assertEquals(SearchUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(SearchUiState.Success(books), viewModel.uiState.value)
    }

    @Test
    fun search_whenRepositoryFails_showsError() = runTest {
        repository.shouldFail = true

        viewModel.search("harry potter")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is SearchUiState.Error)
    }

    @Test
    fun search_withBlankQuery_doesNothing() = runTest {
        viewModel.search("   ")
        advanceUntilIdle()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        assertEquals(0, repository.searchCallCount)
    }

    @Test
    fun retry_afterError_searchesAgainWithSameQuery() = runTest {
        repository.shouldFail = true
        viewModel.search("dune")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SearchUiState.Error)

        repository.shouldFail = false
        val books = listOf(testBook("1"))
        repository.fakeBooksToReturn = books
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(SearchUiState.Success(books), viewModel.uiState.value)
        assertEquals("dune", repository.recordedQuery)
        assertEquals(2, repository.searchCallCount)
    }

    @Test
    fun saveBook_addsBookIdToSavedIds() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.savedBookIds.collect { }
        }

        viewModel.saveBook(testBook("abc"))
        advanceUntilIdle()

        assertEquals(setOf("abc"), viewModel.savedBookIds.value)
    }
}