package com.blank.librarysearch.data.repository

import com.blank.librarysearch.data.cache.BookCache
import com.blank.librarysearch.data.remote.api.OpenLibraryApi
import com.blank.librarysearch.data.remote.mapper.toDomain
import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookRepositoryImpl(
    private val api: OpenLibraryApi,
    private val cache: BookCache,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BookRepository {

    override suspend fun searchBooks(query: String): Result<List<Book>> = withContext(ioDispatcher) {
        val cached = cache.get(query)
        if (cached != null) {
            return@withContext Result.success(cached)
        }

        runCatching {
            val response = api.searchBooks(query = query)
            val books = response.docs.map { it.toDomain() }
            cache.put(query, books)
            books
        }
    }
}
