package com.rafaelbonasio.tabletennisapp.di

import com.rafaelbonasio.tabletennisapp.R
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single {
        AboutLibrariesJsonProvider {
            androidContext().resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use { it.readText() }
        }
    }
}