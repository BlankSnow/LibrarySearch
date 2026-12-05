package com.blank.librarysearch.domain.usecase

import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.repository.BookRepository

class SearchBooksUseCase(
    private val bookRepository: BookRepository
) {
    suspend operator fun invoke(query: String): Result<List<Book>> {
        val sanitizedQuery = query.trim()
        if (sanitizedQuery.isEmpty()) {
            return Result.success(emptyList())
        }
        return bookRepository.searchBooks(sanitizedQuery)
    }
}
