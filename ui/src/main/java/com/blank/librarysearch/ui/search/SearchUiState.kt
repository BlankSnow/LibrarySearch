package com.blank.librarysearch.ui.search

import androidx.annotation.StringRes
import com.blank.librarysearch.domain.model.Book

sealed interface SearchUiState {
    val query: String

    data class Empty(
        override val query: String = "",
    ) : SearchUiState

    data class Loading(
        override val query: String,
    ) : SearchUiState

    data class Success(
        override val query: String,
        val books: List<Book>,
        val selectedBook: Book? = null,
    ) : SearchUiState

    data class Error(
        override val query: String,
        @get:StringRes val messageResId: Int,
    ) : SearchUiState
}
