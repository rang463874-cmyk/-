# Xianxia Dungeon (선도 픽셀 던전)

A total-conversion mod of Shattered Pixel Dungeon v4.0.2 (GPLv3) into a xianxia (cultivation fantasy) world.
The owner plays and tests on an Android phone and talks in Korean, so reply in Korean.
The design draft (Korean) is `docs/XIANXIA_DESIGN.md`; keep it up to date when the owner decides something.
Use only genre-common elements; never characters or settings from specific novels. Exception: names the owner
supplies themselves (0.8: the method list the owner pasted) are used as given.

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
- Dec 7 2026 (0.5): add all rebirth content (new class, spirit roots, origins, challenges, a reborn-only floor);
  the six perks stay as they are for now, more perks come with new techniques/arts/pills.
- Dec 7 2026 (0.7): methods and spells besides the starting ones are learned only from manual items; add elixirs (단약).
- Dec 7 2026 (0.8): add the methods from the owner's pasted list by realm; its immortal (선가) methods only after the ascension.
- Dec 8 2026 (0.9): add spirit arts (영술), spirit herbs (영약), more pills and formations (진법).
- Dec 8 2026 (0.10): add the pills and formations of the owner's pasted lists (by realm and by element); effects are Claude's.
- Dec 8 2026 (0.11): add the talismans of the owner's talisman book (names and lines as given, effects Claude's); its
  section 3 (linked talisman arrays, blood-bound talismans, talisman-pill fusion) is not done yet.
- Dec 8 2026 (0.12): spell quickslots: long-press a technique/spell in the manual's list to put it on a separate bar
  above the quickslots (max 4), long-press it there again to take it off.
- Dec 8 2026 (0.13): add the treasures (법보/선보) of the owner's treasure book: 9 grades x (6 battle + 4 craft aids for
  연단/제부/연기/포진), names and lines as given, effects Claude's; bonding (본명법보), item spirits and restrictions not done yet.
- Dec 8 2026 (0.14): add the monsters of the owner's monster book (realm suppression, 13 lower-realm monsters with gimmicks,
  drops, the four symbols guardian, the heart demon mirror room, the gu jar room, tribulation advantages); names and lines
  as given, numbers Claude's.
- Dec 8 2026 (0.15): regular floors larger by walkable area, x2 below (1..25) and x3 in the upper realm; far-away
  enemies stay frozen instead of the whole floor acting.
- Dec 8 2026 (0.16): storage pouches (저물대) bought in shops enlarge the backpack (x2, x3, x5, ...), a higher grade on a
  later floor replaces the old one; the catalog drops the vanilla classes' items and lists the mod's items, methods,
  spells, techniques and arts.
- Dec 8 2026 (0.17): pouch names 하품/중품/상품 저물대, 소세계, 대세계 (5 tiers); a dev menu in test builds with an item
  spawner and one floor up/down.
- Dec 9 2026 (0.17.1): the owner's hero pictures (idle + attack) for 정도/마도/요족 수사 and 산수.
- Dec 9 2026 (0.17.2): hero bodies (not counting the weapon) as big as vanilla heroes; targeted techniques/spells get a
  crosshair on the auto-picked target like thrown weapons.
- Dec 9 2026 (0.18): the owner's boss book (`docs/owner/boss_book.txt`): five bosses replace Goo/Tengu/DM-300/Dwarf King/Yog on
  floors 5/10/15/20/25, each with a treasure, a pill and a material; the owner's gimmick room book
  (`docs/owner/gimmick_rooms.txt`): five special rooms on any floor. Names and lines as given, numbers Claude's.
- Dec 9 2026 (0.19): art rank-ups by kind: combat arts duel a phantom in an inner world (심상 세계), spells by learning
  higher-grade spells, the other crafts with their own trials; every rank reached gives a special effect per art
  (not just numbers). Trials and effects are Claude's design.
- Dec 9 2026 (0.20): recipes for formations, talismans, pills and treasures, and recipe books for them in the alchemy guide
  (details Claude's).
- Dec 9 2026 (0.21): faction shops (정도/마도/요족) that sell only method manuals, spell slips and pill/talisman/disk recipes
  for that faction's contribution, earned by errands and by selling gear/pills there; orthodox heroes raid demonic shops and
  demonic heroes orthodox ones (the owner's NPC patterns: 만보루 집사, 암시장 귀면상인), a won raid gives a reward and sets
  pursuers on the hero. Numbers, errands and the secret-recipe locking are Claude's.
- Dec 9 2026 (0.21.1): the yao shop gets a fight too (the owner's 만요 상회 대장 pattern: beast form behind a vine barrier,
  roar + caged beasts, five-phase claws by swallowed refined cores, telegraphed charge, flees at 35% leaving its cores);
  any non-yao hero may rob it (Claude's reading of "탐내거나 위협하면").
- Dec 9 2026 (0.21.2): the owner's pictures of the three shopkeepers and the yao chief's beast form.
- Dec 9 2026 (0.21.3): the owner's four attack effect pictures for the floor 5/10/15/20 bosses.
- Dec 9 2026 (0.21.4): the owner's effect sheet for the hero's spells (5 elements x bolt/long bolt/impacts) and slashes.
- Dec 9 2026 (0.21.5): the owner's attack effect picture for the floor 25 boss (겁화 천존).
- Dec 9 2026 (0.21.6): the owner's pictures of the five lower bosses as their sprites.
- Dec 9 2026 (0.21.7): the owner's sprites for lower-realm monsters 1..6 of `docs/MONSTER_ART_TODO.md` (the list of
  monsters still without art, with concept and look, that the owner draws from).
- Dec 9 2026 (0.21.8): the owner's sprites for lower-realm monsters 7..11 (with the ley flag and the blood ghost).
- Dec 10 2026 (0.22): the spell art raises spell damage too; meditation gives half the exp; far weaker monsters still give
  some exp; a side bag for spirit herbs, talismans and formation disks in the start kit; a herb-growing art (영식) and
  planting spells by realm so herb ingredients are easy to get (design and numbers Claude's).
- Dec 10 2026 (0.22.2): the owner's sprites for lower-realm monsters 12..13, the four symbols guardian, its four statues and
  the mirror room's brazier.
- Dec 10 2026 (0.22.3): the owner's sprites for the gu jar, gu insect and gu king, the power tower, two fanatic pilgrims and
  the ghost soldier, the three calamity remnants and the sword cultivator.
- Dec 10 2026 (0.22.5): the owner's sprites (drawn at vanilla dot size) for the upper-realm monsters but the thunder hawk and
  the three upper bosses.
- Dec 10 2026 (0.22.6): the owner's sprites for the thunder hawk, the bagua pillar, the blood doll and the two pursuers.
- Dec 10 2026 (0.22.7): the owner's sprites for the yao hunter wolf, the spirit fox, the iron cub, the four spirit summons,
  the inner beast and the rift core.
- Dec 10 2026 (0.22.8): the owner's sprites for the echo (회상의 회랑) and the lightning rod (뇌정 둥지).
- Dec 10 2026 (0.22.9): the owner's hero select illustrations for the four classes; portrait screens show the character's side.
- Dec 10 2026 (0.23): innate fates (선천운명) picked at the start like Project Zomboid's traits, with penalty fates that give
  points. The owner's reference (a Naver blog post) could not be fetched here (blocked), so names/effects/points are
  Claude's genre-common ones; switch to the blog's list if the owner pastes it.
- Dec 11 2026 (0.23.1): the fates are the 선천운명 list of the ruliweb wiki page the owner gave (귀곡팔황 Tale of Immortal
  character traits: names and lines as given, grade colours kept), effects mapped onto this game's stats by Claude, costs by
  grade (회색 1 .. 신 6-7, one less with a drawback), penalties = the page's black fates + Claude's genre-common ones.
- Dec 11 2026 (0.23.2): spirit roots 1..5, meditation by count: 5 roots -50%, 4 base, 3 +50%, 2 +100%, 1 +200%.
- Dec 11 2026 (0.23.3): a test penalty fate with points enough for every fate that sets the final score x0.
- Dec 11 2026 (0.23.4): the starting traits can be read in the hero window, in a scrolling list.
- Dec 11 2026 (0.23.5): the fates are picked on the hero select screen before the run starts; the manual no longer lists them.
- Dec 11 2026 (0.23.6): fates that add to spirit roots are removed; each grade gets fates that choose the root (gray 오영근,
  green 사영근, blue 삼영근, gold 이영근 with random elements of that count; purple 천영근 of a chosen basic element, red a
  variant 천영근).
- Dec 11 2026 (0.23.7): 오영근 is a penalty fate instead of a gray one.
- Dec 11 2026 (0.23.8): the catalog shows the pictures of the mod's items (treasures, pills, talismans, ...).
- Dec 11 2026 (0.24): lifespan (수명) with ways to burn and to lengthen it; when it runs out the hero reincarnates
  (owner picked rebirth over death; the rest of the design and the numbers are Claude's).
- Dec 11 2026 (0.24.1): the owner's app icon (stone-framed bagua) and title picture (IMMORTAL PIXEL DUNGEON logo over cliffs).
- Dec 12 2026 (0.24.2): method manuals and spell slips that can't be learned yet or are already known are not used up.
- Dec 12 2026 (0.24.3): the potion of divine inspiration and the scroll of metamorphosis get other effects (no talents);
  the effects are Claude's (insight fills one art's exp; 환골탈태 turns one spirit root into another basic element).
- Dec 12 2026 (0.24.4): the floor 15 boss's attack effect is the lance picture stretched into straight lasers, not one picture per cell.
- Dec 12 2026 (0.24.5): the floor enlargement halved (x1.5 below, x2 upper; the early floors felt slow); tribulations made
  more varied than plain dodging (patterns, a final converging wave, tempering and lingering tiles: design Claude's).
- Dec 12 2026 (0.24.6): the heart demon tribulation (심마겁) and the fire tribulation (화겁) as kinds of tribulation wave (design Claude's).
- Dec 12 2026 (0.24.7): inner world phantoms had far too much HP for high-level heroes (over 10000 even at low ranks): lowered.

## Current state
- Base only: vanilla 4.0.2 + own package `com.xianxiamod.pixeldungeon` (installs alongside SPD and other mods),
  app name `appName` '선도 픽셀 던전' (the English project name stays Xianxia Dungeon), mod version in `build.gradle` (`appVersionName` 0.24.7 (always x.y.z: desktop/build.gradle reads that pattern), `appVersionCode` 1059 (must stay above
  vanilla's version codes: saves whose `version` is below `v3_1_1` (850) are ignored, which hid every 0.x save until 1019)),
  debug builds signed with the committed public `android/xianxia-debug.keystore` (password `android`; never
  replace it, or the owner must uninstall and loses saves), crash log (`utils/CrashLog`, `windows/WndCrashLog`,
  shown on the title screen; ported from the owner's Seven Sins mod).
- `.github/workflows/build-apk.yml`: every push builds a debug APK and publishes it to the `test-build`
  pre-release (newest 5 kept); a push to main with a new `appVersionName` makes a versioned release.

- 0.1 skeleton (Dec 7 2026), code in `xianxia/`:
  - `HeroClass.ORTHODOX/DEMONIC/YAO` (ordinals 6..8, `isXianxia()`, `selectable()`; vanilla classes hidden:
    `isUnlocked` false, HeroSelectScene lists only `selectable()`); placeholder sheets/splashes (mage/rogue/huntress; both replaced by the owner's art in 0.17.1/0.22.9),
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

- 0.5 (Dec 7 2026), rebirth content (`Rebirth.Content`: WANDERER 1, SPIRIT_ROOT 1, ORIGIN 2, SAMSARA 3, CHALLENGES 4
  rebirths; `unlocked()` is always true in debug builds; `unlockList` in the rebirth prompt):
  - `HeroClass.WANDERER` (산수, ordinal 9, `isXianxia`, warrior sheet/splash placeholder, avatar frame 9; spear + throwing stones,
    healing potion, magic mapping; techniques SWORD_QI/SHADOW_STEP/BEAST_ROAR; `Art.growthMult` 1.2 for every art; Qi kind
    WANDERER; manual icon `MANUAL_WANDERER`).
  - `xianxia/SpiritRoot` (hero buff rolled in `Rebirth.onInitHero`: 1-3 elements, purity 2/1.4/1, cultivation x1.4/1.2/1;
    metal damage, wood HP, water qi, fire techniques, earth armor).
  - `xianxia/Origin` (hero buff added unchosen in initHero; `XianxiaHooks.tick` (from `Hero.act` after checkVisibleMobs) opens the
    choice on the render thread; COMMONER/CLAN/HERMIT/SECT/HALFBLOOD/GREAT, multipliers read in XianxiaHooks/Qi/Technique/Tribulation).
  - Challenges: `Challenges.HEAVEN_WRATH..UPPER_MIGHT` (512..8192, `MAX_VALUE` 16383, `MAX_CHALS` stays 9 so the randomizer only
    rolls vanilla ones), `Challenges.shown` hides them until unlocked (WndChallenges keeps a mask list); rules in
    `xianxia/XianxiaChallenges` (tribulation x1.5, qi x0.5, no pills via `pillsAllowed`, meditation x0.5, upper mobs x1.3).
  - Samsara realm: `xianxia/Samsara` (`State` hero buff: gates/cleared depths; `tick` puts a visible `SamsaraGate` trap on an
    empty tile on the first visit of `GATE_DEPTHS` 3/8/13/18/23/29/34/39/44), branch `Samsara.BRANCH` 7 -> `SamsaraLevel`
    (17x17 hall, stairs = BRANCH_ENTRANCE back to the floor's exit) with `mobs/PastLifeEcho` (HeartDemon subclass with both forms =
    the hero's path; lower floors HP 40+18d, upper floors half the boss HP; death -> `Samsara.onCleared`: every art +25).
    Challenge strings `challenges.<id>(_desc)` in messages/misc.
- 0.6 (Dec 7 2026), cultivation methods and spells (owner asked for a separate window, methods gated by spirit roots
  with efficiency by layer, spells by root/method element; names are genre-common, not from the novel/game the owner named):
  - `SpiritRoot` is rolled every run now (`Rebirth.onInitHero`; old saves in `XianxiaHooks.tick`); Element gained THUNDER/ICE/WIND
    (`variant()`, `base()`), `relation()` (SAME/KIN/GENERATING/NEUTRAL/OVERCOMING), `bond()`; Content.SPIRIT_ROOT = variant roots
    (1 in 4 runs one root becomes its variant). Bundle array padded from 5.
  - `Gongfa` (35 methods: element or null, grade 0..3 = `gradeRealm`, class or null, `Trait`), `layerCap` 3 + 2 x realm, `efficiency`
    = gradeMult x layerMult x rootMult. `Spell` (47: Form, Effect, cost, cooldown, power, size; `efficiency` = rootFactor x methodFactor
    x spell art x `Technique.power` x `DaoBook.spellMult`; cast logic inside). `DaoBook` (hero buff: main method, layers/exp per method,
    slotted spells, cooldowns, passives `meditationMult/qiMult/damageMult/hpMult/armor/accuracyMult/evasionMult/damageTakenMult/
    spellMult/onKill`; saved by name). `WndDao` (WndTabbed, two scrolling lists) from the manual's AC_DAO; slotted spells are cast
    from the manual's technique list. Keys `xianxia.gongfa.*`, `xianxia.spell.*` must be lowercase (Messages lowercases lookups).
- 0.7 (Dec 7 2026), learning from items and elixirs (owner):
  - `DaoBook.knownM/knownS` (`knows`, `learn`; saved `known_methods`/`known_spells`, 0.6 saves count main + slotted as known);
    only the start method/spells are known, WndDao shows the rest as "not learned" (sorted usable, locked, unknown).
  - `xianxia/items/MethodManual` (READ: learn, known -> +20 method exp) and `SpellSlip` (READ: learn + auto-slot, known -> spell art
    +15); `xianxia/items/DaoLoot` (grade cap by depth, roll down 50%/35% upper, half biased to own roots/class, unknown first):
    `onCreateItems` 50% per floor (every upper floor), `onEnemyDeath` 1.2%/2% upper, vanilla bosses and `UpperBoss.die` one grade up.
  - `xianxia/items/Elixir` (12 nested pills, potency +4% per alchemy rank; `randomPill`/`precious`; buffs `Fury` (heroDamage),
    `BreakAid` (Tribulation strike, spent on succeed/fail), `Marrow` (heroHT); `RevivalPill.revive` from `Hero.die` via
    `XianxiaHooks.tryRevive`). 10 two-ingredient recipes in `Recipe.XIANXIA_PILLS` (checked in `findRecipes`); SpiritPill is
    identified so it works as an ingredient. Icons: manuals +6..9 and slips +10..13 on row 32, pills on row 33
    (`ItemSpriteSheet.XIANXIA_PILLS`, TX_HEIGHT 544). Pill descs are fetched without args: single `%`.
- 0.8 (Dec 7 2026), the owner's method list (61 more, 96 in all): `Gongfa` grades 4..6 (`MAX_GRADE`; `gradeRealm` TRIBULATION/
  GREAT_VEHICLE/TRUE_IMMORTAL, mult 2.8/3.5/4.4) for the immortal methods; new `Trait`s BLADE/SPEAR/SWORD/FIST/PALM/FINGER/MIND/CURSE/
  BIND (on hit: `DaoBook.onHit` from `XianxiaHooks.onHeroHit`), CRIT (`DaoBook.critMult` in heroDamage), ARTS (`artsMult` in
  ArtsBook gain), SENSE (accuracy), WARD (damage taken). `DaoLoot.maxGrade` 4/5/6 on floors 27-31/32-38/39+, spells capped at 3.
  Manual icons for grades 4..6: `ItemSpriteSheet.UPPER_MANUAL` (row 33 +12..14). Nine lower methods were renamed (strings only).
- 0.9 (Dec 8 2026): spirit arts = 12 more `Spell`s (Form SUMMON; Effects FIRE_STEP/SHOCK/PULL/TORNADO/QI_SPRING/GOLEM/FLOWER/
  INSECT; buffs `Spell.FireBody` (heroDamage), `QiSpring`, `Tornado`; chain jumps = `size`), allies `xianxia/mobs/SpiritSummon`
  (Golem/FlowerSpirit/Insect, tinted Golem/Ghost/Bee sprites, lifespan, follow the hero, not held across floors).
  `xianxia/items/SpiritHerb` (7 herbs, EAT, `randomHerb`), 7 more `Elixir` pills (icons 12..18 -> `XIANXIA_PILLS2`; `Antidote`
  immunities, `QiCap` in Qi.max, `RootPill` -> `SpiritRoot.refine` (saved `refined`, max +1 purity)). Formations: `xianxia/Formation`
  (`Field` Blob subclasses Killing/Trapping/Gathering/Guardian/Illusion, `strength` saved; Gathering in meditationFactor) laid by
  `xianxia/items/FormationDisk` (SET within 4, radius 2/3, 15 + 3 x formation power turns). All recipes in `Elixir.recipes()` (24).
  Loot in `onCreateItems`/`onEnemyDeath`. items.png rows 34 (herbs, pills 2) and 35 (disks), TX_HEIGHT 576.

- 0.10 (Dec 8 2026), the owner's pill and formation lists (names as given, effects Claude's): 19 more `Elixir`s (icons 19..37 ->
  `ItemSpriteSheet.XIANXIA_PILLS3` = xy(1, 38), rows 38-39; TX_HEIGHT 624). `Elixir.RealmPill` (breakthrough pills: method exp +
  full qi; at the peak of `realm()` `BreakAid.grant(h, factor)`, the lowest factor wins, saved; below that realm costs 1/5 HP):
  FoundationPill (now one), CrystalPill, NascentPill, DivinePill, NineGatePill (+10 HP/qi for good); GoldenCore eases the
  foundation peak. Buffs: `SoulNourish`, `LifeThread` (first in `Elixir.reviveAny`, then RevivalPill, then `GreatRevivalPill`),
  `IronSkin` (drBonus), `SwordHeart` (Char.attack dr = 0), `PoisonWard` (permanent resistances), `ColdHeart`, `BoundlessSea`
  (Qi.max x2), `Blaze` (damage/accuracy/evasion, then weakness + qi 0), `PureYang`, `MeridianAnchor` (Tribulation.fail costs
  nothing), `Unmoving` (immunities + WandOfBlastWave.throwChar), `ThunderEssence`, `TribulationWard` (charges, Tribulation.strike).
  `SpiritPill.Gathered` (meditation x2, 100 turns). Renamed strings only: 요상단 -> 회춘단, 회기단 -> 보원단, 파경단 -> 강진단,
  호산진 -> 호산대진, 미혼진 -> 미혹진. 18 more `Formation` fields (`Field.base()/hurt()`, `shield()`, `EarthWard` buff in
  heroDamageTaken); `FormationDisk.tier()` 0/1/2 (`tierRealmLevel`: core formation / soul formation to lay; `randomDisk` by depth:
  tier 1 from floor 11, tier 2 upper realm only; tier 2 radius +1, made only by drops), `element()` (x1.25 strength with that root).
  Disk icons +5..22 (rows 36-37). 54 recipes in `Elixir.recipes()`. Fixed in the same pass: raw line breaks in the
  messages files (disk recipes, WndDao headers, spell info lines were cut off) and FlavourBuff descs, which are
  formatted with the turns left (`%%`, "Turns left: %s").

- 0.11 (Dec 8 2026), talismans: `xianxia/items/Talisman` (abstract Item, AC_BURN, `Target` SELF/ENEMY/CELL/PASSIVE, `tier()`
  0/1/2 = 하품/중품/상품 gated by `FormationDisk.tierRealmLevel`, `potency` +6% per talisman art rank, `dmg(h, mult)` from
  depth; `use` trains `Art.TALISMAN` by 1 + tier; `choose` opens a WndOptions for Decree/HiddenRealm). 29 nested talismans
  (icons `ItemSpriteSheet.TALISMANS` = xy(1, 40) +0..28, rows 40-41, TX_HEIGHT 656, drawn by make_item_icons.py) and buffs
  `Luck` (Hero.attackSkill/defenseSkill sure hit/dodge, x2 damage), `Borrowed`, `Mirror` + `Chained` (`Talisman.onHeroHurt`
  from the new `XianxiaHooks.heroDamageTaken(h, dmg, src)` in Hero.damage), `Trace` (10 turns of HP/qi from `tick`) for
  `ReturnLight.revive` (in `tryRevive` after LifeThread), `Possessed` (AllyBuff), `NoFire`, `Sealed` (UpperBoss.act freezes
  skills), `Concealed` (Char.stealth). `SpiritSummon.Wraith`. `Mob.wanderTo(cell)` added (forget without a notice).
  Loot: half the floors / every upper floor in `onCreateItems`, 1.2%/2% in `onEnemyDeath` (`randomTalisman`: 중품 from
  floor 11, 상품 upper realm only and drop-only). 23 recipes (scroll + seed/herb) -> 77 in `Elixir.recipes()`.
- 0.12 (Dec 8 2026), spell quickslots: the manual's TECHNIQUE list is `xianxia/WndCasts` (tap = cast, long-press or
  right-click = `QuickCasts.toggle`, yellow rows are on the bar, info buttons). `QuickCasts` (MAX 4, keys "T:NAME"/"S:NAME"
  in `DaoBook.quick`, saved `quick_casts`; techniques no longer known / spells no longer slotted are hidden and freed on
  the next add). `xianxia/QuickCastBar` (20px buttons with a short name: two Korean syllables or English initials, cooldown
  number, dim when not castable; tap casts like the list, long-press shows the description) is added in GameScene after
  the toolbar; `syncQuickCasts` (every update) keeps it right-aligned above the toolbar and `toolbarAreaTop` makes the
  log and tags start above it.
- 0.12.1: fixed a crash opening the hero window (ArtsTab's first refresh ran from createChildren and laid out its
  ScrollPane before it had a camera; it now lays out only once attached).
- 0.13 (Dec 8 2026), treasures: `xianxia/items/Treasure` (abstract Artifact, worn in the artifact/misc slot, AC_USE, `Target`
  SELF/ENEMY/CELL/PASSIVE, `spec(tier, icon, target, charges, recharge)` / `aid(tier, icon, kind)` in each nested class's
  initializer; tier 1..9 gated by `REALM_LEVEL` 1/11/21/31/41/51/91/121/151 (`usableBy`, doEquip refuses); `Keeper` passive
  buff recharges (+5% per level) and carries per-kind immunities; refinement levels 0..10 = 3 + level uses each (`gainExp`),
  `power` = TIER_MULT x (1 + 0.06 level) x forge aid; `dmg(h, mult)` from depth). 90 nested kinds in book order (6 battle +
  4 aids per grade, `BY_TIER`, `random(depth, bonus)` with `maxTier(depth)`), icons `ItemSpriteSheet.TREASURES` = xy(1, 42)
  +0..89 (rows 42-47, TX_HEIGHT 752, `treasure()` in make_item_icons.py). Aids (`aidPower(h, kind)` = tier x (1 + 0.05 lvl),
  refined by `Treasure.onCraft` from AlchemyScene's craft hook / `Elixir.PillRecipe.brew` / `Talisman.use` /
  `FormationDisk.set` / every treasure use for FORGE): Elixir.potency, extra pill in `PillRecipe.brew`, Talisman.potency +
  keep chance in `use`, FormationDisk strength/duration/radius, `XianxiaHooks.heroDamage` weapon x. Passives in XianxiaHooks
  accuracy/evasion/drBonus/meditationFactor/heroDamageTaken (`Treasure.onHeroHurt`: CycleDisk, EarthBody, BlackLotus,
  TortoiseTablet's auto shield), ArtsBook gain and Spell.efficiency (JadeDisc), `Gold.doPickUp` (QiankunBag +25%).
  Buffs `EarthBody`, `SixSoulCurse`, `Robbed`; reuses Talisman.Sealed/Mirror/Luck, TimeBubble, SpiritSummon.Wraith,
  Formation.ZhuxianSword. Loot: 30%/40% upper per floor in `onCreateItems`, 0.5% per kill, every vanilla boss and UpperBoss
  (`random(depth, 1)`). `Talisman.burst`/`strike` and Treasure's effects skip visuals when no GameScene/sprite (tests).
- 0.14 (Dec 8 2026), the owner's monster book:
  - `xianxia/RealmSuppression` (realmOfDepth 0..7, mobRealm (+1 boss/miniboss), diff = hero realm - mob realm; takenMult/
    dealtMult/qiMult/dropMult): `mobTaken` at the top of `Mob.damage` (hero's own sources: `fromHero`), `heroTaken` in
    `XianxiaHooks.heroDamageTaken(h, dmg, src)`, extra qi on kills in `onEnemyDeath`.
  - `xianxia/mobs/LowerMob` (base: `level` = depth 1..26, stats (6+5l)HP etc. x kind factors, `rewards(diff)` from
    `LowerMobs.onDeath` in onEnemyDeath) and `xianxia/mobs/LowerMobs` (13 nested mobs + Clone, BloodGhost, LeyFlag; `Charger`
    = telegraphed line strike; buffs `Possessed` (a ChampionEnemy, so Char.attack applies its damage factor; frees the ghost in
    `detach` when the host's HP is 0, because buffs detach when a dead char leaves the actors), `HeartDemonDaze` (+Vertigo),
    `CurseDoll`, `VoidTouched` (Regeneration.regenOn, Qi.act), `VoidSickness` (heroHT); blob `VoidZone`). `LowerMobs.addTo`
    from `MobSpawner.getMobRotation` adds the floor band's kinds. Sprites: `UpperSprites` wrappers (Rat, Lasher, Brute, Shaman,
    Skeleton, Wraith, Golem, Slime, Necro, Piranha, Gnoll). All 13 in the bestiary (REGIONAL).
  - `xianxia/items/MonsterLoot`: 5 `Material`s, 5 `ForgeMaterial`s (TEMPER: `Treasure.temperStep` x `steps()`), 5 pills
    (`Elixir` icons 38..42 = PILLS3 +19..23), `Tempered` buff (Elixir.Unmoving.holds), `GuKingCore` (REFINE), `MaterialRecipe`
    (refined material = +1 pill; `recipes()` appended to `Elixir.recipes()`, 82 now). Icons `ItemSpriteSheet.MONSTER_LOOT` =
    xy(1, 48) +0..10 (row 48, TX_HEIGHT 768). `XianxiaHooks.dropAt` (sprite-safe drop) replaces the `.sprite.drop()` chains.
  - `xianxia/mobs/LowerEvents` (`State` hero buff: rolled floors guardian 11-14, mirror 6-9, gu 16-19; `tick` from
    XianxiaHooks.tick places them out of sight on the first visit via `guardianSpot`/`spot`): `FourSymbolsGuardian` +
    `SymbolStatue`s (`Symbol` enum; seal = Talisman, Spell of the overcoming element, or a blow when the hero's root holds it),
    `MirrorDemon` (copies the hero; `MirrorSprite` = the class sheet) + `Brazier`s, `HeartVictory` (permanent choice: Qi.act
    bonus or heavy blows -25%), `GuJar` -> `GuInsect`s (chooseEnemy = own brood; `devour`, `crown` = gu king). Bestiary QUEST.
  - `Tribulation`: a dodged strike gives qi 2 + realm; a breakthrough fills HP and refines the spirit root by 0.05.
- 0.15 (Dec 8 2026), larger floors: `XianxiaHooks.areaMult()` (2 on floors 1..25, 3 upper, 1 on branches/boss floors) scales
  `RegularLevel` mobLimit, floor 1's preset mobs and nTraps; `roomMult()` 2.8/4.2 multiplies the standard rooms (measured
  headless: twice the rooms gave only ~1.6x walkable area; now 2.0x/3.07x, biggest floors ~110x55), specials + areaMult-1,
  `scaleItems` loose items x1.5/x2. `XianxiaHooks.dormant(mob)` at the top of `Mob.act`: an ENEMY that isn't HUNTING, not
  boss/miniboss, more than `DORMANT_RANGE` 24 from the hero on an enlarged RegularLevel just spends a turn. The gu jar
  falls back to a 3x3 clearing when no 5x5 one exists.
- 0.16 (Dec 8 2026): `xianxia/items/StoragePouch` (tier 1..5 since 0.17, `MULT` 2/3/5/10/20 x the backpack's 20; names
  `name_<tier>`, tiers 4-5 are worlds (`desc_world`, orb icons); icons `ItemSpriteSheet.STORAGE_POUCH` = xy(1, 49) +0..4,
  row 49, TX_HEIGHT 784; old saves' pouch clamped to `MAX_TIER` on load; `doPickUp` sets `Belongings.Backpack.pouch`
  (saved as `xianxia_pouch`, read before the items) and the pouch is used up; a worse one just goes in the pack;
  `tierForDepth`: 1 below 11, 2 from 11, 3 from 16 (imp too), 4 on 27/32, 5 on 37/42). `XianxiaHooks.addShopStock` from `ShopRoom.generateItems` (pouch via
  `forShop` unless one as good is worn; upper shops add pills, a talisman, a disk, a spirit pill), `upperShop` in
  `Dungeon.shopOnLevel`, `shopDepth` maps upper floors to the 20/21 stock table. `WndBag` pages (`bagSlots`, 20 slots a page,
  `placePageBar` < n/m >, static `page`); `InventoryPane` pages by tapping the backpack button again. `Catalog`: `removeItems`
  for the vanilla classes' items (MagesStaff, class armors, CloakOfShadows, HolyTome, BrokenSeal, SpiritBow, TengusMask,
  KingsCrown, remains but SealShard), new TREASURES/PILLS/HERBS/TALISMANS/FORMATIONS/MANUALS/MATERIALS first in their lists
  (`Elixir.ALL`, `SpiritHerb.ALL`, `Talisman.ALL`, `FormationDisk.ALL`, `Treasure.all()` are public for it).
  `xianxia/DaoCodex`: the catalog tab's fifth button (`WndJournal.CatalogTab.DAO_IDX`), Gongfa/Spell/Technique/Art entries,
  seen keys "M:/S:/T:/A:NAME" synced from `XianxiaHooks.tick`, stored in the journal file (`Journal` load/save, `dirty`).
- 0.18 (Dec 9 2026), lower bosses and gimmick rooms:
  - `xianxia/BossArenaLevel` (built by `Dungeon.newLevel` for 5/10/15/20/25 instead of the vanilla boss levels; old saves keep
    floors already made): 21x25 (30 wide on 20 via static `mapWidth()`, use it while building), hall x 2..18 y 4..20, centre
    (10,12), EXIT (10,2), ENTRANCE (10,22); per depth: 5 water/grass + EMPTY_SP purifying stones (`purifyCells`), 10 gate tiles
    (`gateCells`), 15 three `PowerTower`s (`towerCells`), 20 blood circle + PEDESTAL altar + an ImpShopRoom east of the hall
    (`onBossDefeated`/restore when `Imp.Quest.earnedShop()`), 25 ember ring + 4 pillars (`pillarCells`). Exit sealed while the
    boss lives (`transitionAllowed`: `BossArenaLevel.active()`).
  - `xianxia/mobs/LowerBoss` (abstract UpperBoss: tier = depth, HT (30+16t+0.4t^2) x hpFactor; `notice` seals + boss music;
    `dropRewards` (UpperBoss.die now calls it) = 2 spirit pills, DaoLoot, `BossLoot.dropFor`; die = unseal, bossSlain, badges,
    boss scores). `UpperBoss` gained `heroMarked`, `lightningSkill(id)` (a dodged one -> `BossLoot.onTribulationDodge`), and
    `strike` consumes `LowerBosses.CalamityDodge`.
  - `xianxia/mobs/LowerBosses` (`forDepth`, `ALL`, bestiary BOSSES): RotMire 부패 용맥의 탕괴 5 (CONDENSE, broken by standing
    on a purifying stone or water/wood/ice qi; `Turbid` qi x1.5), QimenDaoist 기문 둔갑 도사 10 (gate 0..7 picks the GATE
    pattern; jumps gates every 25%; `IllusionClone`s at half HP), IronPuppet 천공 고철 영괴 15 (LINK to a tower = immune,
    HP floor 50% while towers stand, a broken/sealed linked tower = overload; towers only hurt from adjacent; phase 2 when
    all are down), BloodSacrifice 만혼 혈제 20 (`SoulPilgrim`s walk to the altar: absorbed +HT/balance+1, slain balance-1;
    <= -3 backlash 12% HT, >= 3 forced BURST), CalamitySovereign 겁화 천존 25 (3 `CalamityRemnant`s, -25% damage taken each;
    TRIBULATION counts as lightning; BLAZE below 25% hits every hall tile it sees, pillars are cover; remnant kills give qi,
    cooldown -2, a `CalamityDodge` stack).
  - `xianxia/items/BossLoot`: treasures LotusMirror/BaguaCompass/OrbitCore/SoulScaleRing/CalamityWheel (tiers 1..5, icons
    TREASURES +90..94), pills ClarityPill/QimenSensePill/IronVeinPill/ReturnSoulPill/AvatarPill (Elixir icons 43..47 =
    PILLS3 +24..28), materials RotLotus/CloudHerb/StoneHeart/SoulFlower/CalamityFruit + ThunderShard (MONSTER_LOOT +11..15,
    +21); recipes material + spirit pill -> pill, ThunderShard + stormvine -> ThunderPill (in `Elixir.recipes()`); hooks
    `qiCost`/`qiTick` (Qi), `flatDamage` (heroDamage), `onKill`, `onTribulationDodge` (Tribulation + UpperBoss).
  - `xianxia/GimmickRooms` (`addTo` from `RegularLevel.initRooms`, branch 0, depth >= 2, `CHANCE` 0.35, `forceKind` from the dev
    menu): ReverseVeinRoom (qi use fills, waiting drains: `reversed` in Qi; RiftCore at 0/full qi), MistMazeRoom (view 1 via
    `viewDistance` in Level.updateFieldOfView, 3 after using qi (`onQiUsed` from Qi.pay/Talisman.use), stealth +4, bonus if no
    qi spent), KarmaAltarRoom (4 offers once each; realm offer = `KarmaDebt` 300 turns, `karmaDebt` in RealmSuppression.diff),
    EchoCorridorRoom (echoes walk the hero's trail two steps behind, bonus if never hit), ThunderNestRoom (strikes every 3
    turns, `LightningRod`s, lightning kills drop thunder shards, 3 dodges = a tribulation ward pill).
  - Dev menu: "다음 보스 층으로" and "다음 층에 기믹 방 만들기".
- 0.19 (Dec 9 2026), art trials and rank effects:
  - `Art.trialKind()`: INNER (the 8 combat arts), COMPREHEND (spell: know `spellCount(r)` spells of grade >= `spellGrade(r)`,
    then cast one; `ArtsBook.onSpellCast` from Spell.paid), CHAIN (talisman: `chainCount(r)` different kinds within
    `chainTurns(r)`, one of grade >= `chainGrade(r)`; `onTalismanBurnt` from Talisman.use, `Talisman.grade()`), EYE (formation:
    a hidden cell 20..70 steps away on a branch-0 RegularLevel, revealed within 2 + rank/2, step on it; leaving the floor
    fails), PILL (alchemy: 3 pills from a rank window of `Elixir.pillsByCost()`; `onBrewed` from PillRecipe.brew). `ArtsBook`
    `readyFor` (exp full, under the cap, no trial) vs `canStartTrial` (+ the kind's condition); failure still halves the exp;
    0.18 saves' count trials are dropped (`trial_v`). `ArtsTab` shows `trialStatus`/`trialRule` and a "위계 특전" button.
  - `xianxia/InnerWorld` (branch `BRANCH` 9, `Hall` level rebuilt every trial by removing it from `generatedLevels`; `Trial`
    hero buff keeps the return depth/branch/pos; `canEnter`: unsealed floor, no visible enemy; `guard` in
    heroDamageTaken turns a killing blow into expulsion (HP >= HT/5, trial failed); its stairs ask to forfeit
    (transitionAllowed); `tick` = the blood sea drain; `InnerBeast` ally for the beast trial; the hall drops a sword/spear/
    stones for those arts). `xianxia/mobs/ArtSpirit` (UpperBoss; copies the hero: HP avg hit x (10 + rank), damage 8% + 1%/rank of
    the hero's HT; rules: weapon arts only take full damage from `weaponArt` == its art, beast only from allies, guard/movement
    invulnerable with HP as the counter (turns held / marked strikes dodged), blood heals by its blows; die -> `InnerWorld.exit(true)`).
  - `xianxia/ArtPerks`: 8 effects per art (`has(h, art, rank)`, lines `xianxia.artperks.<art>_<rank>`, `list` for the window),
    hooked in XianxiaHooks (onHeroHit now returns the damage, lifesteal, evasion, onMiss, onHeroStruck, heroDamageTaken,
    onEnemyDeath, allyDamage, scroll/potion, tick), Hero.attackSkill (`sureHit`), Mob.damage (`allyTaken`), Spell (cost,
    efficiency, `onSpell`), DaoBook.onCast (cooldown), Talisman (keep, potency, `onTalisman`), FormationDisk (radius, strength,
    turns, keep), Elixir (potency, extra pill, `onPill`), SpiritHerb (`onHerb`), ArtsBook formation search. Buffs SwordRiposte,
    Momentum, FreeSpell, BellCooldown, Feinted; once-per-floor saves in `ArtsBook.guardSave/bloodSave`.

- 0.20 (Dec 9 2026), recipes and recipe books: `xianxia/items/RecipeGuide` (`PAGES` Xianxia_Pills/Talismans/Formations/Treasures,
  added to `Document.ALCHEMY_GUIDE` after the 9 vanilla pages, indices 9..12 = `FIRST_IDX`; `QuickRecipe.getRecipes` hands those
  to `RecipeGuide.page`; `WndJournal.AlchemyTab` has 13 buttons, the vanilla layout plus a row of 4). `xianxia/items/RecipeBook`
  (an AlchemyPage with the page's icon) is put on floors `BOOK_DEPTH` 2/4/7/11 while its page is missing (`onCreateItems`).
  14 more PillRecipes (NineGate/GreatRevival pills, the 6 상품 talismans, the 5 tier-2 disks): every pill, talisman and disk
  has a recipe now. `xianxia/items/TreasureForge` (a Recipe at the end of `Elixir.recipes()`): forge material + core (spirit
  pill/boss material = battle, herb = alchemy aid, talisman, disk, second forge material = forge aid), grade from the
  material (`tierOf`), random of `pool(tier, kind)`; the pot/guide show a `TreasureForge.Sample`.
- 0.21 (Dec 9 2026), faction shops:
  - Secret recipes: `RecipeGuide.isSecret` (talismans/disks of grade >= 1, pills of energy >= 6, never MaterialRecipe) only
    brew once known (`PillRecipe.testIngredients`; `RecipeGuide.Lore` hero buff saved `known`; a running alchemy trial's
    pills count as known); the guide dims them (`QuickRecipe.xianxiaLocked`). `xianxia/items/RecipeScroll` (READ =
    `RecipeGuide.learn`; `random(kind)` picks an unknown one) from shops and every Lower/UpperBoss.
  - `xianxia/FactionShops`: `State` hero buff (contribution per faction, one errand per faction HUNT/SLAY/DELIVER, pursuit
    `pursuer`/`pursuitLeft`/`pursuedDepths`, `raidsWon`). `addTo` from RegularLevel.initRooms (branch 0, depth >= 2, `CHANCE`
    0.3, own 40% / yao 30% / rival 30%, `forceFaction` from the dev menu) -> `ShopRoom` (7..9, Merchant in the centre, 9
    FOR_SALE heaps from `stock`: 3 methods, 3 spells, 3 recipe scrolls; `price` in contribution, x1.25 for other factions);
    `Hero.actBuy` -> `buy`, `Heap.title` -> `heapTitle`. `Merchant` (GimmickRooms.Fixture): sell (value/10 contribution),
    errand, or for a hostile hero (`hostile`: orthodox vs demonic shop and back) only `raid`. Yao/wanderer trade everywhere.
  - `xianxia/mobs/FactionMobs`: `RaidBoss` (UpperBoss, MINIBOSS, retreats instead of dying: `end(won)` destroys the goods,
    leaves one spoil + spirit pills, `FactionShops.raidWon` = +40+4d own contribution and `PURSUIT_FLOORS` 3 floors of
    pursuers). `Steward` 만보루 집사: seals the doors, 4 `BaguaPillar`s (damage x0.4 while one stands), 2 heals at <= 60% +
    `BindSeal` (Roots; blocks blink spells and SHADOW_STEP), flying swords on the outer ring, 15 turns = lost, <= 30% = won;
    either way the hero is thrown to the next floor. `GhostMerchant` 암시장 귀면상인: `BloodDebt` (Qi.pay/onHeroHit take gold
    and HP into his Barrier), blinks to a corner when hit leaving a `BloodDoll`, blasts unsold goods (3x3 fire/toxic), <= 40%
    flees with 3 turns of Vertigo. Pursuers (`OrthodoxPursuer`/`DemonicPursuer`, 2-4 per new floor from `tick`; a kill +3).
  - Dev menu: "세력 상점 (다음 층) / 공헌도" (force a faction's shop on the next floor, +100 to all three).
- 0.21.1 (Dec 9 2026), the yao guild's raid: the yao shop's menu has "rob" for every non-yao hero (`robConfirm`) ->
  `FactionMobs.YaoChief` 만요 상회 대장 (LARGE, speed 1.5, damage x1.4; doors -> BARRICADE via `sealDoors(terrain)`; drops 4
  `xianxia/items/YaoCore` 정제 요단 as FOR_SALE heaps and swallows the nearest every `SWALLOW_EVERY` 4 turns: claw element
  fire (bleeding + burning) -> wood (roots 2) -> thunder (chain to 2 more within 2); skills `claw` = 3-tile 90-degree fan
  within 2, `charge` = line up to 9 when 3+ away, smashes FOR_SALE heaps, stops at the first char (x1.5); every 3rd turn
  inhales (marks the 8 cells, doesn't move) then roars: throw 2 + paralysis 1, 2 `ShopBeast`s (`SpiritFox`, `IronCub`,
  max 4) from the corners; at 35% `beforeGoods` leaves the cores on the floor as loot). `YaoPursuer` (BloodWolf) hunts after a
  won yao raid; a wanderer's raid reward goes to the other faction it has least of. `FactionMobs.raidAt` blocks buying in a
  fighting shop (vanilla gold buying used to slip through). YaoCore: absorb = half qi, method exp 15, yao +1/4 level.
- 0.21.2 (Dec 9 2026): the owner's shopkeeper pictures `tools/xianxiaart/npc_art/{orthodox,demonic,yao}_merchant.png,
  yao_beast.png` -> `tools/xianxiaart/make_npc_sprites.py` (fixed pitch per picture 16/12/12/12 via make_hero_sprites'
  `native_pitch`, background cut by colour distance only so the white robe stays, 6 derived frames: idle, breathing,
  wind-up, attack, die x2) -> `sprites/xianxia_<name>.png` read by `xianxia/mobs/NpcSprites` (`ArtSprite`: frame width =
  texture width / 6, scaled to `drawHeight` 16/17/16 and 22 for the beast, which `YaoChief.elementColor` tints). Used by
  `FactionShops.Merchant`, `Steward`, `GhostMerchant`, `YaoChief`.
- 0.21.3 (Dec 9 2026): the owner's boss attack effects `tools/xianxiaart/fx_art/boss{1..4}_*.png` (toxic vortex, bagua orb,
  golden lance, blood vortex) -> `tools/xianxiaart/make_fx_sprites.py` (pitch 32/16/32/16, make_npc_sprites' `cut`) ->
  `effects/xianxia_boss_fx_<tier>.png`, drawn by `xianxia/BossFx.play(tier, from, cells)` (an Image per visible struck cell,
  grows and fades in 0.55 s, vortexes/orb spin, the lance turned from the boss to the cell; no GameScene = nothing) from the
  release of RotMire (both attacks), QimenDaoist (all), IronPuppet (all but LINK), BloodSacrifice (lance, burst).
- 0.21.4 (Dec 9 2026): the owner's hero effect sheet `tools/xianxiaart/fx_art/player_fx.png` (transparent, soft glow;
  rows wood/fire/earth/metal/water x bolt, long bolt, small impact, big impact; straight and ring slash) ->
  `tools/xianxiaart/make_player_fx.py` (premultiplied box downscale at pitch 6.4, glow alpha < 60 dropped, trimmed) ->
  `effects/xianxia_spell_<element>_<0..3>.png`, `xianxia_slash_line/ring.png`, drawn by `xianxia/HeroFx` (`kind`: wind ->
  wood, ice -> water, thunder/none -> metal): `bolt` (Spell BOLT short, BLAST/LINE long; replaces MagicMissile, callback
  on arrival, at once without a GameScene), `impact` (Spell bolt hit, LINE cells, `hitArea` cells, big at the centre),
  `swordQi` (Technique.SWORD_QI flies the straight slash), `slash` (XianxiaHooks.onHeroHit for every non-thrown hit,
  the ring slash when the blow kills).
- 0.21.5 (Dec 9 2026): `fx_art/boss5_calamity.png` (fire vortex with purple lightning, pitch 16, 31x31) ->
  `effects/xianxia_boss_fx_5.png`, `BossFx` tier 5 (1.45 tiles, spins) on every CalamitySovereign release.
- 0.21.6 (Dec 9 2026): the owner's lower boss pictures `npc_art/boss_{rotmire,qimen,puppet,blood,calamity}.png` through
  make_npc_sprites.py (pitch 16, calamity 12) -> `sprites/xianxia_boss_*.png`, `NpcSprites.RotMire/Qimen/IronPuppet/
  BloodSacrifice/Calamity` (draw heights 20/18/22/20/22); IllusionClone uses the daoist's sprite too.
- 0.21.7 (Dec 9 2026): `npc_art/mob_{bandit,vine,qifox,ironbear,illusion,straggler}.png` (pitch 16/auto/12/12/12/12) ->
  `NpcSprites.Bandit/Vine/QiFox/IronBear/IllusionCaster/SwordStraggler` (heights 14/16/11/18/15/15) for LowerMobs'
  Bandit, Vine, QiFox, IronBear, IllusionCaster, SwordStraggler; `Clone` = `IllusionCopy` (the caster at alpha 0.55, kept
  through resetColor). Remove a monster from `docs/MONSTER_ART_TODO.md` when its art arrives (Dec 10 2026, owner: the list holds only
  monsters still without art, each with a dot size in vanilla proportions, e.g. 12 x 15 for a person).
- 0.21.8 (Dec 9 2026): green-screen pictures (make_npc_sprites `cut` also drops green-dominant pixels, g - max(r, b) > 50,
  when the border is green) `npc_art/mob_{bloodshade,leygolem,leyflag,pillmutant,hexer,thunderjiao}.png` (golem and flag
  split from one picture; detected pitch, jiao 12) -> `NpcSprites.BloodShade/BloodGhost (11, alpha 0.7)/LeyGolem/LeyFlag/
  PillMutant/Hexer/ThunderJiao` (heights 15/11/19/15/16/17/18).

- 0.22 (Dec 10 2026): `Spell.artDamage` (+8% per spell art power) in `Spell.damage`; `XianxiaHooks.meditationTurns` x2;
  `killExp` past 2x maxLvl = x max(0.2, 2maxLvl/lvl) instead of 0. `xianxia/items/SpiritSatchel` (Bag, 30, herbs/talismans/
  disks, icon `ItemSpriteSheet.SPIRIT_SATCHEL` = row 49 col 6, its own ItemSprite as the WndBag/InventoryPane tab) from
  `XianxiaHooks.initHero` and once for old saves via `ArtsBook.satchelGiven` in `tick`. `Art.HERBALISM` (13th, appended:
  saves keep their arrays) with `TrialKind.HARVEST` (`harvestCount/Turns`, `ArtsBook.onHarvest`). `xianxia/Herbalism`:
  `Garden` blob (value = turns x 8 + quality; ripens into `SpiritHerb.randomHerb(quality)` on its tile), `cast`/`plant`/
  `canPlant`, `growTurns`, rank effects (cost/cooldown, extra herb, qi, seed, wild seedlings in `tick`, herb heal via
  ArtPerks.onHerb). Six `Spell`s `Form.PLANT` (Effects PLANT/GROWTH/BLOOM, grades 0..5; `freeSlot()` = no slot needed,
  `DaoBook.slotted` true once known; `qiCost`; no CastAim); SOW_SPIRIT known by everyone (onInitHero + every load);
  `DaoLoot.random` gives grades 4-5 (planting only) a third of the time when the roll passes 3.
- 0.22.1 (Dec 10 2026): seedlings never ripened: the static `Blob.seed` doesn't add a new blob to the actors (vanilla
  wraps it in `GameScene.add`), so `Herbalism.plant` now calls `GameScene.add(garden)` (duplicates are ignored; old
  seedlings grow after a reload, when `Actor.init` adds the level's blobs). WndInfoCell shows a seedling's turns left
  (`Garden.tileDesc(cell)`, key `desc_turns`).
- 0.22.2 (Dec 10 2026): `npc_art/mob_{avatar,remnant,guardian}.png`, `statue_{dragon,tiger,bird,tortoise}.png`, `brazier.png`
  (detected pitch; per-picture `ISLAND` in make_npc_sprites keeps the guardian's orbs) -> `NpcSprites.DemonAvatar/AncientRemnant/
  FourSymbolsGuardian/SymbolStatue/Brazier` (heights 17/18/22/16/12). `ArtSprite.build(asset)` can be re-run: `SymbolStatue`
  picks its sheet by the statue's `symbol` in `link`; sealed statues and unlit braziers are darkened in `resetColor`.
- 0.22.3 (Dec 10 2026): `npc_art/{gu_jar,gu_insect,gu_king,power_tower,pilgrim_a,pilgrim_b,ghost_soldier,remnant_wind,remnant_fire,
  remnant_thunder,sword_cultivator}.png` (detected pitch) -> `NpcSprites.GuJar` (12), `GuInsect` (king sheet 14, else 8 + 0.75 per
  eaten up to 4, brood tint 0.25; `refresh()` from devour/crown), `PowerTower` (20, kinds 1/2 tinted), `SoulPilgrim` (kind 0 =
  pilgrim_a/b by id parity, 14; kind 1 = ghost soldier, 13, alpha 0.75), `CalamityRemnant` (sheet by kind, 15), `SwordCultivator`
  (15). Sprites that pick a sheet from the char set `ch` and call `build` in `link` first. `FactionMobs.OrthodoxPursuer` keeps
  the tinted statue (it extends SwordCultivator but has no picture yet).
- 0.22.4 (Dec 10 2026): crash fix: `ArtsBook.act`'s formation search ran right after a floor change, before the hero's
  `fieldOfView` was resized for the new floor (17x17 side floor -> a big floor: ArrayIndexOutOfBounds in `Hero.search`);
  it now waits until `ArtsBook.searchable` (fov length = level length).
- 0.22.5 (Dec 10 2026): `npc_art/up_{talisman,formation,bloodcult,corpse,jiangshi,souldevourer,bloodwolf,ninetail}.png`,
  `boss_{flooddragon,bloodsea,swordimmortal}.png` (chunky pixel art; sparkle box bottom-right painted over; detected pitch) ->
  `NpcSprites.Up<Class>` for TalismanCultivator/FormationMaster/BloodCultivator/CorpseRefiner/Jiangshi/SoulDevourer/BloodWolf/
  NineTailFox/FloodDragonKing/BloodSeaPatriarch/SwordImmortal (heights 15/16/16/15/15/15/9/16/22/20/19). ThunderHawk keeps
  the tinted bat; `FactionMobs.YaoPursuer`/`DemonicPursuer` pin their old Ripper/Senior looks.
- 0.22.6 (Dec 10 2026): `npc_art/{up_thunderhawk,bagua_pillar,blood_doll,orthodox_pursuer,demonic_pursuer}.png` ->
  `NpcSprites.UpThunderHawk` (11), `BaguaPillar` (18), `BloodDoll` (10), `OrthodoxPursuer`/`DemonicPursuer` (15), set on
  ThunderHawk and FactionMobs' BaguaPillar/BloodDoll/OrthodoxPursuer/DemonicPursuer; only YaoPursuer keeps a placeholder.
- 0.22.7 (Dec 10 2026): `npc_art/{yao_hunter,spirit_fox,iron_cub,summon_golem,summon_flower,summon_insect,summon_wraith,inner_beast,
  rift_core}.png` -> `NpcSprites.YaoHunter` (11), `SpiritFox` (9), `IronCub` (12), `SummonGolem` (14), `SummonFlower` (10),
  `SummonInsect` (9), `SummonWraith` (14, alpha 0.8), `InnerBeast` (8, alpha 0.85; `InnerWorld.InnerBeast` pins it, it extends
  the golem), `RiftCore` (12). SpiritSummon's tinted vanilla sprite classes are unused now.
- 0.22.8 (Dec 10 2026): `npc_art/{echo,lightning_rod}.png` -> `NpcSprites.Echo` (15, alpha 0.6) for `GimmickRooms.Echo` and
  `NpcSprites.LightningRod` (15, tinted dark while `GimmickRooms.LightningRod.isActive()` is false). Alpha sprites call
  `resetColor` from `link` too. Every monster has the owner's art now (MONSTER_ART_TODO.md is empty).
- 0.22.9 (Dec 10 2026): the owner's hero select illustrations `tools/xianxiaart/splash_art/{orthodox,demonic,yao,wanderer}.png`
  (16:9) -> `tools/xianxiaart/make_splashes.py` (the Gemini star at (0.911, 0.836) of the picture filled in by diffusion, 800x450)
  -> `splashes/<class>.jpg` (`Assets.Splashes.ORTHODOX..WANDERER`, `HeroClass.splashArt`). `HeroClass.splashFocus()` (character's
  x share: 0.18/0.51/0.42/0.26) places the background on portrait screens in `HeroSelectScene.setSelectedHero`.
- 0.23.0 (Dec 10 2026), innate fates: `xianxia/Destiny` (hero buff, added unchosen by `XianxiaHooks.initHero`, old saves get none;
  `Fate` enum: cost > 0 good / < 0 bad, `pair` = mutually exclusive; `START_POINTS` 3, `points(set)` >= 0 to confirm; saved
  `fates`/`chosen`/`saved_depth`). `tick` opens `xianxia/WndDestiny` (ScrollPane rows dispatched by y in `onClick`, tap toggles and
  replaces an excluded fate, Random/Clear/Confirm, can't be closed); `Origin.tick` waits for `Destiny.settled`. Effects:
  XianxiaHooks heroHT/heroDamage/accuracyMult/evasionMult/drBonus/heroDamageTaken/train (`artsMult(h, art)`)/killExp/
  meditationFactor/breakthrough (`onBreakthrough`: HEART_DEMON injury)/tryRevive (`save`: HEAVEN_FATE once per depth, HP/4),
  Qi.max and Qi.act (`qiRate`), Tribulation.strike, and vanilla `//Xianxia:` hooks in Gold.doPickUp (`goldMult`),
  Shopkeeper.sellPrice (`shopMult`), Hunger.act (`hungerDelay`), Regeneration.act (`regenDelay`). PATRON's items in `choose`.
  `summary()` in the manual's description. Strings `xianxia.destiny.d_<fate>(_desc)`, `xianxia.wnddestiny.*`.
- 0.23.1 (Dec 11 2026): `Destiny.Fate` is now data: `(grade 0..6, cost, pair, "stat:n,...")` for the 175 fates of the
  ruliweb page (grades 회색/녹색/청색/선/성/신, enum names romanized, ko `_desc` = the page's line, en `_desc` empty) and 19
  penalties (grade 6 `PENALTY`: 원혼유한/공포/경상/역병/생기제약/원혼전신 from the page, then 0.23.0's bad fates, old enum names
  kept); the generator is gone, edit the table by hand. `Stat` (wiki units: ATK, DEF, CRIT, GUARD, weapon arts SWORD/BLADE/
  SPEAR/FIST/PALM/FINGER/ALL/RANGE, WIS, roots FIRE..WOOD/ALLROOT/OTHER (= "그 외 영근"), QI, LUCK, LIFE, HP, SPEED, FOOT, FOCUS,
  STAMINA, MOOD, CHARM, FAME/ORTHO/DEMON (starting faction contribution), GEO/PILL/FORGE (art exp), CULT, MARKET, STONES; plain
  percentages *P; specials PILL1-3, METHOD1-2, SPELL1, TREASURE, HEARTDEMON, PLAGUE); the mapping is in Stat's javadoc and
  `Fate.effects()` writes the game lines (`s_<stat>` keys). New hooks: `critMult` in heroDamage, `spellMult(h, element)` in
  Spell.efficiency, `speedMult` in Hero.speed (vanilla `//Xianxia:`); dropped: armor, qiRate, HEAVEN_FATE save, PATRON.
  `START_POINTS` 4. `WndDestiny` groups rows under foldable grade headers (`open[]` static, penalties start open, grade colours).
- 0.23.2 (Dec 11 2026): `SpiritRoot.roll` gives 1..5 roots (Claude's odds 8/17/30/28/17%), `cultivationMult` 3/2/1.5/1/0.5
  (owner), `purity` 2/1.4/1/0.8/0.6 (Claude), names `grade_4` 사영근 / `grade_5` 오영근, `line_cultivation_down` for 5 roots.
  Old saves keep their 1..3 roots and get the new multipliers.
- 0.23.3 (Dec 11 2026): `Destiny.Fate.TESTER` [시험용] 천기누설 (grade 6, +9999 points, `Stat.NOSCORE`; every good fate costs
  660 in all): `Destiny.voidsScore` sets `Statistics.chalMultiplier` 0 in `Rankings.calculateScore` (`//Xianxia:`); the
  Random button never picks it. Shown in every build.
- 0.23.4 (Dec 11 2026): `xianxia/FatesTab` = WndHero's fourth tab (xianxia heroes only, `Icons.SCROLL_COLOR`, `lastIdx` 3,
  reset to 0 without it): a ScrollPane of text blocks (spirit root summary, origin summary, every fate's name in
  `WndDestiny.GRADE_COLOR` + `Fate.desc()`), rebuilt by `refresh()` whenever the tab is selected. Strings `xianxia.fatestab.*`.
- 0.23.5 (Dec 11 2026): HeroSelectScene's start button opens `new WndDestiny(Runnable)` for xianxia classes (back cancels;
  confirm puts the picks in static `Destiny.pending` and runs `startRun`); `onInitHero` moves them into the buff's `preset`
  (saved `preset`) and the first `tick` applies them with `choose` without a window. Runs started elsewhere (dailies) still
  get the in-game window. CultivationManual's description no longer appends `destiny.summary()`.
- 0.23.6 (Dec 11 2026): the 57 fates with a positive root stat (element bodies, 해자, 도태 ...) are gone (`d_<name>` strings too;
  old saves drop them on load). Root fates `ROOT_FIVE/FOUR/THREE/TWO` (grades 0..3, `Stat.ROOTN`) and `ROOT_METAL..EARTH`
  (grade 4) / `ROOT_THUNDER/ICE/WIND` (grade 5) (`Stat.ROOTEL` = element ordinal + 1), all `pair` 8, cost = grade + 1.
  `Destiny.applyRoot` -> `SpiritRoot.force(h, n, single)` (random basic elements, no variant roll) from `onInitHero` before
  `DaoBook.onInitHero` (start spells follow it) and again in `choose` for in-game picks (skipped when `matches`).
- 0.23.7 (Dec 11 2026): `ROOT_FIVE` is a penalty (grade 6, +4 points, like 탁한 영체), still `pair` 8; line `s_rootall`.
- 0.23.8 (Dec 11 2026): the catalog drew `item.image` (the field), which the mod's items leave 0 (they override `image()`), so
  all 223 of its entries were blank; `WndJournal.addGridItems` calls `image()` now, unseen mod items keep their picture (title
  still ???), and `Item.collect` marks mod items seen when picked up even unidentified (`xianxiaCatalog`, //Xianxia).
- 0.24.0 (Dec 11 2026), lifespan: `xianxia/Lifespan` (hero buff from `initHero`/old saves in `tick`, `act` = one turn; age =
  16 + turns / `TURNS_PER_YEAR` 100 + burnt years; `baseLimit` per realm 120/250/450/800/1500/3000/6000, true immortal and
  daluo eternal; x `limitMult` (1 + `bonusShare` + `Destiny.lifeShare` (the fates' 수명 stat, +N% now, no longer HP) + wood
  root 0.2 + main method EVERGREEN/EARTH_VEIN 0.2, AZURE_EMPEROR 0.4 + worn `Treasure.JudgeBrush` 0.2) + `bonusYears`.
  Frailty from 80% of the limit: `hpMult` up to -25% (heroHT; `updateHT` per 10% step) and `damageMult` up to -20%
  (heroDamage); warnings at 80/90/95%. At the limit `end`: an unclosable WndOptions, then `Rebirth.choosePerk` (a counted
  rebirth with a perk) from nascent soul on, else `Rebirth.ageOut` (`Dungeon.fail(Lifespan.class)`, rankings "수명이 다해
  윤회에 들었다"). Burning: CultivationManual `AC_BURN` 연수 (5% of the limit, 10 years min, demonic half; `BurningLife` 30
  turns damage x1.5, full qi, +HT/4), `Tribulation.fail` 5% (5 min), `LowerMobs.Hexer` bolts 1 year, `SoulDevourer` bolts 3,
  penalty fate `SHORT_LIFE` 단명 (life -30, +3 points). Lengthening: `Elixir.LongevityPill` 연수단 (icon 48, +5% of the limit
  in years, 15 min; RARE; lingzhi + sungrass 4) and `SourcePill` 수원단 (icon 49, +10% limit; PRECIOUS; lingzhi + spirit pill 9,
  secret), lingzhi +5 years +5 per realm, dragon blood fruit +5% limit. WndHero's stats tab "나이" line (HEIGHT 160).
- 0.24.1 (Dec 11 2026): the owner's `tools/xianxiaart/icon/app_icon.png` -> `tools/xianxiaart/make_app_icon.py` (cropped to the
  stone frame `CROP`, rounded corners; legacy + adaptive fg at `FG_DP` 78 on the picture's black + monochrome = bright bagua,
  main and debug mipmaps) and `title_art/title_src.png` (756x1344) -> `make_title_art.py` (Gemini sparkle diffused out, lower
  half darkened) -> `interfaces/title_art.jpg` (`Assets.Interfaces.TITLE_ART`); `TitleScene` draws it cover-fit from the top,
  scale capped so the logo bottom (`TITLE_ART_LOGO_BOTTOM` 578 source px) stays within half the height, buttons below it;
  the vanilla banner/torches/glow signs are hidden (ported from the Seven Sins mod).
- 0.24.2 (Dec 12 2026): `MethodManual`/`SpellSlip` READ: already known -> `already` message, locked (`lockReason`: class, root,
  realm) -> `cannot` + the reason; both keep the item and take no turn (no more re-read exp: method exp +20 / spell art +15).
- 0.24.3 (Dec 12 2026): `xianxia/items/Epiphany` (strings `xianxia.items.epiphany.*` in items*.properties): for xianxia heroes
  `PotionOfDivineInspiration.drink` -> `inspire` (WndOptions of the 13 arts with their exp, full ones disabled; pick = exp to
  `Art.MAX_EXP`, the potion is used, 1 turn) and `ScrollOfMetamorphosis.doRead` -> `transform` (pick one of the hero's roots,
  then a basic element it lacks, `SpiritRoot.swap`; `updateHT`, `readAnimation`; warns when the main method no longer fits).
  Both identify on use but are used up only on the final pick. The two items' vanilla `desc` strings were rewritten.
- 0.24.4 (Dec 12 2026): `make_fx_sprites.py` `BEAMS` writes `effects/xianxia_boss_fx_3_beam.png` (the lance turned to point right,
  28x14); `BossFx.beams(tier, from, cells, joinRuns)` draws `Beam`s (burst cols 0..10 and tip after `SHAFT` 16 keep their length,
  the shaft column stretches; flash then fade in 0.5 s): with joinRuns straight runs of struck cells become one beam from the end
  nearer the boss, other cells get a beam from the boss. IronPuppet's release uses it (BEAM joined, SLAM/shrapnel radial).
- 0.24.5 (Dec 12 2026): `XianxiaHooks.areaMult()` is a float now, 1.5 on 1..25 / 2 upper (`scaleCount(n)` rounds it for mob
  limits, floor 1's mobs, traps and extra specials); `roomMult` 2.3 / 2.8 (measured headless: 1.51x / 1.96x walkable area).
  `Tribulation`: each wave's `Pattern` (SCATTER, CROSS, RING from realm 0, SALTIRE from 1, STRIPES from 2, all for the
  ascension; shown over the hero's head, strings `p_<pattern>`), the last wave of a 3+ wave tribulation is CONVERGE (all
  within RADIUS but max(2, 4 - realm/2) free tiles); `ensureEscape` keeps one free neighbour unmarked; `gold` tempering tile
  (40% of waves from golden core / the ascension, 20% before; orange; struck there = `TEMPER_DAMAGE` 0.35 and
  `Tribulation.Tempered` +1 stack, +2% max HP each in heroHT, MAX 15); from nascent soul (`LINGER_REALM` 3) 35% of waves mark
  half their tiles violet (`lingerNext`) and strike them again next wave (`lingering`). Hints once per tribulation (`told`).
- 0.24.6 (Dec 12 2026): `Tribulation.Kind` per wave (`pickKind`; never wave 0 or CONVERGE): FIRE (from realm 1, 30%; red marks,
  strike x0.7, no gold tile; struck tiles become `embers` for `EMBER_TURNS` 3 acts, `burnEmbers` at the top of `act` hits
  whoever stands there for 20% of a strike, lethal = fail; flame bursts; `ensureEscape`/CONVERGE avoid embers) and HEART (from
  realm 2, 30%, once per tribulation, twice for the ascension; `callPhantoms`: 1 + (realm >= 4) + ascension
  `xianxia/mobs/TribulationPhantom`s 2..3 tiles away = MirrorDemon without braziers/miniboss, HT 30% of the hero's, damage
  x(0.4 + 0.03 realm), no exp/drops, slain = qi max/4; `Tribulation.guard` (XianxiaHooks.heroDamageTaken) turns their killing
  blow into a failed tribulation; `vanishAll` on success/fail). Status title `k_fire`/`k_heart` + the pattern. Strike visuals
  only with a sprite (headless tests).
- 0.24.7 (Dec 12 2026): `ArtSpirit.setup` HP = max(10, the hero's average hit x (8 + rank)) for the hit-to-kill arts (the
  old floor of half the hero's HT made high-level phantoms 10000+ HP); `UpperBoss.softThreshold()` (default max(12, HT/12)),
  ArtSpirit softens only past HT/3. Phantoms already in a running trial keep their saved HP.

## Conventions
- Mark every change to vanilla code with a `//Xianxia:` comment; put new code in its own packages.
- Strings: English and Korean only; `%%` only in strings fetched with format args (Messages.get without args returns
  the raw text), appended directly to messages/*.properties under `###### Xianxia: ... ######`
  headers (no source copies). Keys of classes in `xianxia/` start with `xianxia.` and live in actors*.properties.
- Compile check without Gradle/Maven access: `bash tools/compilecheck/check.sh` (prints `exit: 0`).
- Headless level generation test: Gdx.app/files/Preferences stubbed with java.lang.reflect.Proxy,
  `FileUtils.setDefaultFileProperties(Local, "")`, `Game.instance` via `Unsafe.allocateInstance`, `Dungeon.daily = true`,
  a texture-free `com.watabou.noosa.TextureFilm` stub first on the classpath, then `Dungeon.init()` + `Dungeon.newLevel()`.
