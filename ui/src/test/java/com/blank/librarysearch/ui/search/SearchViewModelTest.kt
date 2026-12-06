package com.blank.librarysearch.ui.search

import app.cash.turbine.test
import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository
import com.blank.librarysearch.domain.usecase.SearchBooksUseCase
import com.blank.librarysearch.ui.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeBookRepository
    private lateinit var searchBooksUseCase: SearchBooksUseCase
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeBookRepository()
        searchBooksUseCase = SearchBooksUseCase(fakeRepository)
        viewModel = SearchViewModel(searchBooksUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty`() {
        val state = viewModel.uiState.value
        assertTrue(state is SearchUiState.Empty)
        assertEquals("", state.query)
    }

    @Test
    fun `onQueryChanged with blank string sets Empty state`() = runTest(testDispatcher) {
        viewModel.uiState.test {
            assertEquals("", awaitItem().query)

            viewModel.onQueryChanged("   ")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = awaitItem()
            assertTrue(state is SearchUiState.Empty)
            assertEquals("   ", state.query)
        }
    }

    @Test
    fun `onQueryChanged with valid query updates state with success result`() = runTest(testDispatcher) {
        val sampleBooks = listOf(
            Book(
                key = "key1",
                title = "Book Title",
                authors = listOf("Jose Casado"),
                publishers = listOf("Guerrero"),
                firstPublishYear = 2009,
                numberOfPagesMedian = 300,
                coverId = 123L,
                coverUrl = "https://covers.openlibrary.org/b/id/123-M.jpg",
            ),
        )
        fakeRepository.searchResult = Result.success(sampleBooks)

        viewModel.uiState.test {
            assertEquals("", awaitItem().query)

            viewModel.onQueryChanged("Kotlin")

            val stateQuery = awaitItem()
            assertEquals("Kotlin", stateQuery.query)

            val stateLoading = awaitItem()
            assertTrue(stateLoading is SearchUiState.Loading)

            testDispatcher.scheduler.advanceUntilIdle()

            val stateSuccess = awaitItem()
            assertTrue(stateSuccess is SearchUiState.Success)
            assertEquals(sampleBooks, (stateSuccess as SearchUiState.Success).books)
        }
    }

    @Test
    fun `onQueryChanged with valid query returning empty list sets Success state with empty books`() = runTest(testDispatcher) {
        fakeRepository.searchResult = Result.success(emptyList())

        viewModel.onQueryChanged("NonExistentBook12345")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SearchUiState.Success)
        assertEquals("NonExistentBook12345", state.query)
        assertTrue((state as SearchUiState.Success).books.isEmpty())
    }

    @Test
    fun `onQueryChanged when repository fails with network exception sets Error state with messageResId`() = runTest(testDispatcher) {
        val exception = IOException("Network error")
        fakeRepository.searchResult = Result.failure(exception)

        viewModel.onQueryChanged("Kotlin")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SearchUiState.Error)
        assertEquals(R.string.error_network, (state as SearchUiState.Error).messageResId)
    }

    @Test
    fun `concurrency cancellation cancels previous search and only displays latest search results`() = runTest(testDispatcher) {
        val newBooks = listOf(
            Book(
                key = "/works/OL_NEW",
                title = "New Book",
                authors = emptyList(),
                publishers = emptyList(),
                firstPublishYear = 2024,
                numberOfPagesMedian = 200,
                coverId = null,
                coverUrl = null,
            )
        )

        fakeRepository.delayMillis = 1000L

        viewModel.onQueryChanged("Old")
        testDispatcher.scheduler.advanceTimeBy(500L)

        fakeRepository.searchResult = Result.success(newBooks)
        fakeRepository.delayMillis = 0L
        viewModel.onQueryChanged("New")

        testDispatcher.scheduler.advanceUntilIdle()

        val finalState = viewModel.uiState.value
        assertTrue(finalState is SearchUiState.Success)
        assertEquals("New", finalState.query)
        assertEquals(newBooks, (finalState as SearchUiState.Success).books)
        assertEquals("New", fakeRepository.lastQuery)
    }

    @Test
    fun `selectBook updates selectedBook in state when in Success state`() = runTest(testDispatcher) {
        val sampleBook = Book(
            key = "/works/OL1",
            title = "Clean Code",
            authors = emptyList(),
            publishers = emptyList(),
            firstPublishYear = 2008,
            numberOfPagesMedian = 464,
            coverId = null,
            coverUrl = null,
        )

        fakeRepository.searchResult = Result.success(listOf(sampleBook))
        viewModel.onQueryChanged("Clean")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectBook(sampleBook)

        val currentState = viewModel.uiState.value
        assertTrue(currentState is SearchUiState.Success)
        assertEquals(sampleBook, (currentState as SearchUiState.Success).selectedBook)
    }

    private class FakeBookRepository : BookRepository {
        var searchResult: Result<List<Book>> = Result.success(emptyList())
        var lastQuery: String? = null
        var delayMillis: Long = 0L

        override suspend fun searchBooks(query: String): Result<List<Book>> {
            if (delayMillis > 0) {
                delay(delayMillis.milliseconds)
            }
            lastQuery = query
            return searchResult
        }
    }
}
