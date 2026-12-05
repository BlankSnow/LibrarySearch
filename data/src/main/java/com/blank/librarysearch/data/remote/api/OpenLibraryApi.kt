package com.blank.librarysearch.data.remote.api

import com.blank.librarysearch.data.remote.model.OpenLibrarySearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): OpenLibrarySearchResponseDto

    companion object {
        const val BASE_URL = "https://openlibrary.org/"
        const val DEFAULT_FIELDS = "key,title,author_name,first_publish_year,publisher,number_of_pages_median,cover_i"
    }
}
