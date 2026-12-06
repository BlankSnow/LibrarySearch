package com.blank.librarysearch.data.cache

import com.blank.librarysearch.data.util.TimeProvider
import com.blank.librarysearch.domain.model.Book
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class InMemoryBookCacheTest {

    private var currentTime = 1000L
    private val timeProvider = TimeProvider { currentTime }
    private val ttlMillis = 180_000L
    private lateinit var cache: InMemoryBookCache

    private val sampleBooks = listOf(
        Book(
            key = "key1",
            title = "Book Title",
            authors = listOf("Jose Casado"),
            publishers = listOf("Guerrero"),
            firstPublishYear = 2012,
            numberOfPagesMedian = 300,
            coverId = 123L,
            coverUrl = "https://covers.openlibrary.org/b/id/123-M.jpg",
        )
    )

    @Before
    fun setUp() {
        currentTime = 1000L
        cache = InMemoryBookCache(timeProvider = timeProvider, timeToLiveMillis = ttlMillis)
    }

    @Test
    fun `get returns null when key is not cached`() {
        assertNull(cache.get("kotlin"))
    }

    @Test
    fun `put and get before TTL returns cached books with normalized key`() {
        cache.put("  KOTLIN  ", sampleBooks)

        val result = cache.get("kotlin")

        assertEquals(sampleBooks, result)
    }

    @Test
    fun `get after TTL returns null and removes expired cache`() {
        cache.put("kotlin", sampleBooks)

        currentTime += ttlMillis + 1L

        val result = cache.get("kotlin")

        assertNull(result)
        assertNull(cache.get("kotlin"))
    }

    @Test
    fun `get or put evicts expired items for other keys`() {
        cache.put("kotlin", sampleBooks)

        currentTime += ttlMillis + 1L

        assertNull(cache.get("java"))

        assertNull(cache.get("kotlin"))
    }

    @Test
    fun `clear removes all cached items`() {
        cache.put("kotlin", sampleBooks)
        cache.clear()

        assertNull(cache.get("kotlin"))
    }
}
