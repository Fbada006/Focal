package io.disruption.focal.ui.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TopLevelTabsTest {
    @Test
    fun theFourTopLevelRoutesMapToTheirTabsInOrder() {
        assertEquals(
            listOf(TopLevelTab.Home, TopLevelTab.BlockLists, TopLevelTab.Schedules, TopLevelTab.Stats),
            TopLevelTab.entries,
        )
        assertEquals(
            listOf("Home", "Block Lists", "Schedules", "Stats"),
            TopLevelTab.entries.map { it.label },
        )
        TopLevelTab.entries.forEach { tab ->
            assertEquals(tab, tabForRoute(tab.routeName))
        }
    }

    @Test
    fun screensAboveTheTabsSelectNoTab() {
        val detailRoutes = listOf(
            StartSession::class.qualifiedName,
            BlockListEditor::class.qualifiedName,
            ScheduleEditor::class.qualifiedName,
            ExitCountdown::class.qualifiedName,
            BatteryHelp::class.qualifiedName,
            Onboarding::class.qualifiedName,
        )
        detailRoutes.forEach { route ->
            assertNull(tabForRoute(route), "no tab for $route")
        }
        assertNull(tabForRoute(null))
    }

    @Test
    fun tabSelectionPopsDetailsWithoutSavingAndRestoresOnlyOtherTabs() {
        val detailRoutes = listOf(
            StartSession::class.qualifiedName,
            BlockListEditor::class.qualifiedName,
            ScheduleEditor::class.qualifiedName,
            ExitCountdown::class.qualifiedName,
            BatteryHelp::class.qualifiedName,
            Onboarding::class.qualifiedName,
        )
        detailRoutes.forEach { route ->
            assertTrue(shouldPopDetailBeforeSelect(route), "pop detail $route")
        }
        TopLevelTab.entries.forEach { tab ->
            assertFalse(shouldPopDetailBeforeSelect(tab.routeName), "no detail above ${tab.label}")
        }
        assertFalse(shouldPopDetailBeforeSelect(null))

        assertFalse(restoresSavedStateOnSelect(TopLevelTab.Home))
        assertEquals(
            listOf(TopLevelTab.BlockLists, TopLevelTab.Schedules, TopLevelTab.Stats),
            TopLevelTab.entries.filter(::restoresSavedStateOnSelect),
        )
    }

    @Test
    fun backHandlingIsEnabledOnlyOnNonHomeTabRoots() {
        assertFalse(systemBackEnabled(null))
        assertFalse(systemBackEnabled(TopLevelTab.Home))
        TopLevelTab.entries.filter { it != TopLevelTab.Home }.forEach { tab ->
            assertTrue(systemBackEnabled(tab), "back handled on ${tab.label}")
        }
    }

    @Test
    fun backFromTabsGoesHomeAndBackOnHomeLeavesTheApp() {
        assertNull(backTab(TopLevelTab.Home))
        assertEquals(TopLevelTab.Home, backTab(TopLevelTab.BlockLists))
        assertEquals(TopLevelTab.Home, backTab(TopLevelTab.Schedules))
        assertEquals(TopLevelTab.Home, backTab(TopLevelTab.Stats))
    }
}
