package io.disruption.focal.ui.navigation

/** The look of the bar and rail. The platform host picks the style; shared code does not check the platform. */
enum class NavigationStyle {
    /** Material 3 navigation bar and rail. */
    Material,

    /** iPhone and iPad: iOS-style icons, tint and layout. */
    Ios,
}
