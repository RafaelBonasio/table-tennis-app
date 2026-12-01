package com.rafaelbonasio.tabletennisapp.ui.screens

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.rafaelbonasio.tabletennisapp.BackButton
import com.rafaelbonasio.tabletennisapp.Res
import com.rafaelbonasio.tabletennisapp.SettingsSection
import com.rafaelbonasio.tabletennisapp.about_authors
import com.rafaelbonasio.tabletennisapp.about_title
import com.rafaelbonasio.tabletennisapp.app_name
import com.rafaelbonasio.tabletennisapp.model.AppInfo
import com.rafaelbonasio.tabletennisapp.ui.FancyScaffold
import com.rafaelbonasio.tabletennisapp.ui.FancyTopAppBar
import com.rafaelbonasio.tabletennisapp.ui.asymmetricBoundsTransform
import com.rafaelbonasio.tabletennisapp.ui.rememberDisplayRoundedCornerShape
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Serializable
data object AboutNavKey : NavKey

data object AboutSharedTransitionKey

@Composable
fun AboutScreen(
    appInfo: AppInfo,
    sharedTransitionScope: SharedTransitionScope,
    onNavigateBack: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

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
            }
        }
    }
}