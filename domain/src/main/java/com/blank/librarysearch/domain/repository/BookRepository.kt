package com.blank.librarysearch.domain.repository

import com.blank.librarysearch.domain.model.Book

interface BookRepository {
    suspend fun searchBooks(query: String): Result<List<Book>>
}
