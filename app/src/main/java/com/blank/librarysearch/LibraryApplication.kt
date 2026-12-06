package com.blank.librarysearch

import android.app.Application
import com.blank.librarysearch.data.di.dataModule
import com.blank.librarysearch.domain.di.domainModule
import com.blank.librarysearch.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class LibraryApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@LibraryApplication)
            modules(domainModule, dataModule, uiModule)
        }
    }
}
