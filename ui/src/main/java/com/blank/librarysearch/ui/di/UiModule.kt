package com.blank.librarysearch.ui.di

import com.blank.librarysearch.ui.search.SearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    viewModel { SearchViewModel(get()) }
}
