# Vocab Daily — Android Home-Screen Widget

A native Android App Widget designed for Samsung Galaxy S24 / Android 15-class devices.

## Features
- One vocabulary word per calendar day.
- Tap ↻ to skip a familiar word and fetch another.
- Tap the card to show/hide an example sentence.
- 6 background opacity choices (50–100%).
- Definitions fetched from the free `dictionaryapi.dev` API.
- Daily word rotation is local and deterministic; no account or tracking.
- Widget refreshes periodically and recalculates the current day automatically.

## Build
1. Open the folder in Android Studio (Ladybug or newer recommended).
2. Let Gradle sync.
3. Build > Build APK(s).
4. Install the debug/release APK on your phone.
5. Long-press your Samsung home screen > Widgets > Vocab Daily > add it.

Target SDK: 35. Minimum SDK: 31.

## Dictionary note
This project intentionally does **not** scrape Oxford or Cambridge. Those dictionaries are copyrighted services with their own licensing/API terms. `dictionaryapi.dev` is used as the open web dictionary endpoint for definitions.

## Launcher behavior
Android launchers allocate fixed widget grid space. Tapping the card therefore reveals the example sentence *inside the existing widget area* rather than programmatically enlarging the grid footprint. A 4×2 placement works best for expanded examples.
