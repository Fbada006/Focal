package io.disruption.focal.ui.countdown

import androidx.compose.runtime.Composable

/** Whether the platform's reduce-motion setting is on. */
@Composable
internal expect fun rememberReduceMotion(): Boolean

/** Play one light haptic, if the platform's haptic setting is on. */
@Composable
internal expect fun rememberLightHaptic(): () -> Unit
