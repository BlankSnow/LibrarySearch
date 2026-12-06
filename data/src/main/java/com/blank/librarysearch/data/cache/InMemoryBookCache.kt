package com.blank.librarysearch.data.cache

import com.blank.librarysearch.data.util.TimeProvider
import com.blank.librarysearch.domain.model.Book
import java.util.concurrent.ConcurrentHashMap

class InMemoryBookCache(
    private val timeProvider: TimeProvider,
    private val timeToLiveMillis: Long = DEFAULT_TIME_TO_LIVE_MILLIS,
) : BookCache {

    private val cache = ConcurrentHashMap<String, CachedSearchResult>()

    override fun get(query: String): List<Book>? {
        val now = timeProvider.currentTimeMillis()
        cleanupExpiredEntries(now)

        val normalizedKey = normalizeKey(query)
        return cache[normalizedKey]?.books
    }

    override fun put(query: String, books: List<Book>) {
        val now = timeProvider.currentTimeMillis()
        cleanupExpiredEntries(now)

        val normalizedKey = normalizeKey(query)
        cache[normalizedKey] = CachedSearchResult(books, now)
    }

    override fun clear() {
        cache.clear()
    }

    private fun cleanupExpiredEntries(now: Long) {
        cache.entries.removeIf { (_, value) ->
            (now - value.timestamp) > timeToLiveMillis
        }
    }

    private fun normalizeKey(query: String): String = query.trim().lowercase()

    companion object {
        const val DEFAULT_TIME_TO_LIVE_MILLIS = 3 * 60 * 1000L // 3 minutes
    }
}
