package com.blank.librarysearch.ui.search

import app.cash.turbine.test
import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository
import com.blank.librarysearch.domain.usecase.SearchBooksUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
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
        assertEquals("", state.query)
        assertFalse(state.isLoading)
        assertTrue(state.books.isEmpty())
        assertNull(state.errorMessage)
        assertNull(state.selectedBook)
    }

    @Test
    fun `onQueryChanged with blank string clears search books`() = runTest(testDispatcher) {
        viewModel.uiState.test {
            assertEquals("", awaitItem().query)

            viewModel.onQueryChanged("   ")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = awaitItem()
            assertEquals("   ", state.query)
            assertFalse(state.isLoading)
            assertTrue(state.books.isEmpty())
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
            assertTrue(stateLoading.isLoading)

            testDispatcher.scheduler.advanceUntilIdle()

            val stateSuccess = awaitItem()
            assertFalse(stateSuccess.isLoading)
            assertEquals(sampleBooks, stateSuccess.books)
            assertNull(stateSuccess.errorMessage)
        }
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
        assertEquals("New", finalState.query)
        assertEquals(newBooks, finalState.books)
        assertEquals("New", fakeRepository.lastQuery)
    }

    @Test
    fun `selectBook updates selectedBook in state`() {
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

        viewModel.selectBook(sampleBook)

        assertEquals(sampleBook, viewModel.uiState.value.selectedBook)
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
