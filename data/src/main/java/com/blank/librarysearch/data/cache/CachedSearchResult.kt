package com.blank.librarysearch.data.cache

import com.blank.librarysearch.domain.model.Book

internal data class CachedSearchResult(
    val books: List<Book>,
    val timestamp: Long,
)