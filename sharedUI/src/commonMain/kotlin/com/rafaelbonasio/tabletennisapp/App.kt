package com.rafaelbonasio.tabletennisapp

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.rafaelbonasio.tabletennisapp.core.MatchEvent
import com.rafaelbonasio.tabletennisapp.ui.noneTransitionSpec
import com.rafaelbonasio.tabletennisapp.ui.screens.AboutNavKey
import com.rafaelbonasio.tabletennisapp.ui.screens.AboutScreen
import com.rafaelbonasio.tabletennisapp.ui.screens.AboutViewModel
import com.rafaelbonasio.tabletennisapp.ui.theme.TableTennisAppTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(RootNavKey::class)
            subclass(SettingsNavKey::class)
            subclass(MatchNavKey::class)
            subclass(AboutNavKey::class)
        }
    }
}

@Composable
fun App() {
    val backStack = rememberNavBackStack(navigationConfiguration, RootNavKey)

    val settingsViewModel: SettingsViewModel = koinViewModel()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    SharedTransitionLayout {
        TableTennisAppTheme(settingsState.theme, settingsState.isDynamicColorEnabled, settingsState.blurRadiusDp.dp) {
            NavDisplay(
                backStack = backStack,
                entryProvider = entryProvider {
                    entry<RootNavKey> {
                        val coroutineScope = rememberCoroutineScope()

                        RootScreen(
                            listOf(
                                Tab(
                                    stringResource(Res.string.scoreboard_title),
                                    Icons.Default.DateRange,
                                    { paddingValues ->
                                        val historyViewModel: HistoryViewModel = koinViewModel()
                                        val matches by historyViewModel.matches.collectAsStateWithLifecycle()

                                        HistoryTab(
                                            matches,
                                            this@SharedTransitionLayout,
                                            { id, player1, player2, rules ->
                                                coroutineScope.launch {
                                                    historyViewModel.newMatch(id, player1, player2, rules)
                                                    backStack.add(MatchNavKey(id))
                                                }
                                            },
                                            { match ->
                                                backStack.add(MatchNavKey(match.id))
                                            },
                                            { matches ->
                                                coroutineScope.launch {
                                                    historyViewModel.deleteMatches(matches)
                                                }
                                            },
                                            { backStack.add(SettingsNavKey) },
                                            paddingValues
                                        )
                                    }
                                ),

                                getPlaceholderTab(),
                                getPlaceholderTab()
                            )
                        )
                    }

                    entry<SettingsNavKey> {
                        val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

                        SettingsScreen(
                            uiState,
                            this@SharedTransitionLayout,
                            { backStack.removeLastOrNull() },
                            { backStack.add(AboutNavKey) },
                            settingsViewModel::updateTheme,
                            settingsViewModel::updateDynamicColor,
                            settingsViewModel::updateBlurRadius
                        )
                    }

                    entry<MatchNavKey> { navKey ->
                        val matchViewModel: MatchViewModel = koinViewModel(key = navKey.matchId.toString()) {
                            parametersOf(navKey.matchId)
                        }
                        val uiState by matchViewModel.uiState.collectAsStateWithLifecycle()

                        MatchScreen(
                            uiState,
                            this@SharedTransitionLayout,
                            { backStack.removeLastOrNull() },
                            {
                                matchViewModel.addEvent(MatchEvent.Canceled)
                                backStack.removeLastOrNull()
                            },
                            matchViewModel::addEvent
                        )
                    }

                    entry<AboutNavKey> {
                        val viewModel: AboutViewModel = koinViewModel()
                        val libraries by viewModel.libraries.collectAsStateWithLifecycle()

                        AboutScreen(
                            Configuration.appInfo,
                            libraries,
                            this@SharedTransitionLayout,
                            backStack::removeLastOrNull
                        )
                    }
                },

                // Rely entirely on shared bounds transition animations:
                transitionSpec = { noneTransitionSpec },
                popTransitionSpec = { noneTransitionSpec },
                predictivePopTransitionSpec = { noneTransitionSpec }
            )
        }
    }
}

@Composable
fun BackButton(onNavigateBack: () -> Unit) {
    IconButton(onClick = onNavigateBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.action_back))
    }
}
