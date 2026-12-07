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
- Dec 7 2026 (later): true immortal = 91..150 confirmed; levels come mostly from cultivation (meditating) and spirit
  pills, less from kills; new floors after the ascension; class resources spirit qi / demonic qi / yao power merge into
  immortal qi after the ascension (stronger techniques); armor abilities removed; the owner will rework all five bosses.
- Dec 7 2026 (0.3): app label 선도 픽셀 던전; per-level growth tuned later; upper-realm monsters = orthodox cultivators,
  demonic cultivators and yao beasts, with bosses in the same spirit; consult the Korean xianxia setting summaries on
  Namuwiki (namu.wiki refuses automated fetches behind a Cloudflare challenge, so ask the owner to paste the parts).
- Dec 7 2026 (0.4): nothing grows past daluo; after the upper realm's final boss the hero reincarnates to unlock perks
  and other content (what content: open); floor 46's final boss is a doppelganger of the two paths the hero did not
  choose; the owner will write prompts for upper-realm monster/boss art later.

## Current state
- Base only: vanilla 4.0.2 + own package `com.xianxiamod.pixeldungeon` (installs alongside SPD and other mods),
  app name `appName` '선도 픽셀 던전' (the English project name stays Xianxia Dungeon), mod version in `build.gradle` (`appVersionName` 0.4.0, `appVersionCode` 4),
  debug builds signed with the committed public `android/xianxia-debug.keystore` (password `android`; never
  replace it, or the owner must uninstall and loses saves), crash log (`utils/CrashLog`, `windows/WndCrashLog`,
  shown on the title screen; ported from the owner's Seven Sins mod).
- `.github/workflows/build-apk.yml`: every push builds a debug APK and publishes it to the `test-build`
  pre-release (newest 5 kept); a push to main with a new `appVersionName` makes a versioned release.

- 0.1 skeleton (Dec 7 2026), code in `xianxia/`:
  - `HeroClass.ORTHODOX/DEMONIC/YAO` (ordinals 6..8, `isXianxia()`, `selectable()`; vanilla classes hidden:
    `isUnlocked` false, HeroSelectScene lists only `selectable()`); placeholder sheets/splashes (mage/rogue/huntress),
    avatars.png frames 6..8 copied from them; placeholder kits; no armor abilities (`HeroClass.armorAbilities` empty,
    DwarfKing drops no crown, WndHeroInfo hides the tab). No talents (`Talent.initClassTalents` returns early,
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
- 0.2 (Dec 7 2026):
  - `Qi` (hero buff: kind SPIRIT/DEMONIC/YAO, IMMORTAL from level 51; max 20 + 8 x realm, x1.5 immortal; `pay`, not
    `spend` (Actor clash); regen/onRest/onHit/onStruck/onKill/onFood; also holds `cultivation` for meditation).
  - `Technique` (7: two per class + HEAVENLY_THUNDER for immortals; power x1.5 immortal), used from
    `xianxia/items/CultivationManual` (start item, quickslot 1, kept, TECHNIQUE action), `BeastForm` buff.
  - Levels: `XianxiaHooks.killExp` (x0.4, demonic x2, 0 past 2x maxLvl) in Mob.destroy; meditation in Hero rest
    (`onRest`, `meditationTurns` 120 + 20 x realm per level; Regeneration keeps resting at full HP via `keepsResting`);
    `xianxia/items/SpiritPill` (half a level, yao x1.5; 1 per floor via `onCreateItems`, 2% kill drop, doubled upstairs).
  - Upper realm 27..46 (`UpperRealmLevel` = CityLevel; 0.2 put a `CelestialMight` champion buff on halls mobs, see 0.3; built from
    `Dungeon.newLevel` default -> `XianxiaHooks.newLevel`). The ascension tribulation only starts on depth 26 branch 0 and
    calls `XianxiaHooks.ascend` (descend to 27). No way back from 27, 46's exit is sealed (`transitionAllowed`).
    Depth-indexed vanilla tables read `XianxiaHooks.genDepth(depth)` (21 + (d-27)%4) in the room chance tables,
    TrapsRoom, WeakFloorRoom, SecretRoom, MobSpawner, LaboratoryRoom, SpectralWallParticle; SkeletonKey arrays are
    `KEY_FLOORS` 64 long (padded on load); Imp quest only below 20.
  - Item art: items.png row 32 (`ItemSpriteSheet.XIANXIA`, TX_HEIGHT 528) by `tools/xianxiaart/make_item_icons.py`.
  - Known gap: per-level stats are vanilla.
- 0.3 (Dec 7 2026), `xianxia/mobs/`:
  - `UpperMob` (base: `tier` 1..20 from depth, stats 90+10t HP, 30+t def, 45+2t acc, (14+t)..(28+2t) dmg scaled by
    per-kind factors, maxLvl 200; `castBolt` = MagicMissile bolt without a sprite zap, then `onBoltHit`; `noRewards`
    for summons). Placeholder looks: `UpperSprites` = vanilla sprites tinted/scaled via `UpperSprites.Tinted` (link +
    resetColor); never call zap() on them (WarlockSprite casts its char there).
  - Orthodox: SwordCultivator, TalismanCultivator, FormationMaster; demonic: BloodCultivator, CorpseRefiner (+ Jiangshi
    minions, `master` id), SoulDevourer (`Qi.drain`); yao: BloodWolf (packmates in `UpperMobs.decorate`), NineTailFox,
    ThunderHawk. Casters step back when adjacent (half the time).
  - `UpperBoss` (port of Seven Sins' RegionElite telegraphs: prepare/release, waves, shapes; PASSIVE guard until the
    hero is seen within 7 or it is hurt; boss bar; enraged under 50% = faster cooldowns + `onEnraged`; softcap past HT/12;
    drops 3 spirit pills, upgrade scroll, a ring; minions (`BossMinion` buff, Jiangshi) die with it). FloodDragonKing 31,
    BloodSeaPatriarch 36, SwordImmortal 41 (`UpperMobs.bossFor`), placed 2..6 tiles from the exit; the exit is sealed
    while one lives (`UpperMobs.bossAlive` in `XianxiaHooks.transitionAllowed`).
  - `UpperMobs.rotation`: bands 27-31 yao, 32-36 demonic, 37-41 orthodox, 42-46 mixed; `UpperRealmLevel.createMob`
    uses it (no more CelestialMight on new mobs; the class stays for 0.2 saves). All in the bestiary (REGIONAL/BOSSES).
- 0.4 (Dec 7 2026):
  - `xianxia/mobs/HeartDemon` (심마, floor 46 via `UpperMobs.bossFor`): `forms` = the two of ORTHODOX/DEMONIC/YAO that
    aren't the hero's class (random order, saved); `phase` 0 -> 1 at half health (`onEnraged`, `enragedLine` null) -> 2
    (merged, all skills, cooldowns -1) below 20%. Nine skill ids, three per path, gated by `usable`. Sprite
    `HeartDemon.DoppelSprite` = the path's hero sheet (vanilla 12x15 frames) tinted, rebuilt on `setForm`.
  - `xianxia/Rebirth`: with the final boss dead, floor 46's exit (in `transitionAllowed`) shows a hint, and tapping it
    while standing on it opens `offer()` -> perk choice -> `Dungeon.win(Amulet.class)`, delete save, RankingsScene.
    Kept in SPDSettings (`xianxia_rebirths`, `xianxia_perk_<PERK>` 0..3): PAST_LIFE (meditationFactor), SPIRIT_ROOT
    (Qi.max), REBORN_BODY (Hero.updateHT -> `XianxiaHooks.heroHT`), TREASURE (initHero pills), TALENT
    (XianxiaHooks.train), HEAVEN_FAVOR (Tribulation strike). `Rebirth.summary` is appended to the manual's description.

## Conventions
- Mark every change to vanilla code with a `//Xianxia:` comment; put new code in its own packages.
- Strings: English and Korean only; `%%` only in strings fetched with format args (Messages.get without args returns
  the raw text), appended directly to messages/*.properties under `###### Xianxia: ... ######`
  headers (no source copies). Keys of classes in `xianxia/` start with `xianxia.` and live in actors*.properties.
- Compile check without Gradle/Maven access: `bash tools/compilecheck/check.sh` (prints `exit: 0`).
- Headless level generation test: Gdx.app/files/Preferences stubbed with java.lang.reflect.Proxy,
  `FileUtils.setDefaultFileProperties(Local, "")`, `Game.instance` via `Unsafe.allocateInstance`, `Dungeon.daily = true`,
  a texture-free `com.watabou.noosa.TextureFilm` stub first on the classpath, then `Dungeon.init()` + `Dungeon.newLevel()`.
