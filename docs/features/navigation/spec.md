# Focal v2 feature: Navigation

Status: **decided**. This file records the agreed design. It is the source of truth for the Navigation work; [the v2 roadmap](../../specs/v2.md) only points at it.

Terms follow [GLOSSARY.md](../../../GLOSSARY.md); decisions follow [docs/adr/](../../adr/).

## Why

Home keeps navigation inside its own top bar: three text buttons (Stats, Schedules, Block Lists). They crowd the title, and from any other screen the app's four areas are not visible. Focal has four places the user returns to, so they should be one tap away, at the edge of the screen, in the same place on every platform.

## Scope

- Four top-level destinations in a tab bar: Home, Block Lists, Schedules, Stats.
- Remove the three top-bar buttons from Home.
- Hide the bar on detail screens.
- Home keeps its content as it is. The status card, empty states and the permission text are a separate Home change.

## Destinations

| Screen | Top level? | Bar shown? |
| --- | --- | --- |
| Home | yes | yes |
| Block Lists | yes | yes |
| Schedules | yes | yes |
| Stats | yes | yes |
| Start a Focus Session | no | no, back arrow |
| Block List editor | no | no, back arrow |
| Schedule editor | no | no, back arrow |
| Exit Countdown | no | no, back arrow |
| "Why did my session stop?" | no | no, back arrow |
| Onboarding | no | no |

## Decisions

### Layout

1. **Four tabs, in this order:** Home, Block Lists, Schedules, Stats. "Start a Focus Session" is an action on Home, not a tab. Help is not a tab.
2. **Wide screens:** at 600 dp width or more, a navigation rail on the left replaces the bottom bar. Below 600 dp, the bottom bar is used. One rule for Android and iOS.
3. **iPad uses the rail**, not the iOS bar.
4. **No badge** on the Home tab in v2. Home already lists running Focus Sessions.
5. **Home has no top bar.** "Focal" becomes a large title in the content.
6. **"Why did my session stop?" stays on Home**, below the Running list. No tab and no top-bar button.

### Behaviour

7. **Back:** from Block Lists, Schedules or Stats, system back goes to Home. Back on Home leaves the app.
8. **Selected tab:** tapping the selected tab returns to that tab's root.
9. **Tab state is kept**, including scroll position.
10. **Outside entries:** the Android widget selects the Stats tab. "Open Focal" from the Shield selects the Home tab. Neither pushes a screen on top of a tab.

### Platform styling

11. **Android:** Material 3 navigation bar and navigation rail.
12. **iPhone:** a custom iOS-styled bar: translucent background, about 49 pt tall, Focal indigo tint on the selected item, labels always shown, no pill indicator, SF-style icons.
13. **Tint is Focal indigo** (`primary`), not iOS system blue and not the user's iOS accent color.
14. **iPad rail:** the same tint and icon set as the iPhone bar, in a rail layout.
15. **Tab labels keep the glossary term** "Block Lists", at 10 pt on iOS. No shortened "Lists".
16. **Icons are four small vectors drawn in `shared/ui`**, like the existing back arrow. No Material icons dependency, no SF Symbols, no SwiftUI.

### Implementation and testing

17. **Style selection:** `PlatformContent` gains a `navigationStyle` value. The iOS host sets it to the iOS style; Android keeps the default. Shared UI code does not check the platform itself.
18. **One screen, one bar component** that renders as a bar or a rail, in either style. No `expect`/`actual` split for the bar.
19. **Tests:** unit test the route-to-tab mapping (which tab is selected for a route, and where back goes). Check the bar by hand on an Android phone, an Android tablet or foldable, an iPhone and an iPad. No Compose UI test library in v2.

## Done when

- [ ] Home shows no top-bar buttons, and no top bar.
- [ ] The four tabs open Home, Block Lists, Schedules and Stats, in that order.
- [ ] Tapping the selected tab returns to its root; scroll position survives a tab switch.
- [ ] System back from a tab goes to Home; back on Home leaves the app.
- [ ] Detail screens hide the bar and show a back arrow.
- [ ] A 600 dp wide screen shows a rail instead of the bar.
- [ ] iPhone shows the iOS-styled bar with indigo tint and 10 pt labels.
- [ ] The widget opens the Stats tab; "Open Focal" opens Home.
- [ ] The route-to-tab mapping has unit tests.

## Out of scope

- Home content: status card, empty states, disabled-Start reason.
- A running-session badge on the Home tab.
- Per-tab back stacks.
- Compose UI tests.
- A native SwiftUI tab bar on iOS.
- The iPadOS 18 floating top tab bar.
- Look and feel beyond the bar: full color palette, type scale, transitions.

## Open questions

None. Revisit the iPadOS 18 floating tab bar if Apple's pattern becomes the norm and the app's minimum iOS version allows it.

## Related

- [v2 roadmap](../../specs/v2.md)
- [ADR 0004: shared Compose UI with SwiftUI islands](../../adr/0004-shared-compose-ui-with-swiftui-islands.md)
- [ADR 0010: layer modules with iOS umbrella](../../adr/0010-layer-modules-with-ios-umbrella.md)
- [ADR 0011: hand-rolled MVI](../../adr/0011-hand-rolled-mvi-for-ui.md)
