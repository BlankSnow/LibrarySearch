package com.blank.librarysearch.ui.search

import com.blank.librarysearch.domain.model.Book

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val books: List<Book> = emptyList(),
    val errorMessage: String? = null,
    val selectedBook: Book? = null,
)
