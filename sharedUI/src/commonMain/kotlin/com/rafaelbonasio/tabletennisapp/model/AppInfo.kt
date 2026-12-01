package com.rafaelbonasio.tabletennisapp.model

data class AppInfo(val homepage: String, val version: VersionInfo, val authors: List<Author>)

data class VersionInfo(val gitRevision: String, val url: String)

data class Author(val name: String, val homepage: String)