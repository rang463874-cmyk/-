# Xianxia Dungeon (선협 픽셀 던전)

A total-conversion mod of Shattered Pixel Dungeon v4.0.2 (GPLv3) into a xianxia (cultivation fantasy) world.
The owner plays and tests on an Android phone and talks in Korean, so reply in Korean.
The design draft (Korean) is `docs/XIANXIA_DESIGN.md`; keep it up to date when the owner decides something.
Use only genre-common elements; never characters or settings from specific novels.

## Owner's decisions
- Own repository and app, total conversion (Dec 7 2026).
- Only three classes: orthodox cultivator (정도 수사), demonic cultivator (마도 수사), yao/beast-clan cultivator
  (요족 수사). Former class ideas (sword, body, alchemy, formations, talismans, blood arts, beast taming) are
  use-based skills like The Elder Scrolls / Pathos, open to every class.

## Current state
- Base only: vanilla 4.0.2 + own package `com.xianxiamod.pixeldungeon` (installs alongside SPD and other mods),
  app name 'Xianxia Dungeon', mod version in `build.gradle` (`appVersionName` 0.1.0, `appVersionCode` 1),
  debug builds signed with the committed public `android/xianxia-debug.keystore` (password `android`; never
  replace it, or the owner must uninstall and loses saves), crash log (`utils/CrashLog`, `windows/WndCrashLog`,
  shown on the title screen; ported from the owner's Seven Sins mod).
- `.github/workflows/build-apk.yml`: every push builds a debug APK and publishes it to the `test-build`
  pre-release (newest 5 kept); a push to main with a new `appVersionName` makes a versioned release.

## Conventions
- Mark every change to vanilla code with a `//Xianxia:` comment; put new code in its own packages.
- Strings: English and Korean only, appended to messages/*.properties under `###### Xianxia: ... ######` headers.
- Compile check without Gradle/Maven access: `bash tools/compilecheck/check.sh` (prints `exit: 0`).
