package com.rafaelbonasio.tabletennisapp.ui.screens

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.util.author
import com.rafaelbonasio.tabletennisapp.BackButton
import com.rafaelbonasio.tabletennisapp.Configuration
import com.rafaelbonasio.tabletennisapp.Res
import com.rafaelbonasio.tabletennisapp.SettingsSection
import com.rafaelbonasio.tabletennisapp.about_authors
import com.rafaelbonasio.tabletennisapp.about_licenses
import com.rafaelbonasio.tabletennisapp.about_title
import com.rafaelbonasio.tabletennisapp.app_name
import com.rafaelbonasio.tabletennisapp.di.AboutLibrariesJsonProvider
import com.rafaelbonasio.tabletennisapp.model.AppInfo
import com.rafaelbonasio.tabletennisapp.ui.FancyScaffold
import com.rafaelbonasio.tabletennisapp.ui.FancyTopAppBar
import com.rafaelbonasio.tabletennisapp.ui.asymmetricBoundsTransform
import com.rafaelbonasio.tabletennisapp.ui.rememberDisplayRoundedCornerShape
import com.rafaelbonasio.tabletennisapp.ui.verticalFadingEdges
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Serializable
data object AboutNavKey : NavKey

data object AboutSharedTransitionKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    appInfo: AppInfo,
    libraries: List<Library>,
    sharedTransitionScope: SharedTransitionScope,
    onNavigateBack: () -> Unit
) {
    val hazeState = rememberHazeState()

    with (sharedTransitionScope) {
        FancyScaffold(
            hazeState,
            modifier = Modifier.sharedBounds(
                rememberSharedContentState(AboutSharedTransitionKey),
                LocalNavAnimatedContentScope.current,
                boundsTransform = asymmetricBoundsTransform,
                clipInOverlayDuringTransition = OverlayClip(rememberDisplayRoundedCornerShape())
            ),
            topBar = {
                FancyTopAppBar(
                    { Text(stringResource(Res.string.about_title)) },
                    hazeState,
                    { BackButton(onNavigateBack) }
                )
            }
        ) { paddingValues ->
            val uriHandler = LocalUriHandler.current

            var bottomSheetLibrary: Library? by remember { mutableStateOf(null) }

            LazyColumn(
                contentPadding = paddingValues,
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                // Header:

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(Res.string.app_name),
                            modifier = Modifier.clickable(onClick = { uriHandler.openUri(appInfo.homepage) }),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            appInfo.version.gitRevision,
                            modifier = Modifier.clickable(onClick = { uriHandler.openUri(appInfo.version.url) }),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Author(s):

                item {
                    SettingsSection(
                        pluralStringResource(
                            Res.plurals.about_authors,
                            appInfo.authors.size
                        ), Icons.Default.Person
                    ) { }
                }

                itemsIndexed(appInfo.authors) { index, author ->
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(author.homepage) },
                        shapes = ListItemDefaults.segmentedShapes(index, appInfo.authors.size),
                        colors = ListItemDefaults.segmentedColors(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Text(author.name)
                    }
                }

                // Licenses:

                item {
                    SettingsSection(stringResource(Res.string.about_licenses), Icons.Default.Notifications) { }
                }

                itemsIndexed(libraries) { index, library ->
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(library.website!!) },
                        shapes = ListItemDefaults.segmentedShapes(index, libraries.size),
                        colors = ListItemDefaults.segmentedColors(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column {
                            Row {
                                Text(library.uniqueId.substringAfter(':'))

                                library.artifactVersion?.let { artifactVersion ->
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        artifactVersion,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    library.author,
                                    modifier = Modifier
                                        .weight(1f)
                                        .basicMarquee(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                AssistChip(
                                    onClick = { bottomSheetLibrary = library },
                                    label = { Text(library.licenses.single().name) }
                                )
                            }
                        }
                    }
                }
            }

            if (bottomSheetLibrary != null) {
                val license = bottomSheetLibrary?.licenses?.single()

                if (license != null) {
                    ModalBottomSheet (
                        onDismissRequest = { bottomSheetLibrary = null },
                        dragHandle = null,
                        contentWindowInsets = { WindowInsets() }
                    ) {
                        val hazeState = rememberHazeState()

                        FancyScaffold(
                            hazeState,
                            topBar = {
                                FancyTopAppBar(
                                    title = { Text(license.name)},
                                    hazeState
                                )
                            }
                        ) { paddingValues ->
                            Column(Modifier
                                .padding(paddingValues)
                                .verticalFadingEdges(paddingValues)
                                .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    bottomSheetLibrary?.licenses?.single()?.licenseContent ?: ""
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class AboutViewModel(aboutLibrariesJsonProvider: AboutLibrariesJsonProvider) : ViewModel() {
    val libraries = flow {
        val json = aboutLibrariesJsonProvider.load()
        val libraries = Libs.Builder().withJson(json).build().libraries

        emit(libraries)
    }.stateIn(viewModelScope, Configuration.defaultSharingStarted, emptyList())
}