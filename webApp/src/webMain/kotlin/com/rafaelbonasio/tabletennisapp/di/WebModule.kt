package com.rafaelbonasio.tabletennisapp.di

import com.rafaelbonasio.tabletennisapp.web.BuildKonfig
import com.rafaelbonasio.tabletennisapp.web.Res
import org.koin.dsl.module
import org.w3c.dom.Worker

val webModule = module {
    single<SqliteWorkerFactory> {
        SqliteWorkerFactory { SqliteWorker.createWorker() }
    }

    single<AboutLibrariesJsonProvider> {
        AboutLibrariesJsonProvider {
            Res.readBytes(BuildKonfig.ABOUTLIBRARIES_JSON_PATH).decodeToString()
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsModule("sqlite-worker")
external object SqliteWorker {
    fun createWorker(): Worker
}