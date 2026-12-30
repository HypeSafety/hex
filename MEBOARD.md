# meBoard

meBoard is a branch of [Hex](https://github.com/anomalyco/hex) that adds a
Gboard-style keyboard to Hex for Android as an experimental feature. It lives
in Hex's Labs, off by default, so Hex behaves exactly as upstream until the
lab is turned on.

Only `android/` is changed. The desktop app, iOS app, site and SDK are
upstream's and are left alone.

## What it adds

**Gboard mode** (the lab). The keyboard takes Gboard's look and layout: keys
inset from the edges of a wide screen, rounded keys, tinted function keys
(shift, delete, `?123`, enter) and neutral letter keys. The look is matched by
eye and by measuring screenshots of Gboard running; no Gboard code or assets
are used.

Two things differ from Gboard on purpose, on every screen:

- Holding the comma dictates, as holding the Hex key does. The comma stays
  where Gboard has it: `?123`, comma, emoji, space, period, enter.
- The strip has no Hex key and no Hex menu key, because the comma dictates.
  While a dictation runs the strip shows its ✓ and ✕ as usual. The Hex menu
  cannot be opened from the keyboard in this mode.

Options inside Gboard mode, each off by default:

- **Control keys in wide mode.** On a wide screen (600 dp or wider: an unfolded
  foldable, a tablet, landscape) the room at the ends of the top two rows
  holds control keys. There is no extra row, and the bottom row is the same
  as on a narrow screen. Esc is before q and Tab after p; Ctrl is before a
  and Alt after l. Tap Ctrl or Alt, then a key, to send that chord to the
  app, or hold one down and press the key. Narrow screens never show them.
- **Movement on held letters** (part of the control keys, but on every
  screen, folded or unfolded, split or not). Holding h, j, k or
  l moves the cursor left, down, up or right; holding a, f, s or d sends
  Home, End, Page Up or Page Down. Each repeats until the finger lifts, and
  each key shows its arrow in its corner. A tap types the letter as usual.
  With the option on, these eight keys do not open their held
  accents or symbols.
- **Suggestion strip height.** The strip above the keys can be made shorter,
  from 100% down to 50%.
- **Key height.** Rows can be made shorter or taller, 60% to 140% of the
  height Settings › Keyboard › Height gives.
- **Text size.** Key letters and suggestion text can be made smaller, down to
  50%.

## Status

Built and unit-tested (`GboardModeTest`), and checked in an emulator set to
the Galaxy Z Fold 7's two screens (1080×2520 and 1968×2184 at 420 dpi). Key
height and row spacing match the reference screenshots on both. Not yet tried
on the phone itself. Find it in Hex › Labs › Keyboard › Gboard mode.

Checked in the emulator: the wide layout, and holding h to move the cursor.
Not yet checked: the other held letters, Ctrl and Alt chords in a real app,
dictating from the comma, the strip without its Hex key, the three sliders,
and light mode.

Known gaps:

- Only the dark colours are measured from the screenshots. The light
  colours are a guess to match them.
- Ctrl and Alt apply to letters, digits, common marks, Esc, Tab and the
  arrows. Space, enter and delete ignore them.
- The strip does not go below 50%: its chips need the room.
- With Split keyboard when unfolded on, the control keys are hidden.

## Where the code is

- `keyboard/GboardMode.kt`: the look, its sizes and ranges, chords and the
  held-letter movement.
- `keyboard/ControlCaps.kt`: the control keys.
- `GboardModeRows.kt`: the settings rows.
- Small hooks in `KeyPlaneView`, `KeyboardView`, `KeyboardSize`, `StripView`,
  `KeyCap`, `KeyColors`, `HexKeyboard`, `TypingPreferences` and `HexSettings`.

## Emulator

`./gradlew :app:assembleDebug -PhexAbi=x86_64` builds for an x86 emulator;
without the flag the build is arm64 for a phone. Switch the emulator between
the Fold 7's screens with `adb shell wm size 1968x2184` (inner) and
`adb shell wm size 1080x2520` (cover), at `adb shell wm density 420`.

## Reference screenshots

The look was measured from four screenshots taken on a Galaxy Z Fold 7, cover
screen (1080×2520) and inner screen (1968×2184): Gboard on each, and Samsung
Keyboard on each. They are personal screenshots, so they stay on the
developer's machine in `samples/references/`, which is ignored locally and not
part of the repository. The numbers taken from them are in the comments of
`keyboard/GboardMode.kt` and in `GboardModeTest`.

## Building

See [`android/README.md`](android/README.md) §Build and run. It asks for
JDK 21, Android SDK platform 36, NDK 27.2.12479018 and CMake 3.22.1, and an
ARM64 phone or emulator. Development here targets a real phone over `adb`,
mirrored to the desktop with `scrcpy`.

## Branches and upstream

- `dev` is an untouched copy of Hex's default branch.
- `meBoard` is this branch, created from `dev` at `294427c`.

To take upstream's changes:

```sh
git fetch origin dev
git switch dev && git merge --ff-only origin/dev
git switch meBoard && git merge dev
```

Notes for this branch go in this file, not in `README.md` or
`android/README.md`, which upstream edits often.

## Licence

Hex is MIT licensed, and so is this branch. Keep `LICENSE` and
`THIRD_PARTY_NOTICES.md`.
