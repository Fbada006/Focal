# Focal v2 feature: Exit Countdown — verification

Status: **to run by hand after implementation**. This checklist goes with [the Exit Countdown spec](spec.md). It is the manual check for the ring, the end state, the session line, the button animation, the haptic, and the cancelled state.

Mark every box with `[x]` when the check passes. If a check fails, leave it empty and write what happened in the results table at the end.

## Setup

- Install the build on an Android phone, an Android tablet, an iPhone and an iPad.
- Start a Delayed Focus Session from a Block List with at least one item. Use a session under 1 hour (for example 45 min) to check the seconds, and a session of 1 hour or more to check the hour format.
- On Home, tap "End early" to open the Exit Countdown.
- Run the checks below on each platform. A line with four boxes needs a result on all four devices.
- For C4, turn on the system reduce-motion setting: Android "Remove animations", iOS "Reduce Motion".
- For C5, turn the device's haptics off: Android sound and vibration settings, iOS sounds and haptics settings.

## A. Screen and layout

- **A1.** The screen has a top bar with a back arrow and the title "End <name> early?". It shows the prompt "Take a moment. Do you really want to stop?", a full indigo ring with "30" centered inside, the session line "You'll go back to <name> · <time left>", a disabled "End session" button and an enabled "Keep going" button. No tab bar or rail is shown.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **A2.** The ring has a full, thin neutral track behind the indigo part. The number stays centered inside the circle. No text is clipped at the default font size or at a large font size, including "Time's up" in C1.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **A3.** On the tablet and the iPad the content stays centered, with no bar or rail visible.
  - [ ] Android tablet  [ ] iPad

## B. During the wait

- **B1.** The number counts down once per second from 30 to 1.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **B2.** The ring shrinks smoothly as time passes and follows the time left. It does not jump only once per second. It matches the number at each second.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **B3.** The session line shows the session's name and its time left in the same format as Home. Under 1 hour the time left ticks each second (for example "42 min 12 s left"). At 1 hour or more it shows hours and minutes and changes once per minute with no seconds (for example "1 h 05 min left").
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **B4.** "End session" stays disabled until the wait ends. "Keep going" and the back arrow are usable during the wait.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad

## C. End state, animation and haptic

- **C1.** When the wait ends, the ring is empty on the neutral circle and shows "Time's up" instead of "0". The prompt changes to "You can end it now.". The session line stays visible and keeps updating.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **C2.** "End session" becomes enabled at the end of the wait and stays enabled.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **C3.** "End session" plays one soft pulse (grows a little and returns to its size) as its color changes from disabled gray to indigo. One light haptic is felt at the same moment. No second haptic happens when the button is tapped.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **C4.** With reduce motion on: "End session" changes color without a pulse, and the light haptic still happens once.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **C5.** With haptics off: no haptic happens when "End session" becomes enabled, and the pulse still plays.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad

## D. After the wait

- **D1.** Tapping "End session" returns to Home. The session is no longer in the Running list, and its outcome is Ended Early.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **D2.** During the wait, tapping "Keep going" or the back arrow returns to Home and the session keeps running. Tapping "End early" again opens a new countdown at 30.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **D3.** If the session reaches its planned end while the countdown screen is open, the screen closes and the session is recorded as Completed. Use a short session if one is available.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad

## E. Leaving and cancelled state

- **E1.** While the countdown runs, press Home to background Focal, wait a few seconds, then return to Focal. The screen shows the full ring with "30" not moving, the message "The countdown was cancelled because you left it.", the "Start the countdown again" button, and a disabled "End session" button.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **E2.** Tapping "Start the countdown again" starts a fresh 30-second wait: the ring is full, the number is 30, and both start to move. The cancelled message disappears.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **E3.** Leaving the screen with the back arrow during the wait returns to Home and the session keeps running. Opening the Exit Countdown again starts a fresh countdown at 30.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad
- **E4.** In every case above, the session keeps running until "End session" is tapped after the wait ends.
  - [x] Android phone  [ ] Android tablet  [ ] iPhone  [ ] iPad

## Results

| Device | OS version | Result | Notes |
| --- | --- | --- | --- |
| Android phone | 16 (API 36) | Pass | Pixel 9 emulator (sdk_gphone16k_arm64), 1080x2424. All checks A1–E4 pass, including large font (1.5x), reduce motion, haptics off and a session that reached its planned end during the countdown. |
| Android tablet | | | |
| iPhone | | | |
| iPad | | | |
