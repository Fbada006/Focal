package io.disruption.focal.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.window.ComposeUIViewController
import io.disruption.focal.ui.apps.IosAppsTab
import io.disruption.focal.ui.navigation.NavigationStyle

/** A tab request from the iOS host, such as tapping the Shield's "Open Focal" notification. */
private val requestedEntry = mutableStateOf<EntryScreen?>(null)

/** Asks Focal to select the Home tab, for example when the user taps "Open Focal". */
fun openHomeTab() {
    requestedEntry.value = EntryScreen.Home
}

fun MainViewController() = ComposeUIViewController {
    App(
        platform = PlatformContent(
            appsTab = { blockListId, state -> IosAppsTab(blockListId, state) },
            navigationStyle = NavigationStyle.Ios,
        ),
        entry = requestedEntry.value,
        onEntryHandled = { requestedEntry.value = null },
    )
}
