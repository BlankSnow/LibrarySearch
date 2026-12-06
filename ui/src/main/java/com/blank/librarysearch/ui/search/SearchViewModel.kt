package com.blank.librarysearch.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.usecase.SearchBooksUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val searchBooksUseCase: SearchBooksUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchBooks(newQuery)
    }

    fun searchBooks(query: String) {
        searchJob?.cancel()

        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    books = emptyList(),
                    errorMessage = null
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = searchBooksUseCase(trimmedQuery)

            result.fold(
                onSuccess = { books ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            books = books,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message.orEmpty()
                        )
                    }
                }
            )
        }
    }

    fun retry() {
        clearError()
        searchBooks(_uiState.value.query)
    }

    fun selectBook(book: Book?) {
        _uiState.update { it.copy(selectedBook = book) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
