package com.blank.librarysearch.data.remote.mapper

import com.blank.librarysearch.data.remote.model.BookDto
import com.blank.librarysearch.domain.model.Book

fun BookDto.toDomain(): Book {
    val id = key.orEmpty()
    val coverUrl = coverI?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
    return Book(
        key = id,
        title = title.orEmpty(),
        authors = authorNames ?: emptyList(),
        publishers = publishers ?: emptyList(),
        firstPublishYear = firstPublishYear,
        numberOfPagesMedian = numberOfPagesMedian,
        coverId = coverI,
        coverUrl = coverUrl
    )
}
