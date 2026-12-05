package com.blank.librarysearch.data.remote.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
@Serializable
data class OpenLibrarySearchResponseDto(
    @SerialName("docs") val docs: List<BookDto> = emptyList(),
)

@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
@Serializable
data class BookDto(
    @SerialName("key") val key: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("author_name") val authorNames: List<String>? = null,
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("publisher") val publishers: List<String>? = null,
    @SerialName("number_of_pages_median") val numberOfPagesMedian: Int? = null,
    @SerialName("cover_i") val coverI: Long? = null,
)
