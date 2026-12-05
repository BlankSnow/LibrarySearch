package com.blank.librarysearch.data.di

import com.blank.librarysearch.data.cache.BookCache
import com.blank.librarysearch.data.cache.InMemoryBookCache
import com.blank.librarysearch.data.remote.api.OpenLibraryApi
import com.blank.librarysearch.data.repository.BookRepositoryImpl
import com.blank.librarysearch.data.util.SystemTimeProvider
import com.blank.librarysearch.data.util.TimeProvider
import com.blank.librarysearch.domain.repository.BookRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val dataModule = module {
    single<TimeProvider> { SystemTimeProvider() }
    single<BookCache> { InMemoryBookCache(get()) }

    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    single<OpenLibraryApi> {
        val json: Json = get()
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(OpenLibraryApi.BASE_URL)
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenLibraryApi::class.java)
    }

    single<BookRepository> {
        BookRepositoryImpl(
            api = get(),
            cache = get()
        )
    }
}
