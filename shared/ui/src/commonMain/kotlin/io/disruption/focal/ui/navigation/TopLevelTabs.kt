package io.disruption.focal.ui.navigation

import kotlin.reflect.KClass

/** The four top-level destinations, in the order they show in the navigation bar. */
enum class TopLevelTab(
    val label: String,
    val routeClass: KClass<*>,
) {
    Home("Home", io.disruption.focal.ui.navigation.Home::class),
    BlockLists("Block Lists", io.disruption.focal.ui.navigation.BlockLists::class),
    Schedules("Schedules", io.disruption.focal.ui.navigation.Schedules::class),
    Stats("Stats", io.disruption.focal.ui.navigation.Stats::class),
}

/** The route to navigate to for this tab. */
val TopLevelTab.route: Any
    get() = when (this) {
        TopLevelTab.Home -> io.disruption.focal.ui.navigation.Home
        TopLevelTab.BlockLists -> io.disruption.focal.ui.navigation.BlockLists
        TopLevelTab.Schedules -> io.disruption.focal.ui.navigation.Schedules
        TopLevelTab.Stats -> io.disruption.focal.ui.navigation.Stats
    }

/** Navigation Compose stores a typed route under its serial name, the class's full name. */
val TopLevelTab.routeName: String get() = routeClass.qualifiedName!!

/** The tab selected when [route] is the current destination, or null for a screen above the tabs. */
fun tabForRoute(route: String?): TopLevelTab? =
    TopLevelTab.entries.firstOrNull { it.routeName == route }

/** True when a detail screen is above the tabs, so selecting a tab pops it without saving it. */
fun shouldPopDetailBeforeSelect(route: String?): Boolean =
    route != null && tabForRoute(route) == null

/** Only tabs other than Home restore their saved state when selected. */
fun restoresSavedStateOnSelect(tab: TopLevelTab): Boolean = tab != TopLevelTab.Home

/** System back is handled on non-Home tab roots. On Home and detail screens it is not. */
fun systemBackEnabled(tab: TopLevelTab?): Boolean =
    tab != null && tab != TopLevelTab.Home

/** Where system back goes from [tab]. Null means back leaves the app. */
fun backTab(tab: TopLevelTab): TopLevelTab? =
    if (tab == TopLevelTab.Home) null else TopLevelTab.Home
