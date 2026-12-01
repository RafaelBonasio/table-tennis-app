package com.rafaelbonasio.tabletennisapp

import com.rafaelbonasio.tabletennisapp.model.AppInfo
import com.rafaelbonasio.tabletennisapp.model.Author
import com.rafaelbonasio.tabletennisapp.model.VersionInfo
import kotlinx.coroutines.flow.SharingStarted

object Configuration {
    const val REPO_OWNER_URL = "https://github.com/RafaelBonasio"

    const val REPO_URL = "$REPO_OWNER_URL/table-tennis-app"

    val appInfo = AppInfo(
        homepage = REPO_URL,
        version = VersionInfo(
            BuildKonfig.GIT_REVISION,
            "$REPO_URL/tree/${BuildKonfig.GIT_REVISION}"
        ),
        authors = listOf(
            Author("Rafael Bonasio", REPO_OWNER_URL)
        )
    )

    val defaultSharingStarted = SharingStarted.WhileSubscribed(5_000)
}