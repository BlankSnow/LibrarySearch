package com.blank.librarysearch.domain.model

data class Book(
    val key: String,
    val title: String,
    val authors: List<String>,
    val publishers: List<String>,
    val firstPublishYear: Int?,
    val numberOfPagesMedian: Int?,
    val coverId: Long?,
    val coverUrl: String?
)
