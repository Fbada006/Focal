package io.disruption.focal.ui.countdown

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.disruption.focal.ui.components.FocalTopBar
import io.disruption.focal.ui.mvi.CollectEffects
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ExitCountdownRoute(
    sessionId: String,
    onClose: () -> Unit,
    viewModel: ExitCountdownViewModel = koinViewModel(key = "countdown-$sessionId") { parametersOf(sessionId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel) { effect ->
        when (effect) {
            ExitCountdownEffect.Ended, ExitCountdownEffect.Close -> onClose()
        }
    }
    // The countdown only runs while this screen is in the foreground: going to the background or
    // leaving the screen cancels it, so it can't be waited out inside a blocked app.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onIntent(ExitCountdownIntent.Shown)
                Lifecycle.Event.ON_PAUSE -> viewModel.onIntent(ExitCountdownIntent.Left)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onIntent(ExitCountdownIntent.Left)
        }
    }
    ExitCountdownScreen(state, viewModel::onIntent, onBack = { viewModel.onIntent(ExitCountdownIntent.KeepGoingClicked) })
}

@Composable
fun ExitCountdownScreen(state: ExitCountdownState, onIntent: (ExitCountdownIntent) -> Unit, onBack: () -> Unit) {
    val reduceMotion = rememberReduceMotion()
    val lightHaptic = rememberLightHaptic()

    // The ring follows the countdown's end time, not the 1-second number tick. It is driven by
    // frame time, not by an animation spec, so the system motion scale can't make it jump: the
    // ring shows time left, so it must stay correct with reduce motion on.
    val ringProgress = remember { mutableFloatStateOf(1f) }
    LaunchedEffect(state.countdownEndsAt, state.cancelled, state.canConfirm) {
        when {
            state.cancelled || state.countdownEndsAt == null -> ringProgress.floatValue = 1f
            state.canConfirm -> ringProgress.floatValue = 0f
            else -> {
                val startProgress = state.ringProgress
                val remaining = state.remainingMillis.coerceAtLeast(1L)
                val startNanos = withFrameNanos { it }
                while (true) {
                    val frameNanos = withFrameNanos { it }
                    val elapsedMillis = (frameNanos - startNanos) / 1_000_000L
                    val done = elapsedMillis >= remaining
                    ringProgress.floatValue = if (done) {
                        0f
                    } else {
                        startProgress * (1f - elapsedMillis.toFloat() / remaining)
                    }
                    if (done) break
                }
            }
        }
    }

    // One soft pulse and one light haptic when "End session" becomes enabled. This also runs
    // when the screen opens with Confirm already enabled.
    val buttonPulse = remember { Animatable(1f) }
    LaunchedEffect(state.canConfirm) {
        if (state.canConfirm) {
            lightHaptic()
            if (!reduceMotion) {
                buttonPulse.animateTo(1.05f, tween(durationMillis = 150))
                buttonPulse.animateTo(1f, tween(durationMillis = 150))
            }
        } else {
            buttonPulse.snapTo(1f)
        }
    }

    Scaffold(topBar = { FocalTopBar("End ${state.sessionName} early?", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (state.canConfirm) "You can end it now." else "Take a moment. Do you really want to stop?",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            CountdownRing(
                progress = { ringProgress.floatValue },
                counter = state.counterText,
                ended = state.canConfirm,
            )
            if (state.sessionTimeLeft.isNotEmpty()) {
                Text(
                    state.sessionLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (state.cancelled) {
                Text(
                    "The countdown was cancelled because you left it.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(onClick = { onIntent(ExitCountdownIntent.RestartClicked) }) { Text("Start the countdown again") }
            }
            Button(
                onClick = { onIntent(ExitCountdownIntent.ConfirmClicked) },
                enabled = state.canConfirm,
                modifier = Modifier.fillMaxWidth().scale(buttonPulse.value),
            ) { Text("End session") }
            OutlinedButton(
                onClick = { onIntent(ExitCountdownIntent.KeepGoingClicked) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Keep going") }
        }
    }
}

@Composable
private fun CountdownRing(progress: () -> Float, counter: String, ended: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outlineVariant
    Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
        // Read the progress inside the draw lambda: each frame redraws the ring only, without
        // recomposing the screen.
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            val sweep = 360f * progress().coerceIn(0f, 1f)
            if (sweep > 0f) {
                drawArc(
                    color = primary,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = counter,
            style = if (ended) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
}
