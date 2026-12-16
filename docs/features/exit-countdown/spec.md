# Focal v2 feature: Exit Countdown

Status: **decided**. This file records the agreed design. It is the source of truth for the Exit Countdown work; [the v2 roadmap](../../specs/v2.md) only points at it.

Terms follow [GLOSSARY.md](../../../GLOSSARY.md); decisions follow [docs/adr/](../../adr/).

## Why

Ending a Delayed Focus Session early first needs a 30-second Exit Countdown. Today the screen is plain text and a number. It does not show how much of the wait is left at a glance, the end state ("0" and "You can end it now.") is weak, and the screen does not say which Focus Session keeps running if the user changes their mind. This feature makes the wait easy to read, the end moment clear, and the cost of going back visible.

## Scope

- A circular progress ring around the countdown number.
- "Time's up" in place of "0" when the wait ends.
- Show the Focus Session the user goes back to: its name and its time left.
- One soft pulse and one light haptic when "End session" becomes enabled.
- A manual verification document: [verification.md](verification.md).

The v1 rules stay as they are: the wait is 30 seconds, Confirm stays disabled until it ends, leaving cancels the countdown, and the Focus Session keeps running until the user confirms. The screen stays a detail screen, so the tab bar or rail is not shown (see [the Navigation spec](../navigation/spec.md)).

## Screen

From top to bottom:

- Top bar with a back arrow and the title "End <name> early?".
- Prompt above the ring: "Take a moment. Do you really want to stop?" during the wait; "You can end it now." when it ends.
- Circular ring with the counter in the middle: 30 down to 1, then "Time's up".
- One line under the ring: "You'll go back to <name> · <time left>".
- When cancelled only: "The countdown was cancelled because you left it." and the "Start the countdown again" button.
- "End session" button, disabled until the wait ends.
- "Keep going" button.

## Decisions

### Ring and counter

1. **The ring empties as time runs out.** It starts full at 30 s and gets shorter as time passes. It is empty when the counter changes to "Time's up". The ring and the number both show time left.
2. **The ring moves smoothly; the number changes once per second.** The ring follows the time left, not the 1-second tick.

### End state and session line

3. **The screen shows the Focus Session the user goes back to on one line under the ring:** `You'll go back to <name> · <time left>`. The time left uses the same format as Home: under 1 hour it shows minutes and seconds and ticks each second (for example `42 min 12 s left`); at 1 hour or more it shows hours and minutes with no seconds and changes once per minute (for example `1 h 05 min left`). The line stays visible in the end state: if the user does not confirm, the session keeps running. If the session's planned end passes during the countdown, the screen closes as it does today.
4. **The end state:** the ring text changes from the number to **"Time's up"**, in a smaller text style so it fits inside the circle. The sentence above the ring changes from "Take a moment. Do you really want to stop?" to **"You can end it now."**.

### Style and feedback

5. **Ring style:** the shrinking part is Focal indigo (`primary`). A full, thin neutral track stays visible behind it. When the ring is empty, the neutral circle still frames "Time's up".
6. **Button animation:** when "End session" becomes enabled, it plays one soft pulse: it grows by about 5% and returns to its size in about 300 ms, while its color changes from disabled gray to active indigo. If the system's reduce-motion setting is on, the pulse is skipped and only the color changes.
7. **Haptic:** one light haptic when "End session" becomes enabled, together with the pulse. Tapping "End session" keeps only the normal button feedback. If the system's haptics are off, nothing happens.

### Cancelled state

8. **Cancelled state:** after the user leaves the countdown and returns, the ring is full, the number is 30 and nothing moves. The cancelled message and the "Start the countdown again" button show below, as they do today. The next start begins a fresh 30-second wait.

### Implementation and testing

9. **One shared screen.** The ring, counter, session line and animation live in the shared Compose UI, in the existing Exit Countdown screen. No platform-specific screen and no new UI library.
10. **System settings apply.** Reduce motion uses the platform setting (Android: "Remove animations"; iOS: "Reduce Motion"). Haptics follow the device's haptic setting. Focal adds no motion or haptic setting of its own.
11. **Tests:** the existing core and view-model tests for the Exit Countdown stay. Add unit tests for any new state: ring progress, end text, and the session line's time left. Check the UI by hand on an Android phone, an Android tablet, an iPhone and an iPad, using [verification.md](verification.md). No Compose UI test library in v2.

## Done when

- [ ] The ring starts full at 30 s, shrinks smoothly, and is empty at the end; the number changes once per second.
- [ ] The ring is indigo on a neutral track, and "Time's up" replaces "0" inside the ring.
- [ ] The prompt changes to "You can end it now." when the wait ends.
- [ ] The session line shows "You'll go back to <name> · <time left>" in Home's format: minutes and seconds below 1 hour, hours and minutes from 1 hour on.
- [ ] "End session" enables with one soft pulse and one light haptic; reduce motion skips the pulse; haptics off skips the haptic.
- [ ] In the cancelled state, the ring is full, the number is 30, and the restart button is shown.
- [ ] The v1 rules still hold: Confirm stays disabled until the wait ends, leaving cancels, and the session keeps running until the user confirms.
- [ ] The manual checks in [verification.md](verification.md) pass on Android phone, Android tablet, iPhone and iPad.
- [ ] Unit tests cover the new countdown state.

## Out of scope

- A configurable Exit Countdown length, Break length or Break count.
- Changes to Strictness rules, the Shield, Home, Navigation or other screens.
- A haptic when tapping "End session".
- A motion or haptic setting inside Focal; the system settings apply.
- Compose UI tests.

## Open questions

None.

## Related

- [v2 roadmap](../../specs/v2.md)
- [Verification checklist](verification.md)
- [Navigation spec](../navigation/spec.md)
- [ADR 0004: shared Compose UI with SwiftUI islands](../../adr/0004-shared-compose-ui-with-swiftui-islands.md)
- [ADR 0011: hand-rolled MVI for UI](../../adr/0011-hand-rolled-mvi-for-ui.md)
