package io.disruption.focal.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.disruption.focal.ui.blocklists.AppsTabContent
import io.disruption.focal.ui.blocklists.BlockListEditorRoute
import io.disruption.focal.ui.blocklists.BlockListsRoute
import io.disruption.focal.ui.countdown.ExitCountdownRoute
import io.disruption.focal.ui.edit.EditSessionRoute
import io.disruption.focal.ui.help.BatteryHelpRoute
import io.disruption.focal.ui.home.HomeRoute
import io.disruption.focal.ui.navigation.BatteryHelp
import io.disruption.focal.ui.navigation.BlockListEditor
import io.disruption.focal.ui.navigation.BlockLists
import io.disruption.focal.ui.navigation.EditSession
import io.disruption.focal.ui.navigation.ExitCountdown
import io.disruption.focal.ui.navigation.FocalNavigationBar
import io.disruption.focal.ui.navigation.Home
import io.disruption.focal.ui.navigation.NavigationStyle
import io.disruption.focal.ui.navigation.Onboarding
import io.disruption.focal.ui.navigation.ScheduleEditor
import io.disruption.focal.ui.navigation.Schedules
import io.disruption.focal.ui.navigation.StartSession
import io.disruption.focal.ui.navigation.Stats
import io.disruption.focal.ui.navigation.TopLevelTab
import io.disruption.focal.ui.navigation.backTab
import io.disruption.focal.ui.navigation.restoresSavedStateOnSelect
import io.disruption.focal.ui.navigation.route
import io.disruption.focal.ui.navigation.shouldPopDetailBeforeSelect
import io.disruption.focal.ui.navigation.systemBackEnabled
import io.disruption.focal.ui.navigation.tabForRoute
import io.disruption.focal.ui.onboarding.OnboardingRoute
import io.disruption.focal.ui.schedules.ScheduleEditorRoute
import io.disruption.focal.ui.schedules.SchedulesRoute
import io.disruption.focal.ui.start.StartSessionRoute
import io.disruption.focal.ui.stats.StatsRoute
import io.disruption.focal.ui.theme.FocalTheme
import org.koin.compose.viewmodel.koinViewModel

/** Platform-specific pieces the shared screens host. */
class PlatformContent(
    val appsTab: AppsTabContent? = null,
    val navigationStyle: NavigationStyle = NavigationStyle.Material,
)

/** A tab something outside Focal asks it to select, such as the Android home-screen widget. */
enum class EntryScreen { Home, Stats }

/**
 * [entry], when set, selects that tab once navigation is ready, then reports through
 * [onEntryHandled] so the caller can clear it. Before onboarding is completed it is dropped.
 */
@Composable
fun App(
    platform: PlatformContent = PlatformContent(),
    entry: EntryScreen? = null,
    onEntryHandled: () -> Unit = {},
    root: RootViewModel = koinViewModel(),
) {
    FocalTheme {
        val onboardingCompleted by root.onboardingCompleted.collectAsStateWithLifecycle()
        val completed = onboardingCompleted ?: return@FocalTheme
        val nav = rememberNavController()
        val backStackEntry by nav.currentBackStackEntryAsState()
        val currentTab = tabForRoute(backStackEntry?.destination?.route)

        fun selectTab(tab: TopLevelTab) {
            // Drop detail screens above the current tab without saving them. A tab restores only
            // its root, never a detail screen that was open on top of it.
            val stack = nav.currentBackStack.value
            val top = stack.lastOrNull()
            if (shouldPopDetailBeforeSelect(top?.destination?.route)) {
                val root = stack.lastOrNull { tabForRoute(it.destination.route) != null }
                if (root != null) nav.popBackStack(root.destination.id, inclusive = false)
            }
            nav.navigate(tab.route) {
                // Home stays the root, so back from any tab goes Home. Saved tab state is restored,
                // except for Home, which must never restore a stack saved under the root.
                popUpTo<Home> { saveState = true }
                launchSingleTop = true
                restoreState = restoresSavedStateOnSelect(tab)
            }
        }

        LaunchedEffect(entry) {
            val target = entry ?: return@LaunchedEffect
            // Home is on the back stack once onboarding is completed, including when it was
            // completed in this activity after `completed` was read.
            val onboarded = runCatching { nav.getBackStackEntry<Home>() }.isSuccess
            if (onboarded) {
                selectTab(
                    when (target) {
                        EntryScreen.Home -> TopLevelTab.Home
                        EntryScreen.Stats -> TopLevelTab.Stats
                    },
                )
            }
            onEntryHandled()
        }

        val backState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val rail = maxWidth >= 600.dp
            if (rail && currentTab != null) {
                Row(Modifier.fillMaxSize()) {
                    FocalNavigationBar(
                        selected = currentTab,
                        onSelect = { selectTab(it) },
                        style = platform.navigationStyle,
                        rail = true,
                    )
                    FocalNavHost(
                        nav = nav,
                        completed = completed,
                        platform = platform,
                        onSelectTab = { selectTab(it) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    val hostModifier = if (currentTab != null) {
                        // The bar covers the system navigation inset, so screens don't pad for it again.
                        Modifier.weight(1f).fillMaxWidth().consumeWindowInsets(WindowInsets.navigationBars)
                    } else {
                        Modifier.weight(1f).fillMaxWidth()
                    }
                    FocalNavHost(
                        nav = nav,
                        completed = completed,
                        platform = platform,
                        onSelectTab = { selectTab(it) },
                        modifier = hostModifier,
                    )
                    if (currentTab != null) {
                        FocalNavigationBar(
                            selected = currentTab,
                            onSelect = { selectTab(it) },
                            style = platform.navigationStyle,
                            rail = false,
                        )
                    }
                }
            }
        }
        // System back from a tab goes to Home and keeps that tab's state for next time.
        // Composed after the NavHost so it wins while a tab root is shown; detail screens leave
        // back to the NavHost. On Home back is disabled and leaves the app.
        NavigationBackHandler(
            state = backState,
            isBackEnabled = systemBackEnabled(currentTab),
            onBackCompleted = {
                val target = currentTab?.let(::backTab) ?: return@NavigationBackHandler
                nav.popBackStack(target.route, inclusive = false, saveState = true)
            },
        )
    }
}

@Composable
private fun FocalNavHost(
    nav: NavHostController,
    completed: Boolean,
    platform: PlatformContent,
    onSelectTab: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = nav,
        startDestination = if (completed) Home else Onboarding,
        modifier = modifier,
    ) {
        composable<Onboarding> {
            OnboardingRoute(
                onStartFirstSession = {
                    nav.navigate(Home) { popUpTo<Onboarding> { inclusive = true } }
                    nav.navigate(StartSession)
                },
            )
        }
        composable<Home> {
            HomeRoute(
                onOpenStart = { nav.navigate(StartSession) },
                onOpenExitCountdown = { nav.navigate(ExitCountdown(it)) },
                onOpenEditSession = { nav.navigate(EditSession(it)) },
                onOpenHelp = { nav.navigate(BatteryHelp) },
            )
        }
        composable<BatteryHelp> { BatteryHelpRoute(onBack = { nav.popBackStack() }) }
        composable<Stats> { StatsRoute() }
        composable<Schedules> {
            SchedulesRoute(onOpenEditor = { nav.navigate(ScheduleEditor(it)) })
        }
        composable<ScheduleEditor> { entry ->
            ScheduleEditorRoute(entry.toRoute<ScheduleEditor>().id, onClose = { nav.popBackStack() })
        }
        composable<EditSession> { entry ->
            EditSessionRoute(entry.toRoute<EditSession>().sessionId, onClose = { nav.popBackStack() })
        }
        composable<ExitCountdown> { entry ->
            ExitCountdownRoute(entry.toRoute<ExitCountdown>().sessionId, onClose = { nav.popBackStack() })
        }
        composable<StartSession> {
            StartSessionRoute(
                onStarted = { nav.popBackStack() },
                onOpenBlockLists = { onSelectTab(TopLevelTab.BlockLists) },
                onBack = { nav.popBackStack() },
            )
        }
        composable<BlockLists> {
            BlockListsRoute(
                onOpenEditor = { nav.navigate(BlockListEditor(it)) },
            )
        }
        composable<BlockListEditor> { entry ->
            val route = entry.toRoute<BlockListEditor>()
            if (platform.appsTab != null) {
                BlockListEditorRoute(route.id, onClose = { nav.popBackStack() }, appsTab = platform.appsTab)
            } else {
                BlockListEditorRoute(route.id, onClose = { nav.popBackStack() })
            }
        }
    }
}
