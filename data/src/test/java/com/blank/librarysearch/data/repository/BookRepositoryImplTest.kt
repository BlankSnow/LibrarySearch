package com.blank.librarysearch.data.repository

import com.blank.librarysearch.data.cache.InMemoryBookCache
import com.blank.librarysearch.data.remote.api.OpenLibraryApi
import com.blank.librarysearch.data.remote.model.BookDto
import com.blank.librarysearch.data.remote.model.OpenLibrarySearchResponseDto
import com.blank.librarysearch.data.util.TimeProvider
import com.blank.librarysearch.domain.model.Book
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BookRepositoryImplTest {

    private var currentTime = 1000L
    private val timeProvider = TimeProvider { currentTime }
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var cache: InMemoryBookCache
    private lateinit var fakeApi: FakeOpenLibraryApi
    private lateinit var repository: BookRepositoryImpl

    @Before
    fun setUp() {
        currentTime = 1000L
        cache = InMemoryBookCache(timeProvider = timeProvider)
        fakeApi = FakeOpenLibraryApi()
        repository = BookRepositoryImpl(
            api = fakeApi,
            cache = cache,
            ioDispatcher = testDispatcher
        )
    }

    @Test
    fun `searchBooks when cache contains valid data returns cached books without API call`() = runTest(testDispatcher) {
        val cachedBooks = listOf(
            Book(
                key = "key1",
                title = "Cached Book",
                authors = listOf("Cached Author"),
                publishers = listOf("Cached Publisher"),
                firstPublishYear = 2020,
                numberOfPagesMedian = 200,
                coverId = 1L,
                coverUrl = "https://covers.openlibrary.org/b/id/1-M.jpg",
            )
        )
        cache.put("kotlin", cachedBooks)

        val result = repository.searchBooks("kotlin")

        assertTrue(result.isSuccess)
        assertEquals(cachedBooks, result.getOrNull())
        assertEquals(0, fakeApi.apiCallCount)
    }

    @Test
    fun `searchBooks when cache miss calls API maps DTOs puts in cache and returns books`() = runTest(testDispatcher) {
        val responseDto = OpenLibrarySearchResponseDto(
            docs = listOf(
                BookDto(
                    key = "key2",
                    title = "Remote Book",
                    authorNames = listOf("Remote Author"),
                    firstPublishYear = 2022,
                    publishers = listOf("Remote Publisher"),
                    numberOfPagesMedian = 300,
                    coverI = 999L,
                )
            )
        )
        fakeApi.responseDto = responseDto

        val result = repository.searchBooks("android")

        assertTrue(result.isSuccess)
        val books = result.getOrNull()
        assertEquals(1, books?.size)
        assertEquals("Remote Book", books?.first()?.title)
        assertEquals("https://covers.openlibrary.org/b/id/999-M.jpg", books?.first()?.coverUrl)

        assertEquals(1, fakeApi.apiCallCount)
        assertEquals("android", fakeApi.lastQuery)

        val cachedResult = cache.get("android")
        assertEquals(books, cachedResult)
    }

    @Test
    fun `searchBooks when API throws exception returns failure Result`() = runTest(testDispatcher) {
        val exception = RuntimeException("Server error")
        fakeApi.exceptionToThrow = exception

        val result = repository.searchBooks("error")

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        assertEquals(1, fakeApi.apiCallCount)
    }

    private class FakeOpenLibraryApi : OpenLibraryApi {
        var responseDto: OpenLibrarySearchResponseDto = OpenLibrarySearchResponseDto()
        var exceptionToThrow: Exception? = null
        var apiCallCount = 0
        var lastQuery: String? = null

        override suspend fun searchBooks(query: String, fields: String): OpenLibrarySearchResponseDto {
            apiCallCount++
            lastQuery = query
            exceptionToThrow?.let { throw it }
            return responseDto
        }
    }
}
