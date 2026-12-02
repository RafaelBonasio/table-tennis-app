package com.rafaelbonasio.tabletennisapp.di

fun interface AboutLibrariesJsonProvider {
    suspend fun load(): String
}