package com.blank.librarysearch.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blank.librarysearch.domain.model.Book
import com.blank.librarysearch.domain.usecase.SearchBooksUseCase
import com.blank.librarysearch.ui.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.UnknownHostException
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val searchBooksUseCase: SearchBooksUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Empty())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        _uiState.value = SearchUiState.Empty(query = newQuery)
        searchBooks(newQuery)
    }

    fun searchBooks(query: String) {
        searchJob?.cancel()

        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            setEmptyState(query)
            return
        }

        searchJob = viewModelScope.launch {
            setLoadingState(query)
            delay(DEBOUNCE_MILLIS.milliseconds)
            searchBooksUseCase(trimmedQuery)
                .onSuccess { books -> setSuccessState(query, books) }
                .onFailure { throwable -> setErrorState(query, throwable) }
        }
    }

    fun retry() {
        searchBooks(_uiState.value.query)
    }

    fun selectBook(book: Book?) {
        val currentState = _uiState.value
        if (currentState is SearchUiState.Success) {
            _uiState.value = currentState.copy(selectedBook = book)
        }
    }

    fun clearError() {
        setEmptyState(_uiState.value.query)
    }

    private fun setEmptyState(query: String) {
        _uiState.update { SearchUiState.Empty(query = query) }
    }

    private fun setLoadingState(query: String) {
        _uiState.update { SearchUiState.Loading(query = query) }
    }

    private fun setSuccessState(query: String, books: List<Book>) {
        _uiState.update { SearchUiState.Success(query = query, books = books) }
    }

    private fun setErrorState(query: String, throwable: Throwable) {
        val resId = when (throwable) {
            is UnknownHostException,
            is IOException,
            -> R.string.error_network

            else -> R.string.error_unexpected
        }

        _uiState.update { SearchUiState.Error(query = query, messageResId = resId) }
    }

    companion object {
        const val DEBOUNCE_MILLIS = 300L
    }
}
