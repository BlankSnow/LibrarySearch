package com.blank.librarysearch.data.cache

import com.blank.librarysearch.data.util.TimeProvider
import com.blank.librarysearch.domain.model.Book
import java.util.concurrent.ConcurrentHashMap

class InMemoryBookCache(
    private val timeProvider: TimeProvider,
) : BookCache {

    private val cache = ConcurrentHashMap<String, CachedSearchResult>()

    override fun get(query: String): List<Book>? {
        val normalizedKey = normalizeKey(query)
        val entry = cache[normalizedKey] ?: return null
        val now = timeProvider.currentTimeMillis()
        return if ((now - entry.timestamp) <= DEFAULT_TIME_TO_LIVE_MILLIS) {
            entry.books
        } else {
            cache.remove(normalizedKey)
            null
        }
    }

    override fun put(query: String, books: List<Book>) {
        val normalizedKey = normalizeKey(query)
        val timestamp = timeProvider.currentTimeMillis()
        cache[normalizedKey] = CachedSearchResult(books, timestamp)
    }

    override fun clear() {
        cache.clear()
    }

    private fun normalizeKey(query: String): String = query.trim().lowercase()

    companion object {
        const val DEFAULT_TIME_TO_LIVE_MILLIS = 3 * 60 * 1000L // 3 minutes
    }
}
