package com.blank.librarysearch.domain.di

import com.blank.librarysearch.domain.usecase.SearchBooksUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { SearchBooksUseCase(get()) }
}
