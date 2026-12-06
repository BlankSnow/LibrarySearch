package com.blank.librarysearch.domain.usecase

import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchBooksUseCaseTest {

    private lateinit var fakeRepository: FakeBookRepository
    private lateinit var searchBooksUseCase: SearchBooksUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeBookRepository()
        searchBooksUseCase = SearchBooksUseCase(fakeRepository)
    }

    @Test
    fun `invoke with query shorter than 3 characters returns success empty list without calling repository`() = runTest {
        val result = searchBooksUseCase("  ab  ")

        assertTrue(result.isSuccess)
        assertEquals(emptyList<Book>(), result.getOrNull())
        assertNull(fakeRepository.lastQuery)
    }

    @Test
    fun `invoke with valid query trims whitespace and returns repository books`() = runTest {
        val expectedBooks = listOf(
            Book(
                key = "key1",
                title = "Book Title",
                authors = listOf("Jose Casado"),
                publishers = listOf("Editorial Guerrero"),
                firstPublishYear = 2009,
                numberOfPagesMedian = 500,
                coverId = 12345L,
                coverUrl = "https://covers.openlibrary.org/b/id/12345-M.jpg",
            )
        )
        fakeRepository.searchResult = Result.success(expectedBooks)

        val result = searchBooksUseCase("  Kotlin  ")

        assertTrue(result.isSuccess)
        assertEquals(expectedBooks, result.getOrNull())
        assertEquals("Kotlin", fakeRepository.lastQuery)
    }

    @Test
    fun `invoke when repository fails returns failure result`() = runTest {
        val exception = RuntimeException("Network error")
        fakeRepository.searchResult = Result.failure(exception)

        val result = searchBooksUseCase("Error")

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        assertEquals("Error", fakeRepository.lastQuery)
    }

    private class FakeBookRepository : BookRepository {
        var searchResult: Result<List<Book>> = Result.success(emptyList())
        var lastQuery: String? = null

        override suspend fun searchBooks(query: String): Result<List<Book>> {
            lastQuery = query
            return searchResult
        }
    }
}
