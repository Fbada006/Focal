package io.disruption.focal.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The four tab icons, drawn here so the app doesn't need an icon library or SF Symbols.
 * Material uses filled shapes; iOS uses rounded strokes in the style of SF Symbols.
 */
internal fun TopLevelTab.navigationIcon(style: NavigationStyle): ImageVector = when (style) {
    NavigationStyle.Material -> when (this) {
        TopLevelTab.Home -> NavIconHome
        TopLevelTab.BlockLists -> NavIconBlockLists
        TopLevelTab.Schedules -> NavIconSchedules
        TopLevelTab.Stats -> NavIconStats
    }
    NavigationStyle.Ios -> when (this) {
        TopLevelTab.Home -> SfNavIconHome
        TopLevelTab.BlockLists -> SfNavIconBlockLists
        TopLevelTab.Schedules -> SfNavIconSchedules
        TopLevelTab.Stats -> SfNavIconStats
    }
}

private fun filledIcon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black), pathBuilder = block)
    }.build()

private fun strokedIcon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

private val NavIconHome: ImageVector by lazy {
    filledIcon("NavHome") {
        moveTo(10f, 20f)
        verticalLineToRelative(-6f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(6f)
        horizontalLineToRelative(5f)
        verticalLineToRelative(-8f)
        horizontalLineToRelative(3f)
        lineTo(12f, 3f)
        lineTo(2f, 12f)
        horizontalLineToRelative(3f)
        verticalLineToRelative(8f)
        close()
    }
}

private val NavIconBlockLists: ImageVector by lazy {
    filledIcon("NavBlockLists") {
        moveTo(3f, 13f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(3f, 17f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(3f, 9f)
        horizontalLineToRelative(2f)
        verticalLineTo(7f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(7f, 13f)
        horizontalLineToRelative(14f)
        verticalLineToRelative(-2f)
        horizontalLineTo(7f)
        verticalLineToRelative(2f)
        close()
        moveTo(7f, 17f)
        horizontalLineToRelative(14f)
        verticalLineToRelative(-2f)
        horizontalLineTo(7f)
        verticalLineToRelative(2f)
        close()
        moveTo(7f, 7f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(14f)
        verticalLineTo(7f)
        horizontalLineTo(7f)
        close()
    }
}

private val NavIconSchedules: ImageVector by lazy {
    filledIcon("NavSchedules") {
        moveTo(19f, 3f)
        horizontalLineToRelative(-1f)
        verticalLineTo(1f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        horizontalLineTo(8f)
        verticalLineTo(1f)
        horizontalLineTo(6f)
        verticalLineToRelative(2f)
        horizontalLineTo(5f)
        curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f)
        lineTo(3f, 19f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(14f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        verticalLineTo(5f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
        moveTo(19f, 19f)
        horizontalLineTo(5f)
        verticalLineTo(8f)
        horizontalLineToRelative(14f)
        verticalLineToRelative(11f)
        close()
        moveTo(7f, 10f)
        horizontalLineToRelative(5f)
        verticalLineToRelative(5f)
        horizontalLineTo(7f)
        close()
    }
}

private val NavIconStats: ImageVector by lazy {
    filledIcon("NavStats") {
        moveTo(5f, 9.2f)
        horizontalLineToRelative(3f)
        verticalLineTo(19f)
        horizontalLineTo(5f)
        close()
        moveTo(10.6f, 5f)
        horizontalLineToRelative(2.8f)
        verticalLineToRelative(14f)
        horizontalLineToRelative(-2.8f)
        close()
        moveTo(16.2f, 13f)
        horizontalLineTo(19f)
        verticalLineToRelative(6f)
        horizontalLineToRelative(-2.8f)
        close()
    }
}

private val SfNavIconHome: ImageVector by lazy {
    strokedIcon("SfNavHome") {
        moveTo(3f, 11f)
        lineTo(12f, 3f)
        lineTo(21f, 11f)
        moveTo(5.5f, 9.5f)
        verticalLineTo(20f)
        horizontalLineTo(9.5f)
        verticalLineTo(14f)
        horizontalLineTo(14.5f)
        verticalLineTo(20f)
        horizontalLineTo(18.5f)
        verticalLineTo(9.5f)
    }
}

private val SfNavIconBlockLists: ImageVector by lazy {
    strokedIcon("SfNavBlockLists") {
        moveTo(4f, 6f)
        lineTo(4.1f, 6f)
        moveTo(8.5f, 6f)
        horizontalLineTo(20f)
        moveTo(4f, 12f)
        lineTo(4.1f, 12f)
        moveTo(8.5f, 12f)
        horizontalLineTo(20f)
        moveTo(4f, 18f)
        lineTo(4.1f, 18f)
        moveTo(8.5f, 18f)
        horizontalLineTo(20f)
    }
}

private val SfNavIconSchedules: ImageVector by lazy {
    strokedIcon("SfNavSchedules") {
        moveTo(4f, 6f)
        horizontalLineTo(20f)
        verticalLineTo(20f)
        horizontalLineTo(4f)
        verticalLineTo(6f)
        moveTo(8f, 3f)
        verticalLineTo(6f)
        moveTo(16f, 3f)
        verticalLineTo(6f)
        moveTo(4f, 10f)
        horizontalLineTo(20f)
    }
}

private val SfNavIconStats: ImageVector by lazy {
    strokedIcon("SfNavStats") {
        moveTo(7f, 19f)
        verticalLineTo(12f)
        moveTo(12f, 19f)
        verticalLineTo(5f)
        moveTo(17f, 19f)
        verticalLineTo(14f)
    }
}
