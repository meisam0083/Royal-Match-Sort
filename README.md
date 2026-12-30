# Royal Match & Sort

Android puzzle game project. Package: `com.meisam.royalmatchsort`.

## Current milestone: Phase 1 — Tile Match foundation

Included:
- Android Studio project using Java and LibGDX.
- Portrait Android launcher.
- Main menu, mode selection, level map, gameplay, result and shop screens.
- 20 unlockable Tile Match level slots.
- Triple-match tray rules, 7-slot tray and ice tiles.
- Local coins, lives, booster inventory and level progression.
- Shuffle and undo boosters.
- Offline gameplay and local preferences save.

Shelf Sort is intentionally marked as coming in a later phase.

## Requirements

- Android Studio with Android SDK Platform 35.
- JDK 17.
- Gradle 8.11.1.
- Internet connection for the first dependency download.

LibGDX version: 1.14.2.

## Open in Android Studio

1. Clone this repository.
2. In Android Studio choose **Open** and select the cloned `Royal-Match-Sort` folder (the folder containing `settings.gradle`).
3. If prompted, use Gradle 8.11.1 and JDK 17.
4. Install Android SDK Platform 35 from SDK Manager if it is missing.
5. Wait for Gradle Sync to finish.
6. Select the `android` run configuration and run on an Android device.

If Android Studio does not detect the project automatically, choose **File → Sync Project with Gradle Files**.

## Build

From a terminal with Gradle 8.11.1 and Android SDK configured:

```bash
gradle :android:assembleDebug
```

Debug APK output:
`android/build/outputs/apk/debug/android-debug.apk`

For a release AAB after configuring a signing key:

```bash
gradle :android:bundleRelease
```

Do not publish an unsigned or untested build.

## Important testing notes

This is the first development milestone, not a store-ready release. Test:
- Gradle sync and Android build.
- Touch selection and tray matching.
- Ice tile behavior.
- Win/loss and level unlock progression.
- App close/reopen persistence.
- Life recovery after 30 minutes.
- Shuffle, undo and shop purchases.

Report the exact Android Studio error text or a screenshot if a build or runtime issue appears. Fix Phase 1 before starting Phase 2.
