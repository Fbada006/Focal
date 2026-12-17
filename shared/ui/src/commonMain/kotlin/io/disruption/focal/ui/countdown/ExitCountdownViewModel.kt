package io.disruption.focal.ui.countdown

import androidx.lifecycle.viewModelScope
import io.disruption.focal.core.model.FocusSession
import io.disruption.focal.core.model.FocusSessionId
import io.disruption.focal.core.session.CountdownResult
import io.disruption.focal.core.session.EXIT_COUNTDOWN
import io.disruption.focal.core.session.EndResult
import io.disruption.focal.core.session.ExitCountdown
import io.disruption.focal.core.session.FocusSessionService
import io.disruption.focal.ui.home.everySecond
import io.disruption.focal.ui.home.formatTimeLeft
import io.disruption.focal.ui.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Instant

data class ExitCountdownState(
    val sessionName: String = "",
    /** The running Focus Session's time left, in Home's format. */
    val sessionTimeLeft: String = "",
    val secondsLeft: Int = EXIT_COUNTDOWN.inWholeSeconds.toInt(),
    /** How much of the ring is full: 1 at 30 s, 0 when the wait ends. */
    val ringProgress: Float = 1f,
    /** Confirm stays disabled until the countdown has finished. */
    val canConfirm: Boolean = false,
    /** The countdown was cancelled by leaving it; it must be started again. */
    val cancelled: Boolean = false,
    /** End of the running countdown, so the screen can move the ring smoothly. */
    val countdownEndsAt: Instant? = null,
    val remainingMillis: Long = EXIT_COUNTDOWN.inWholeMilliseconds,
) {
    /** The text inside the ring: the seconds left, or the end text. */
    val counterText: String get() = if (canConfirm) "Time's up" else secondsLeft.toString()

    /** "You'll go back to <name> · <time left>", or just the time left when the name is empty. */
    val sessionLine: String
        get() = if (sessionName.isEmpty()) sessionTimeLeft else "You'll go back to $sessionName · $sessionTimeLeft"
}

sealed interface ExitCountdownIntent {
    /** The screen is visible: start the countdown, unless an earlier one was cancelled. */
    data object Shown : ExitCountdownIntent

    /** Start again after a cancelled countdown. */
    data object RestartClicked : ExitCountdownIntent

    /** The user left the screen or Focal went to the background: cancel the countdown. */
    data object Left : ExitCountdownIntent
    data object ConfirmClicked : ExitCountdownIntent
    data object KeepGoingClicked : ExitCountdownIntent
}

sealed interface ExitCountdownEffect {
    data object Ended : ExitCountdownEffect
    data object Close : ExitCountdownEffect
}

/** Ending a Delayed Focus Session early: wait 30 seconds, then confirm (stories 31–34). */
class ExitCountdownViewModel(
    sessionId: String,
    private val sessions: FocusSessionService,
    private val clock: Clock,
    ticks: Flow<Unit> = everySecond(),
) : MviViewModel<ExitCountdownState, ExitCountdownIntent, ExitCountdownEffect>(ExitCountdownState()) {
    private val id = FocusSessionId(sessionId)
    private var countdown: ExitCountdown? = null
    private var session: FocusSession? = null

    /** A start that hasn't come back from the service yet; leaving must cancel it too. */
    private var starting: Job? = null

    /** Turns Confirm on at the countdown's end, without waiting for the next 1-second tick. */
    private var endJob: Job? = null

    /** The screen has ended or closed; late intents (like Left on dispose) must do nothing. */
    private var closed = false

    /** Serializes start and cancel calls, so a late start can't undo a cancel. */
    private val ops = Mutex()

    /** Bumped on every start and cancel; a start whose number is stale does nothing. */
    private var revision = 0

    init {
        viewModelScope.launch {
            sessions.running.collect { running ->
                val current = running.firstOrNull { it.id == id }
                if (current == null) {
                    finish(ExitCountdownEffect.Close)
                } else {
                    session = current
                    render()
                }
            }
        }
        viewModelScope.launch { ticks.collect { render() } }
    }

    override fun onIntent(intent: ExitCountdownIntent) {
        if (closed) return
        when (intent) {
            ExitCountdownIntent.Shown -> if (countdown == null && !currentState.cancelled) begin()
            ExitCountdownIntent.RestartClicked -> begin()
            ExitCountdownIntent.Left -> cancel()
            ExitCountdownIntent.KeepGoingClicked -> {
                cancel()
                finish(ExitCountdownEffect.Close)
            }
            ExitCountdownIntent.ConfirmClicked -> viewModelScope.launch {
                when (sessions.confirmEndEarly(id)) {
                    is EndResult.Ended, EndResult.NotRunning -> finish(ExitCountdownEffect.Ended)
                    else -> render()
                }
            }
        }
    }

    private fun begin() {
        val myRevision = ++revision
        starting = viewModelScope.launch {
            ops.withLock {
                // A cancel or close came first: don't start a countdown in the service.
                if (myRevision != revision || closed) return@withLock
                when (val result = sessions.beginExitCountdown(id)) {
                    is CountdownResult.Started -> {
                        // A cancel came while the service was starting it: undo the start.
                        if (myRevision != revision || closed) {
                            sessions.cancelExitCountdown(id)
                        } else {
                            countdown = result.countdown
                            setState { copy(cancelled = false) }
                            render()
                            scheduleEnd()
                        }
                    }
                    else -> finish(ExitCountdownEffect.Close)
                }
            }
        }
    }

    /**
     * Leaving cancels the countdown, including one still starting: otherwise it could finish while
     * Focal is in the background and Confirm would be enabled without the wait (GLOSSARY).
     */
    private fun cancel() {
        val wasStarting = starting?.isActive == true
        if (countdown == null && !wasStarting) return
        revision++
        starting = null
        endJob?.cancel()
        endJob = null
        countdown = null
        setState {
            copy(
                cancelled = true,
                canConfirm = false,
                secondsLeft = EXIT_COUNTDOWN.inWholeSeconds.toInt(),
                ringProgress = 1f,
                countdownEndsAt = null,
                remainingMillis = EXIT_COUNTDOWN.inWholeMilliseconds,
            )
        }
        viewModelScope.launch {
            ops.withLock { sessions.cancelExitCountdown(id) }
        }
    }

    private fun scheduleEnd() {
        endJob?.cancel()
        val running = countdown ?: return
        val leftMillis = (running.endsAt - clock.now()).inWholeMilliseconds
        if (leftMillis <= 0) return
        endJob = viewModelScope.launch {
            delay(leftMillis)
            render()
        }
    }

    private fun finish(effect: ExitCountdownEffect) {
        if (closed) return
        closed = true
        revision++
        starting = null
        endJob?.cancel()
        endJob = null
        countdown = null
        emit(effect)
    }

    private fun render() {
        if (closed) return
        val now = clock.now()
        val currentSession = session
        val name = currentSession?.name ?: currentState.sessionName
        val timeLeft = currentSession?.let { formatTimeLeft(it.timeLeft(now)) } ?: currentState.sessionTimeLeft
        val runningCountdown = countdown
        if (runningCountdown == null) {
            setState { copy(sessionName = name, sessionTimeLeft = timeLeft) }
            return
        }
        val totalMillis = EXIT_COUNTDOWN.inWholeMilliseconds
        val leftMillis = (runningCountdown.endsAt - now).inWholeMilliseconds.coerceIn(0L, totalMillis)
        setState {
            copy(
                sessionName = name,
                sessionTimeLeft = timeLeft,
                secondsLeft = ((leftMillis + 999) / 1000).toInt(),
                ringProgress = leftMillis.toFloat() / totalMillis.toFloat(),
                canConfirm = runningCountdown.isFinished(now),
                countdownEndsAt = runningCountdown.endsAt,
                remainingMillis = leftMillis,
            )
        }
    }
}
