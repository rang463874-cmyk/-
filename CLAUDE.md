# Xianxia Dungeon (선도 픽셀 던전)

A total-conversion mod of Shattered Pixel Dungeon v4.0.2 (GPLv3) into a xianxia (cultivation fantasy) world.
The owner plays and tests on an Android phone and talks in Korean, so reply in Korean.
The design draft (Korean) is `docs/XIANXIA_DESIGN.md`; keep it up to date when the owner decides something.
Use only genre-common elements; never characters or settings from specific novels.

## Owner's decisions
- Own repository and app, total conversion (Dec 7 2026).
- Only three classes: orthodox cultivator (정도 수사), demonic cultivator (마도 수사), yao/beast-clan cultivator
  (요족 수사). Former class ideas (sword, body, alchemy, formations, talismans, blood arts, beast taming) are
  use-based skills like The Elder Scrolls / Pathos, open to every class.
- Dec 7 2026: talent trees and subclasses removed; arts and realms are separate (arts don't give exp); an art's
  experience 0..100, at 100 a simple trial gives the next rank; ranks are named after the realms and can't pass the
  hero's realm; realms 10 levels each up to soul transformation (50), then the ascension to the upper realm, then
  20 levels each, true immortal -> daluo at 150 (read as 91..150); failing a tribulation = injury + lost exp, not
  death; Korean name 선도 픽셀 던전.

## Current state
- Base only: vanilla 4.0.2 + own package `com.xianxiamod.pixeldungeon` (installs alongside SPD and other mods),
  app name 'Xianxia Dungeon', mod version in `build.gradle` (`appVersionName` 0.1.0, `appVersionCode` 1),
  debug builds signed with the committed public `android/xianxia-debug.keystore` (password `android`; never
  replace it, or the owner must uninstall and loses saves), crash log (`utils/CrashLog`, `windows/WndCrashLog`,
  shown on the title screen; ported from the owner's Seven Sins mod).
- `.github/workflows/build-apk.yml`: every push builds a debug APK and publishes it to the `test-build`
  pre-release (newest 5 kept); a push to main with a new `appVersionName` makes a versioned release.

- 0.1 skeleton (Dec 7 2026), code in `xianxia/`:
  - `HeroClass.ORTHODOX/DEMONIC/YAO` (ordinals 6..8, `isXianxia()`, `selectable()`; vanilla classes hidden:
    `isUnlocked` false, HeroSelectScene lists only `selectable()`); placeholder sheets/splashes (mage/rogue/huntress),
    avatars.png frames 6..8 copied from them; placeholder kits; armor abilities borrowed (orthodox = mage's, demonic =
    rogue's, yao = warrior's by default). No talents (`Talent.initClassTalents` returns early,
    `Hero.talentPointsAvailable` 0), no subclasses (Tengu drops no mask), WndHeroInfo hides those tabs.
  - `Realm` (levels per realm, `isPeak`, `isAscension`, `fullName`), `Hero.MAX_LEVEL` = `Realm.MAX_LEVEL` 200.
    `Hero.earnExp` stops at a peak (`XianxiaHooks.blocksLevel`); `Tribulation` buff (started from WndHero's stats tab
    "break through"; waves of marked tiles via `GameScene.targetedCell`, lightning next turn, hero tile always marked;
    lethal strike -> `fail`: `Injury` 100 turns + half the bar; success -> `XianxiaHooks.breakthrough`).
  - `Art` (12 arts, exp per use, trial size), `ArtsBook` (invisible hero buff: ranks, exp, the one running trial,
    passive formation search), `ArtsTab` (WndHero's second tab instead of talents; rows open a WndOptions with the
    trial button). Hooks in `XianxiaHooks`, call sites marked `//Xianxia:` (Hero attackSkill/defenseSkill/drRoll/
    damageRoll/attackProc/defenseProc, Char.attack ally damage + miss branch, Wand.wandUsed, RingOfEnergy,
    Scroll.readAnimation, Potion.drink, AlchemyScene.craftItem, Level.discover, Runestone/InventoryStone).
  - Debug builds: Lv+1 / Lv+10 / Arts+50 buttons in WndHero's stats tab.
  - Known gap: exp curve and per-level stats are vanilla (about level 30 by the end), see the design doc.

## Conventions
- Mark every change to vanilla code with a `//Xianxia:` comment; put new code in its own packages.
- Strings: English and Korean only, appended directly to messages/*.properties under `###### Xianxia: ... ######`
  headers (no source copies). Keys of classes in `xianxia/` start with `xianxia.` and live in actors*.properties.
- Compile check without Gradle/Maven access: `bash tools/compilecheck/check.sh` (prints `exit: 0`).
