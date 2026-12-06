package com.blank.librarysearch.domain.usecase

import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository

class SearchBooksUseCase(
    private val bookRepository: BookRepository
) {
    suspend operator fun invoke(query: String): Result<List<Book>> {
        val sanitizedQuery = query.trim()
        if (sanitizedQuery.length < MIN_QUERY_LENGTH) {
            return Result.success(emptyList())
        }
        return bookRepository.searchBooks(sanitizedQuery)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}
