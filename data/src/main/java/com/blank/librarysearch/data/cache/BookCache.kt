package com.blank.librarysearch.data.cache

import com.blank.librarysearch.domain.model.Book

interface BookCache {
    fun get(query: String): List<Book>?
    fun put(query: String, books: List<Book>)
    fun clear()
}

