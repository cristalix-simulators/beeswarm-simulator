# Beeswarm configs

Served by `ClasspathConfigProvider("configs")` from
`plugin/src/main/java/dev/matswuuu/simulator/beeswarm/config/BeeSwarmConfigModule.java`.

Keys are **paths inside a merged tree**, not filenames. Every `*.yml` under `configs/` is parsed
and deep-merged into one tree (arrays concatenate), then each `ConfigSupplier` binds by looking its
prefix up as a dotted path. So `simulator.egg` may live in `egg.yml` and `simulator.incubator.autoGrower`
in `incubator.yml`; the file a value lives in is a convention, not a binding rule.

Values use `${ENV_VAR:fallback}` for environment overrides, or `${some.config.path}` to reference
another key in the merged tree. A bare `${ENV_VAR}` throws `MissingValueException` when the variable
is unset — always give a fallback.

`PROFILE` must be set in the server environment: `ConfigurationService.setProfiles` runs before any
file is read and throws `NullPointerException: profile must not be blank` otherwise.

## Why some of this is placeholder content

`ConfigurationService.reload()` throws on the first registered prefix whose bound instance violates
its class's `@NotEmpty` / `@NotBlank` / `@NotNull` / `@Min` constraints, and `BaseConfigModule.init()`
ends in `reload()`. The platform registers 59 prefixes (27 from `ConfigModule`, 4 from
`BaseConfigModule`, 21 from `WadaConfigModule`, 2 from `WadaAddonsConfigModule`, and five game
prefixes of ours); 29 of them need at least one value, and an empty collection fails validation
just as hard as a missing one. Everything below exists so the server can boot. Each row still needs
real content before its wave ships.

Four of the 54 platform prefixes are not in the wave table below because they are not
placeholder content — they are real, seeded by Task 2, and still load-bearing. Do not prune any of
them; each breaks `reload()`:

| Prefix | File | Required by | Status |
|---|---|---|---|
| `core.realm` | `core.yml` | `RealmConfig.readableName` is `@NotBlank` | real — seeded by Task 2 |
| `simulator.resourcePack` | `simulator.yml` | `ResourcePackConfig.url` is `@NotBlank` | real — seeded by Task 2 |
| `simulator.database.mongo` | `simulator.yml` | `MongoConfig.user` / `.password` / `.database` / `.playerCollection` are `@NotBlank`, `.hosts` is `@NotNull` | real — seeded by Task 2 |
| `simulator.player` | `simulator.yml` | `PlayerConfig.defaultItemLimit` is `@Min(1)` and defaults to 0, which violates it | real — seeded by Task 2 |

The remaining 29 platform prefixes need no entries at all: the 23 `wada.*` ones, plus
`simulator.permission`, `simulator.whitelist`, `simulator.inventory`,
`simulator.chat` and `simulator.visual.worldDisplay` — every field on those classes is optional or
has a default. They are not tracked here. 4 + 21 + 29 = 54 platform prefixes, plus the five game
prefixes below.

### Two of those 29 now hold content, and it is deliberately inert

`configs/permission.yml` and `configs/chat.yml` were added by Task 43. They are the monolith's
`sprukkit/core/permission.yml` and `sprukkit/wada/chat.yml`, verbatim, and they carry **five real
player UUIDs** — as mapping keys under `groupMembers`, which is the one shape an otherwise-sound
value-only leak scan cannot see — plus the permission-group names those keys map to, a pinned
minecraftcapes gallery URL on `GAME_DEVELOPER`'s cape, and one per-realm chat id. These are real
identifiers returning to a tracked file, in every clone, fork and resource-bearing build artefact.

They are inert, and that was verified rather than assumed:

- `PermissionConfig` declares exactly one property, `permissions: Map<UUID, Set<String>>`. The
  monolith's `groups` and `groupMembers` are therefore unknown properties the mapper ignores.
  Proven both ways: writing `permissions: 5` fails
  `ConfigResourcesTest.everyRegisteredConfigPrefixValidates`, while an unknown key with the same
  wrong type beside it passes. Nothing in the game reads a permission group or a cape URL.
- `simulator.chat` is not a registered prefix at all — nothing in `ConfigModule` or
  `BaseConfigModule` binds it — so `configs/chat.yml` is an inert slice of the merged tree.

So the restored files are a faithful record of the monolith, not live configuration.

The migration tool's own `check_superseded` guard was re-pointed at these files by changing their
rules from `dropped` to `migrated`, and the change is deliberate and visible: the guard scans on
`status == "dropped"`, so a `migrated` rule is out of its scope. See the two rules in
`tools/migrate-configs/migrate_configs.py` for why the status and not the target is the lever, and
for the 26 findings the guard produced on the run where the values were still `dropped`.

A stat name used under `simulator.booster`, `simulator.aura`, `simulator.pet`, `simulator.rebirth`,
`simulator.quest`, `simulator.battlePass`, `simulator.beeswarm.badge`,
`simulator.beeswarm.item.shopItem.tool`, `simulator.beeswarm.item.shopItem.armor` or
`simulator.beeswarm.item.shopItem.amulet` (and the other prefixes listed in
`ConfigResourcesTest.STAT_REFERENCING_PREFIXES`, which is the authoritative list) must exist in
`simulator.stat` **with the same `type`**: `Stat.canMerge` rejects a different class, so a mismatched
bonus is dropped silently, and `PercentStatRange.supports()` requires
`stat.getClass() == PercentStat.class`, so a mismatched range is dropped just as quietly.
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` enforces it.

**`simulator.beeswarm.mob` is absent for the same reason as the two below it: a `BssEnemyMobDefinition`
holds no `Stat` and no `StatRange`, so the walk would collect zero references from it.

`simulator.shop` is deliberately absent from that list, and adding it would break the guard rather
than strengthen it.** A `ShopProductDefinition` holds a `GameObject` name and a resource price and no
`Stat` or `StatRange` at all, so the walk would collect zero references from it — and that test fails
any listed prefix from which it collects none, precisely so a prefix cannot claim coverage it does not
have. `BssShopTest.theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix` walks the bound `ShopConfig`
and asserts the same thing from the other side, so the day a product grows a stat field, the failure
names the fix (re-type it against `simulator.stat` *and* add the prefix).

`simulator.perk` is absent for a different and more interesting reason: `PerkDefinition` carries
`name`, `displayName`, `description` and `textureDisplay` and **no stat at all**, so every entry
grants nothing, mismatched or otherwise — a perk on this platform is a *name* the call sites test,
and the two numbers the monolith attached to perks (`double_pollen`'s and `honey_speed`'s `4D`) are
Java constants in `BssPerk`, not config values, because the platform's bean cannot carry them.
`BssShopTest.perkDefinitionsGrantNoStatAndSoCannotHideAMismatch` is a reflection sweep that fails the
day that stops being true, and `BssPerkWiringTest.aPerkGrantsNoStatEvenThroughItsSuperclass` is the
wider version that also walks the class hierarchy and asserts the prefix is absent from the guard's
list as a value.

| Prefix | File | Owning wave | Status |
|---|---|---|---|
| `simulator.beeswarm.badge` | `badge.yml` | Wave 2 (Task 24) | real — all 23 of the monolith's badges, and all 322 of its numbers, verbatim; it re-keys five ways and it is the first prefix whose subsystem had **no** platform support at all. See below. |
| `simulator.beeswarm.field` | `field.yml` | Wave 1 (Task 9, Task 43) | **partial — all 16 of the monolith's fields, every `beesRequired`/`value`/`fieldColor`/colour weight verbatim; only the geometry is invented. See below.** |
| `simulator.beeswarm.item.shopItem.amulet` | `amulet.yml` | Wave 2 (Task 19) | partial — all 17 of the monolith's amulets and all 123 of its buff **ranges**, verbatim; re-keyed, and it resolves a five-file prefix collision. The ranges are not rolled yet: the roll needs a `Random` and the player's equipped amulet, so it is the stardust wave's. See below. |
| `simulator.beeswarm.item.shopItem.armor` | `armor.yml` | Wave 2 (Task 18) | real — all 34 of the monolith's armour pieces, values verbatim; re-keyed five ways, and it resolves the four-file prefix collision the tool slice left open. See below. |
| `simulator.beeswarm.item.shopItem.tool` | `item.yml` | Wave 2 (Task 17) | real — all 20 of the monolith's tools, values verbatim; re-keyed in four ways. See below. |
| `simulator.beeswarm.item.shopItem.sprinkler` | `sprinkler.yml` | Wave 3 (Task 36) | real — all 5 of the monolith's sprinklers and all 15 of its numbers, verbatim; re-keyed three ways and **not one stat retyped**, which is the finding. It is also the first `shopItem` prefix whose subsystem has a reader that runs every second. See below. |
| `simulator.beeswarm.structure` | `structure.yml` | Wave 3 (Task 37) | real — all 10 of the monolith's structures across 6 files that all declared the bare key `structure`, re-keyed four ways; `location:` becomes `point:` because it was always a map point *name*, and `name:` and `answer:` are dropped. **One of the six kinds has a ported press rule and five refuse by name.** It is deliberately **absent** from `ConfigResourcesTest.STAT_REFERENCING_PREFIXES` below, because no entry carries a stat: the booster's one buff is built in Java, and the guard fails a listed prefix that yields nothing. See below. |
| `simulator.stat` | `stat.yml` + `stat-monolith.yml` | Wave 1 (Task 6, Task 13) | real — all 48 of the monolith's `StatName`s, plus the 8 this platform composes. `stat.yml` is hand-written; `stat-monolith.yml` is generated. See below. |
| `simulator.world` | `world.yml` | Wave 1 | real — the starting apiary; later worlds are Wave 1's job |
| `simulator.resource` | `resource.yml` | Wave 2 (Task 22) | real — the game's currency, and **two** entries rather than one: the `honey` balance and the `honey-earned` counter. See below. |
| `simulator.aura` | `aura.yml` | Wave 2 | placeholder |
| `simulator.battlePass` | `battlePass.yml` | Wave 2 | placeholder |
| `simulator.booster` | `booster.yml` | Wave 2 (Task 20) | real — all 12 of the monolith's purchased boosters, values re-keyed four ways. See below. |
| `simulator.guide` | `guide.yml` | Wave 2 | placeholder |
| `simulator.leaderboard` | `leaderboard.yml` | Wave 2 | placeholder |
| `simulator.lootBox` | `lootbox.yml` | Wave 2 (Task 31) | still a placeholder, and it has to stay one — the platform's crate is a **world block** and this repo cannot declare a map point. See below. |
| `simulator.beeswarm.item.modifier` | `modifier.yml` | Wave 2 (Task 31) | real — 48 stat ranges, 5 upgrade tables and 1 declared modifier verbatim, **and 320 generated definitions** (8 colours × 8 gems × 5 rarities), because the monolith generated them too. See below. |
| `simulator.beeswarm.item.lootbox` | `lootboxModifier.yml` | Wave 2 (Task 31) | real — `reward-probability` and all five `probability` tables verbatim, **and 40 generated crates** (8 colours × 5 tiers). See below. |
| `simulator.perk` | `perk.yml` | Wave 2 (Task 25) | real — all 7 of the monolith's perks, and **9** entries: the platform needs a definition *named* `vip-perk` and one named `cargo-module`, and grants no stat at all. See below. |
| `simulator.pet` | `pet.yml` | Wave 2 | placeholder |
| `simulator.quest` | `quest.yml` | Wave 2, quest slice (Task 55) | two nodes, and the prefix is **bound and driven end to end** — claimed, progress read from `honey`, completed. The monolith's 61-node tree stays deferred: five of its requirement kinds are inexpressible. Neither shipped reward pays. See below. |
| `simulator.shop` | `shop.yml` | Wave 2 (Task 22) | real — 10 shops and 27 products, every honey price the monolith's own honey-priced shops carried, verbatim; re-keyed in four ways, and 55 of the monolith's 82 entries are omitted for a stated reason. See below. |
| `simulator.visual.donateButton` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.object` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.text` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.tutorialButton` | `visual.yml` | Wave 4 | placeholder |
| `simulator.donate` | `donate.yml` | Wave 3 (Task 34) | real — 35 of the monolith's 62 products at its own prices key by key; 16 excluded, each with a reason in the file's own header. See below. |
| `simulator.awakening` | `awakening.yml` | not planned | placeholder |
| `simulator.rebirth` | `rebirth.yml` | not planned | placeholder |
| `simulator.event` | `event.yml` | Wave 3 | placeholder — one entry, and it is a placeholder. See below. |

`simulator.resource` had no owner until Task 22, which is the wave that made honey spendable. It
holds the game's currency, and it holds it as **two** resources rather than one — see the section
below, because a wave writing a `resource` quest requirement has to know which of the two to name.

## `simulator.beeswarm.badge` — 23 badges, a real port, and a counter that had to be owned

`badge.yml` is the first config file this project added for a subsystem simulator-core has **nothing**
for: zero classes, zero prefixes, zero entries. Every other Wave 2 slice was a catalogue for machinery
that already existed. So the file and the subsystem behind it are new, and the design question they
turn on is the one worth writing down — **does a badge progress against a stat, a resource, or a
quest?** The answer is none of the three.

### Every badge counts, and a balance is the wrong thing to read

The monolith had one event, `UserCompleteTaskEvent(QuestRequirement, String key, double delta)`, and
the badge half of `CompleteTaskListener` did

```java
badgeData.setCompleted(Math.max(0, badgeData.getCompleted() + e.getValue()));
```

**on the delta the event carried.** The emit sites are what establish that it was a delta and never a
balance, and they are not ambiguous:

| emit site | fired | reads as |
|---|---|---|
| `PollenConversionService.instantConvert` | `(MAKE_HONEY, honey)` — the amount it is about to bank, **before** `setHoney(getHoney() + honey)` | honey **earned** |
| `TokenService.onUserCollectToken` | `(COLLECT_ABILITY, 1L)`, twice per token | a count |
| `UserStatsUpdater.updatePlayTime` | `(PLAYTIME, hours)` from a `PLAY_ONE_TICK` delta it had just zeroed | an accumulator |
| `GamePlayerCollectPollenEventListener` | `(COLLECT_ANY_POLLEN_FROM_FIELD, <field>, pollen)` | pollen collected in one field |

This platform's only state-derived mechanism reads the opposite thing: `ResourceRequirementHandler
.getCompleted` is `target.getResource(name).map(GameResource::getValue)` — a **balance**. A badge
driven that way reopens the day the player spends the currency, which is precisely what Task 4
recorded for a "make ten honey" quest and why it declared `honey-earned` beside `honey`.

**So no counter resource is added, and none is needed.** `makehoney`'s counter already exists — it is
`CollectionProgressBridge.HONEY_EARNED_RESOURCE`, the same number, credited by the same call. The
other eight requirements have no producer on this platform at all (`DEFEAT_BOSS` and
`ADD_BATTLEPOINT` are Wave 3's mobs and ant challenge, `COLLECT_ABILITY` needs a collection to be
observable — the token system that produces one is ported but nothing produces the first token yet,
and the counter it would feed has no producer until `ServerBeeAbilityHandler` is registered,
`DESTROY_SPROUT` is deferred, `PLAYTIME` has no scheduler,
`COMPLETE_QUEST` has a registered handler and no registered listener, so its progress store is never
written), and `COLLECT_ANY_POLLEN_FROM_FIELD` needs
a **field** identity that `recordPollen` does not have — it is handed a `PollenColor`, and it is
handed no field name at all. Declaring 23 monotonic resources would be a second number for the
first and a field identity none of the twenty-two pollen requirements can supply.

**The badge map is the counter.** `BeeSwarmPlayer.badges` is the monolith's `User.badges` — a
`Map<String, BadgeData>` on the player, persisted by `BeeSwarmPlayerDocument` beside the pollen and
the bees — and `BssBadgeService.record` is the one method a producer needs. Two lines would wire it,
in `CollectionProgressBridge`, which is **frozen**, so this slice does not touch it:

```java
// CollectionProgressBridge.recordHoney
badgeService.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, honey);
// CollectionProgressBridge.recordPollen — and this one needs the field identity above first
badgeService.record(player, BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, color.name(), pollen);
```

### Progress is consumed by a promotion, not accumulated across one

The monolith's `BadgeService.reward` replaced the player's entry with a **brand new, zeroed**
`BadgeData`:

```java
private BadgeData nextBadge(BadgeData d) { ...; return new BadgeData(d.getName(), nextType); }
// and in reward():
userBadges.replace(name, nextBadge);
```

so the amount that earned the promotion is spent. That is consistent with the shipped thresholds
**increasing** (1 000 000, then 10 000 000, then 100 000 000) and it is what the badge menu drew:
`completed` over `requirementValues[nextOrdinal]` — a fraction of one rank's step, not a fraction of
a total. A cumulative reading would make the first threshold free and the last one out of reach in
any reasonable playtime. `BssBadgeService.record` reproduces the zeroing, and
`BssBadgeWiringTest.progressIsConsumedByAPromotionRatherThanAccumulated` is that claim executed.

The monolith's `QuestState` — the third persisted field, `IN_PROGRESS`/`COMPLETED`/`FINISHED` — is
**not** ported. It is a pure function of `rank`, `completed` and the thresholds, nothing ever
recomputed it, and a persisted derivable field is a field that can disagree with the thing it derives
from: editing a threshold in this file would leave every existing player in a state that no longer
matches their number. A badge is finished when its rank has no next one, and that is the rank.

### The two lists are indexed off by one against each other

`requirementValues` is indexed by the rank being **left**, so it has seven entries for eight ranks
and `ARCHON` has none. `buffs` is indexed by the rank being **held**, so it has seven entries and
`JUNIOR` holds none. Six entries, five entries, eight buffs — every one of those binds, validates and
grants a **neighbouring** rank's bonus, silently, forever. `BssBadgeConfig.validate()` rejects any
other size at boot, naming the badge, which makes it a config defect rather than a balance bug.

The off-by-one was checked against the monolith's two **independent** readers, which agree on this
reading: `GamePlayerInitializeBadgeListener` added `buffValues.get(ordinal - 1)` and
`BadgeService.reward` moved the total from `buffValues[ordinal - 1]` to `buffValues[ordinal]`. The
menu's third reader agrees too — `BadgeMenu.getData` shows `buffValues.getLast()` for `ARCHON` and
`buffValues[ordinal]` otherwise, i.e. the bonus you will hold *next*.

### The buff values are the monolith's, with nothing subtracted

Three Wave 2 slices had to convert a number: the boosters' `multiplier - 1.0` and the bear abilities'
`defaultValue * (m - 1)`, both because the monolith **multiplied** and this platform **adds**. **A
badge buff does neither conversion**, and the reason is the monolith's own `StatUtil`:

```java
public Stat merge(User u, String name, float value) { merge(u, name, value, 1); }
public Stat merge(User u, String name, float value, int multiplier) {
    u.getStatMap().get(name).sum(value * multiplier);   // multiplier is 1
}
// Stat.sum: this.value += value
```

The monolith summed the value straight onto the player's stat and read the result back as
`value * stat.multiplier` with that multiplier still at its default `1`. `SimulatorPlayer.getStatValue`
computes `baseStat.getValue() + Σ providerStat.getValue()` over every `canMerge` match. Same operands,
same operation — so all 161 buff values below are the monolith's unchanged, and the ladder is
**additive on the base**: a JUNIOR player with a fresh `scooper` reads `CONVERT_RATE 1.0`, a CADET one
reads `1.3`.

The same reasoning is why the buff is a `List<Stat>` rather than a name plus seven numbers. The
monolith declared no type at all — it came from the player's stat registry at merge time — so a config
in that shape cannot express a wrong type and therefore cannot be checked, and a wrong type is dropped
**silently**: `Stat.canMerge` compares `getClass()`. One `Stat` per rank costs seven repetitions of
the stat name and puts all **161** references inside
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes`.

### Nine of the eighteen stat names are `flat`, and they are the ones that read like rates

| stat names | monolith | here |
|---|---|---|
| `HONEY_PER_POLLEN`, `WHITE_POLLEN`, `RED_POLLEN`, `BLUE_POLLEN`, `BOMB_POLLEN`, `TOOL_POLLEN`, `BEE_POLLEN`, `RED_FIELD_CAPACITY`, `BLUE_FIELD_CAPACITY` | `percentage` | **`flat`** |
| `CONVERT_RATE`, `CAPACITY_MULTIPLIER`, `CRITICAL_POWER`, `MOVE_SPEED`, `INSTANT_CONVERSION`, `INSTANT_WHITE_CONVERSION`, `INSTANT_RED_CONVERSION`, `INSTANT_BLUE_CONVERSION`, `LOOT_LUCK` | `percentage` / `progressive` | `percent` |

All eighteen were `percentage` in the monolith's own `stats.yml`. The nine retypes are the same nine
the tool, armour, amulet and booster slices each retyped in turn, and the badge numbers are the bait:
a `CONVERT_RATE` ladder of `0.3 / 0.6 / 0.9 / 1.2 / 1.5 / 1.7 / 2.0` looks like multipliers, so a
reader checking types by eye would reach for `percent`. `HONEY_PER_POLLEN` is the one an eyeball
misses — it reads like a rate and is an amount.

**All eighteen are already in `BeeStatNames.allRequired()`**, so nothing had to be added to it: the
nine flat names are already composed by `pollen(PollenColor)`, `fieldCapacity(PollenColor)` and the
`BEE_POLLEN` constant, and the nine percent ones are among its constants.
`BssBadgeWiringTest.everyBadgeBuffNameIsAlreadyRequired` asserts that rather than leaving it to a
reader's arithmetic.

### The re-keying, and the five keys that are gone

| monolith | here | why |
|---|---|---|
| `badge.badges` | `simulator.beeswarm.badge.badges` | a bean binds at a prefix; the `list`-shaped walk is gone |
| `localizedName` | *dropped* | this project has no i18n layer. A `beeswarm.badges.makehoney.localizedname` key names a localisation entry nothing reads, and the text a menu draws belongs with the menu |
| `imagePath: "honey"` | `textureDisplay.path` | the platform's own display type, and the `simulator:textures/` prefix every other file here uses. The names after the prefix are the monolith's, under `resources/textures/gui/badge/`. **Nothing reads them yet** — the badge menu is client code and the `mod` module is a twelve-line entrypoint — so they are here to make a menu slice a rendering job rather than a transcription job |
| `requirement: "MAKE_HONEY"` | `requirement: MAKE_HONEY` bound to the `BssBadgeRequirement` enum | a typo becomes a `reload()` failure instead of a badge that never matches. **Only the nine the file names**; the monolith's `QuestRequirement` has 27 and the other 18 are quest-tree nodes |
| `requirementValue: "VALUE"` | `progressKey: VALUE` | "value" already means two other things on the entry |
| `buff: CONVERT_RATE` + `buffValues: [0.3, …]` | `buffs: [{name, type, value}, …]` | see above: 161 references become type-checkable, and 7 is one-per-rank |

### 23 badges, not 24, and the field ladder is 15 long

Three numbers in this file are not what the shape suggests, and all three are the monolith's:

- **23 entries.** The monolith's `I18N` names twenty-five localised badges — `coconut` and `pepper`
  are the two that have no entry in its own `badge.yml`. Two i18n strings and no configuration is the
  monolith's own inconsistency, and it is why the count is a test.
- **15 field badges over a 16-field world.** `ant` is one of the sixteen fields `field.yml` ships
  and **no badge keys on it**. Left as it is; closing it would be inventing an entry.
- **`mountain` starts an order of magnitude higher** — 2 500 000 against every other field badge's
  250 000, and 5 × 10¹² against their 5 × 10¹¹ at the top.

### What is *not* here: the reward, in both of its halves

The monolith's `reward` did four things. Two shipped (the rank replacement and the buff) and two did
not, for two different reasons worth keeping apart:

- **`guideService.completeRequirement(user, "complete-badge", 1)` — `GuideService` has no such
  method.** The platform's guide is a stage machine with its own requirement handlers and no
  "complete an arbitrary named requirement" entry point. The monolith's `"complete-badge"` was a
  requirement id in its own guide config, and `guide.yml` here is a placeholder with no such node.
- **`playerService.addItem(user, ItemName.TICKET, 10)` — `ticket` is not a registered `GameObject`.**
  It is one of the thirty monolith items this platform has no definition for, already listed in
  `BssShopTest`'s omission list, so `GameObjectService.create("ticket")` throws. Granting it would
  throw on the promotion path — inside the collection funnel, where `SafeScheduler.guard` catches and
  logs — so a player would lose the whole tick for a badge and a ticket nobody can hold. The ticket
  belongs with the item subsystem, and
  `BssBadgeWiringTest.theTicketRewardCannotBeGrantedBecauseTicketIsNotAGameObject` runs the throw
  rather than asserting it in a comment.

### What is *not* here yet: the menu, and the two lines that would fill the badge in

- **The badge menu.** The monolith had two — a plugin-side `BadgeMenu` sending
  `MessageChannel.BADGES_MENU_OPEN` and a mod-ui `BadgeMenu` with a `BadgeMenuOpenPayload` — plus a
  command, a keybind and a `Bind`. **No channel is needed and none was added**: the frozen
  `BssChannel.BADGES_MENU_OPEN` is already `bss:badges-menu-o`, the monolith's exact string. What a
  menu slice needs is `BssBadgeDefinition.getTextureDisplay()`, `getProgressKey()`,
  `getRequirementValues().get(rank.ordinal())` and `getBuffs().get(rank.buffIndex())` — which is the
  constants `BadgeData` carried — and a payload type. Its own `BadgeData` is a DTO of that data with
  three i18n formatters; this port's counterpart is a few accessor calls, so a menu slice can build
  its payload from the definition and the player's entry.
- **The nine producers.** Only the two bridge lines above exist, and one of them needs a field
  identity first.
- **`MONOLITH` duplicated from the two `BadgeData` classes.** Which of the pair is live is written up
  on `BssBadgeData`; the short version is that the plugin's is the persisted entity (this port's
  `BssBadgeData`) and the constants' is the menu payload, which is not being built.

## `simulator.stat` is two files, and only one of them is hand-written

`stat.yml` and `stat-monolith.yml` both contribute to the same `simulator.stat.stats` array. They
merge because the platform concatenates arrays across files (`JsonMerger.deepMerge` case 2) in sorted
source order (`ConfigurationService.sortedResources`), so the catalogue is one set of 56 names however
many files it is spelled across. The split is by provenance, not by convenience:

- **`stat.yml`** — hand-written, and the authority on the 40 names it declares. Its header documents
  where each value came from and which nine `maxValue`s are the monolith's caps.
- **`stat-monolith.yml`** — generated by `tools/migrate-configs/migrate_configs.py`, and holds the
  **16** monolith `StatName`s `stat.yml` did not declare. The monolith's `stats.yml` carried 48 names;
  all 48 are now declared, so a quest, booster or aura in any later wave can grant one by name without
  it being dropped silently.

The generated file's *names and numbers* are the monolith's, verbatim. Its `type:` discriminators are
this platform's and are **not** mechanical — the monolith's `percentage` and `countable` become
`percent` and `flat`, its third type `progressive` does not bind at all because
`StatDefinitionMixin` hardcodes `@JsonSubTypes` without it, and six names are overridden because their
monolith type describes the wrong quantity. Its `displayName`, `description` and `textureDisplay` are
**invented**: the monolith's `stats.yml` had no display metadata whatsoever, so those strings are the
least trustworthy thing in either file and the first thing a text pass should review.

Regenerate with `python3 tools/migrate-configs/migrate_configs.py`, or verify with `--check`; the
migration is additive, so a second run is a no-op. See `tools/migrate-configs/README.md`.

## `simulator.event` is a placeholder, and binding it took a subtype

`event.yml` used to be the one prefix **no YAML could fix**, and it is worth keeping the reason,
because the same shape will bite any future game that ships no events. `EventProperties` is abstract
and carries `@JsonTypeInfo(use = NAME, property = "type")` with an empty `@JsonSubTypes`, so the
platform delegates event subtype registration to each game. `AlienSimulatorPlugin` registers four of
them on its `ObjectMapper` (`EggRescueProperties`, `GalacticBossProperties`,
`MeteorShowerProperties`, `StarExpeditionProperties`); Beeswarm registered none, so every entry in
`simulator.event.events` failed to bind with:

```
Could not resolve type id '...' as a subtype of `dev.matswuuu.simulator.event.config.EventProperties`:
known type ids = []
```

`EventConfig.events` is `@NotEmpty`, so leaving the list empty did not help either — that satisfies
the shape and not the contract. **Task 15** took the second of the two options and left
`simulator-core` alone: `PlaceholderEventProperties`, an empty `EventProperties` subclass (the same
shape as alien's `EggRescueProperties`), registered from `BeeSwarmSimulatorPlugin.init()` via
`ObjectMapperModule.configure(builder -> builder.registerSubtypes(...))`, with the one matching
entry in `event.yml`. `ConfigResourcesTest.KNOWN_GAP` is now **empty**, and should stay empty —
a prefix reappearing there is a boot failure, not a documentation debt.

Two things about the entry that are not obvious from the shape:

- **Registering a subtype is not sufficient on its own.** `EventProperties.titleItemStack` is
  `@NotNull`, so without that key the load fails a *second* time, on validation instead of on the
  type id. `ItemStackProperties` needs no `type:` of its own — its `@JsonTypeInfo` sets
  `defaultImpl = ItemStackProperties.class` — and `material` must be a 1.12 enum name
  (`GOLD_NUGGET`; `HONEY_BOTTLE` does not exist — see `booster.yml`, which is the other file that
  declares one, and which says why its twelve booster icons are invented).
- **`time` must be quoted.** It is a `Set<@NotNull LocalTime>`, so the values are ISO-8601 local
  times and have to reach Jackson as strings. YAML 1.1 reads a bare `00:00` as a sexagesimal
  integer, so `'00:00'` is quoted.

**The placeholder is not an event, but it is not inert either.** It adds no fields, so it carries no
behaviour: no arena, no world, no reward, no handler, and nothing spawns. What it is *not* is
unread — the platform's `SimulatorModule.registerBeans()` builds an `EventService` from
`configModule.getEventConfig()`, and that service reads the list. Two paths would surface it to
players, and neither is declared in `configs/`: `EventService.updateTexts()` runs every 20 ticks and,
while no event is active, renders `getNextEvent()` — which resolves to this entry, since its only
time is `00:00` — into every world text whose object carries the `event-text` metadata flag; and
`EventMenu` lists every `getEventIds()` entry, but only opens for a player standing in a world zone
tagged `event-portal`. **Both tags are map-level, not config-level** — `BaseWorld.getZone` comes from
`dev.matswuuu.world:world`, and the flag is a property of the placed world-text object — so nothing in
this repo can prove they are absent from a shipped map. Treat "invisible" as a property of the current
maps, not as a guarantee the config makes; a `texts:` entry like the `placeholder-text-0` in
`visual.yml` is *not* flagged unless its map object is. The remaining path needs no map at all: an
`EventStartPayload` with `eventId: placeholder` from the tower would resolve this entry and actually
start it, so keep the id one the tower will never send.

The name says `placeholder` because that is what it is, and a production config reading
`type: placeholder` is more useful than one that reads like a real event.

**Neither of the monolith's two in-game "events" belongs here, and this paragraph used to say the
opposite.** It read "the monolith's real events are in-game (celebration/easter, challenge/ant) and
belong to **Wave 3**: add the real subtype beside this one then, and delete this class and its
entry." That was wrong before either subsystem was ported, and it is now wrong in a way a reader can
act on — `celebration/easter` and `challenge/ant` are both **ported**, and neither is an
`EventProperties`:

- **`challenge/ant`** became `AntChallengeService`, a self-contained twenty-second round game with its
  own arena, its own `AntChallengeService.TASK_NAME` sweep and its own client payloads. It has no
  `EventProperties` subtype and never will: it is not scheduled by `EventService` and `getNextEvent()`
  cannot resolve it. Porting it did not and could not touch this file.
- **`celebration/easter`** became `CelebrationService` plus `CelebrationEasterManager` — a
  server-wide seasonal hunt that stands Wada rabbit NPCs at map points and pays a certain egg to
  whoever finds them all. It has **no arena, no world, no min/max players, no time window and no
  duration**, so four of this entry's seven required keys have nothing to carry, and
  `EventStartPayload`-ing it would mean inventing all of them.

So the placeholder entry stays, and the class stays with it. What Wave 3 would actually have to bring
is an `EventProperties` subtype for a **tower-scheduled arena event**, and the first thing that would
have to be built is the arena — which is why `simulation.minPlayers`/`maxPlayers` are 1 here and
`minDuration`/`maxDuration` are absent. **Delete this paragraph's old claim, not this entry**, and
delete the class and the entry together when a real tower event exists.

### What is proven, and what is not

**Proven:** `ConfigurationService.reload()` succeeds for **all 54 prefixes it can bind**. It is no
longer throwing on anything — `ConfigResourcesTest.everyRegisteredConfigPrefixValidates` asserts
that the set of failing prefixes is exactly `{}`, so 55 of the 59 registered prefixes bind and 4
are skipped for environment reasons (`UNRESOLVABLE_ON_TEST_CLASSPATH`: `core.realm`,
`simulator.database.mongo`, `simulator.donate`, `simulator.leaderboard`, none of which is a config
defect). Before Task 15 that call was false for `simulator.event`, and since
`BaseConfigModule.init()` ends in `reload()` and `BeeSwarmSimulatorPlugin.init()` registers the
config module eagerly, the throw landed **before Mongo, before Wada and before the composition
root** — the plugin could not enable. `simulator.beeswarm.field` was added to the binding set by
Task 9; `FieldConfigTest` additionally feeds the shipped `field.yml` to a real `FieldService`, so
"it binds" and "the game can use it" are both covered. `simulator.beeswarm.item.shopItem.tool` was
added by Task 17, `...armor` by Task 18 and `...amulet` by Task 19 — the three Wave 2 item prefixes
— and `BssItemDefinitionTest`, `BssArmorDefinitionTest` and `BssAmuletDefinitionTest` go further:
they bind the shipped `item.yml`, `armor.yml` and `amulet.yml` into a real `GameObjectService` and
create all 20 tools, all 34 armour pieces and all 17 amulets through the real factories, so "it
binds", "the values are the monolith's" and "a created item carries usable stats" are all covered.
The amulet's is the one caveat: an amulet's buffs are *rolled*, so what its definition test creates
is an amulet with the right name, kind, slot and level and no buffs yet — see its section.
`simulator.beeswarm.badge` was added by Task 24, and `BssBadgeWiringTest` binds the shipped
`badge.yml` and asserts all 23 entries and all 322 of their numbers against a transcription of the
monolith's file, so this prefix is covered by value and not only by "it binds".

**Not proven:** that the server boots. No boot from this host reaches config binding at all, for two
reasons that have nothing to do with config — the composition root's three `getPlayer*` methods
throw from `SimulatorModule.preInit()` and `postInit()`, and CoreAPI blocks indefinitely in
`ISocketClient.waitForHandshake()` on a host that cannot reach `tower.c7x.dev:8587`. The remaining
blockers still mask each other: a boot that died in `reload()` would have looked identical to one
that died earlier.

Do not upgrade the wording above to "the server boots" until a boot has actually got past both
blockers.

## `simulator.beeswarm.field` — all 16 fields, verbatim; the shape is invented

`field.yml` is the only config file Task 9 added, and it is the first game prefix in the table.

**The monolith's `beeswarm/world/field.yml` declares 16 fields. All 16 shipped**, in the
monolith's own declaration order — `sunflower`, `dandelion`, `mushroom`, `blueflower`, `clover`,
`strawberry`, `spider`, `bamboo`, `pineapple`, `stump`, `cactus`, `pumpkin`, `pinetree`, `rose`,
`ant`, `mountain`. Every `beesRequired` gate, every stage cap, every `fieldColor` and every raw
colour weight is copied exactly (`WHITE: 68, RED: 17, BLUE: 15` and so on, a zero meaning "never
draws"). `migrate_configs.py --check`'s `check_fields` asserts that equality for all sixteen **by
name**, so a divergence is a build failure rather than a silent rebalance.

Task 9 shipped four of them and deferred the other twelve. The deferral was never a port problem —
the values were in the monolith the whole time — and Task 43 closed it.

The gap that deferral created is now closed, and it was a live one:

- **Four fields have `fieldColor: BLUE`** — `blueflower` (gate 0), `bamboo` (5), `stump` (10),
  `pinetree` (15) — the monolith's four, verbatim. While none of them shipped,
  `BoosterStructureService` asked `FieldService.getRandomField(FieldColor.BLUE, …)` and got
  `null`: `StructureService.Outcome.NO_FIELD`, no container started, and a player pressing
  `booster-blue` was told nothing. It now has candidates at every bee count from 0 up.
  `FieldColor.BLUE` was carried in the enum all along and exercised by no config.

A zero colour weight — which means "never draws", and which the monolith used to exclude a colour
from a field that is thematically about another one — *is* exercised **nine times across eight of the
sixteen fields**, verbatim: `mushroom`, `strawberry` and `rose` ship `BLUE: 0`; `blueflower`,
`bamboo` and `pinetree` ship `RED: 0`; `spider` ships **both** `RED: 0` and `BLUE: 0`, which is why
the count of weights is nine and the count of fields is eight; and `mountain` ships `WHITE: 0`.
`mountain` is the only `WHITE: 0` in the monolith, and it is also the only field whose three weights
do not all describe a flower colour the field is about. `FieldConfigTest` pins all nine as a list of
`field:COLOUR` pairs, so the count and the field count are two separate claims rather than one.

Only `WHITE`, `RED` and `BLUE` may key this map. The monolith typed it
`Map<Field.FlowerColor, Double>` with a three-value enum, and this platform's key type is the wider
`PollenColor` — which also has `BOMB`, `BEE`, `TOOL`, `FLAME` and `BUBBLE`, pollen *stat* families
rather than flower colours. `FieldService` refuses a field that uses one, by name, at construction.
Nothing shipped uses a fourth colour, so this binds unchanged.

The weights are **raw weights, not percentages**, and are not renormalised: `dandelion` sums to 91
and `ant` to 82.

**`mid`, `radius`, `height` and `world` are placeholders and are not the monolith's values.** The
monolith read each field's shape out of the Wada world-objects registry —
`gameWorldService.getUniqueBoundingBox(field.getName())` — and neither that nor the `sprukkit`
`CylinderBB` it returned exists on this platform. Every entry uses `world: apiary`, `mid.y: 64`,
`radius 8` and `height 0`, so a field is one flower layer rather than a whole map, and they have
to be replaced with the real apiary layout before a player can walk onto a field. `FieldArea`
reproduces the monolith's expansion arithmetic, including its three-dimensional radius test, so
only the numbers are wrong; changing them changes nothing else.

The four coordinates Task 9 chose are unchanged — `(0, 0)`, `(20, 0)`, `(-20, 0)` and `(0, 40)`
for `sunflower`, `dandelion`, `strawberry` and `ant` — and the twelve added take the next free cell
of a 20-step grid walked in row-major order from `(-40, -40)`, skipping those four. A radius-8
cylinder is 16 across, so a 20-step grid leaves no two fields sharing a block. That walk is the
only invented ordering in the file, and it is written out in `field.yml`'s own header so it can be
replaced wholesale.

Two *per-entry* keys were dropped rather than migrated, both because the systems behind them are
later waves: `itemDrop` (the reward and item system — the monolith's per-field drop table over
treat, sunflower-seed, pineapple, blueberry, strawberry, slime, ticket, neon-berry and ant-pass,
including `neon-berry`'s `min 1 / max 5` range, the only entry that is not 1..1) and
`localizedName` (this project has no i18n layer — user-facing strings are hardcoded literals).
Note that those are keys, not fields — the distinction matters, because the paragraphs above are
about which *entries* shipped. `FieldDefinition` declares no field for either, so restoring them
is a Java change rather than a config one.

## `simulator.beeswarm.item.shopItem.tool` — all 20 tools, values verbatim; the shape is not

`item.yml` is the first Wave 2 file to ship values, and the second game prefix.
`item/equipable/tool/tool.yml` had **20** tools — not the 92 the scoping report claimed; 92 is the
number of lines the buffs occupy across the file. All 20 shipped, and every name, `pattern` and
**stat value** is the monolith's, checked mechanically against `e08774ee` before the file was
written. Four things about the shape are not the monolith's:

| monolith | here | why |
|---|---|---|
| `item.shopItem.tool.list` | `simulator.beeswarm.item.shopItem.tool.tools` | The monolith's `ItemConfiguration` walked the merged tree until it hit the first `list` array, so the key was structural rather than a name. This platform binds a bean at a prefix, and a field called `list` says nothing about what it holds. |
| `type: tool` on every entry | dropped | Every entry said it and the prefix already says it. `ToolDefinition` is concrete, so there is no type discriminator to resolve — this is the whole of what replaced the monolith's 56-line `ItemMixin`. |
| `buffs: {NAME: {…}}` | `stats: [{…}]` | A list, because the map key duplicated the stat's own `name` in all 20 entries — all 72 of them. `Stat.canMerge` compares `Stat.name`, so one copy of the string is enough. |
| `type: countable` | `type: flat` | The monolith's `countable` is this platform's `flat` (`percentage` → `percent`). Its third type, `progressive`, does not bind from YAML at all: `StatDefinitionMixin` hardcodes `@JsonSubTypes` without it. |

**The prefix is the reserved one, not a shorter one.** `simulator.beeswarm.item` is already
reserved for the monolith's `beeswarm.item.limit` caps, and binding a bean at the *parent* of a
path another bean binds would have the two overwrite each other's subtree on every reload. The cost
is a `...tool.tools` key, which is honest about what the file holds. The four `armor/*` files
collided on one prefix (`...armor.bag`) — **Task 18 resolved that, and the collision was the
monolith's own bug rather than the tool's reservation**; see the next section.

## `simulator.beeswarm.item.shopItem.armor` — all 34 pieces, and a four-file collision resolved

`armor.yml` is the second Wave 2 file to ship values, and the third game prefix.
`item/equipable/armor/` held **four** files — `hat.yml` (9 pieces), `bag.yml` (13), `belt.yml` (6)
and `boots.yml` (6) — and all 34 shipped, with every name, slot and all **154** buff values the
monolith's, checked mechanically against `e08774ee` before the file was written.

### The collision was a monolith bug, and the tool inherited it faithfully

**All four files declared the same key path.** Every one of them opens
`item.shopItem.armor.bag.list`, not just `bag.yml`:

```
item.shopItem.armor.bag.list
```

Four files, one path. The merged tree keeps whichever bound last, so **three of the four armour
families were unreachable in the monolith** — a belt could not be obtained from `belt.yml` at all.
The migration tool was not wrong to map all four to `simulator.beeswarm.item.shopItem.armor.bag`;
it reads key paths rather than file names, and faithfully carried a bug forward, which is what
`classify()` is for. Task 18 gives the family one prefix with no `bag` segment in it and resolves
the four into a per-entry `slot:`.

### One prefix and a `slot:`, rather than four prefixes

The tool's slot is a constant because a tool **is** the tool slot: `BssTool` has exactly one value,
so the value is a property of the type and putting it in YAML would have been 20 chances to get it
wrong. Armour is the opposite shape — the monolith's `ArmorItem` was an empty `EquipableItem`
subclass, one class for all 34 pieces across four slots, discriminated by nothing but its `part`.
So "which slot" is a property of the **entry**, and it is data here.

That leaves two honest arrangements, and this is why not four prefixes:

| arrangement | what it buys | what it costs |
|---|---|---|
| **one prefix + `slot:`** (chosen) | the slot sits next to the piece it describes, in one reviewable list | nothing, because `slot` is *typed* |
| four prefixes (`...armor.hat`, `.bag`, `.belt`, `.boots`) | `slot` cannot be *wrong* | the slot moves into the file layout, which no Java code can see: four `ConfigSupplier`s (the platform binds one class per prefix) plus an aggregating `GameObjectConfig` to join them, because `GameObjectService.registerConfig` takes a single `ConfigSupplier`. And a mask is still one class, so nothing at the type level stops a hat from being filed as a boot. |

The guarantee four prefixes would have bought is the one the typed field gets for free, and gets
**better**: `slot` is an `EquipmentSlot`, so Jackson resolves `HAT` to the constant and
`slot: HEAD` — or `slot: hat` — is a **binding failure at `reload()`**, which throws before Mongo,
before Wada and before the composition root. The server does not start. A per-entry `String` would
have been the weak version of this; an enum is not. The one hole typing leaves open is
`slot: TOOL`, a legal constant on an illegal piece, and `BssArmorConfig.getDefinitions()` closes it
by name at registration.

Making the slot a constant instead would need four types — `BssHat`, `BssBag`, `BssBelt`,
`BssBoots` — which is worse than either of the above: `GameObject.REGISTRY` is keyed by a type
string, so four classes means four strings, and nothing in the config could choose between them
because `ArmorDefinition` is concrete and the prefix already says `armor`.

### Fourteen buffs are `flat` where the monolith said `percentage`, and one changed meaning

This is slice 1's sharpest edge, in thirteen more names. `Stat.canMerge` compares `getClass()` and
returns false for a mismatch, so a `PercentStat` granted for a stat `simulator.stat` declares
`flat` is **silently dropped** — no exception, no log, just a buff that does nothing, forever. The
file would have bound, validated, and granted nothing. The authority is `simulator.stat`, never the
monolith's own `type:` — the monolith declared 29 of its 48 stats `percentage` and 11 `progressive`,
including `POLLEN`, `GOO` and every `*_POLLEN`, all of which this platform's catalogue describes as
amounts.

| stat names | monolith | here | entries |
|---|---|---|---|
| `POLLEN`, `BEE_POLLEN`, `GOO`, `BEE_ATTACK`, `WHITE_POLLEN`, `RED_POLLEN`, `BLUE_POLLEN`, `BOMB_POLLEN`, `FLAME_POLLEN`, `BUBBLE_POLLEN`, `WHITE_FIELD_CAPACITY`, `RED_FIELD_CAPACITY`, `BLUE_FIELD_CAPACITY` | `percentage` | **`flat`** | 58 |
| `CAPACITY` | `countable` | **`flat`** | 19 |
| `DEFENSE` | `progressive` | **`percent`** | 15 |
| `BEE_ABILITY_RATE`, `CAPACITY_MULTIPLIER`, `CONVERT_RATE`, `GOO_CONVERSION`, `LOOT_LUCK`, `INSTANT_CONVERSION`, `INSTANT_RED_CONVERSION`, `INSTANT_BLUE_CONVERSION`, `INSTANT_FLAME_CONVERSION`, `INSTANT_BUBBLE_CONVERSION` | `percentage` | `percent` | 62 |

58 + 19 + 15 + 62 = 154, which is every buff in the file.

`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` covers this prefix, and
`BssArmorDefinitionTest` asserts the same invariant by value, so a prefix that forgets to be listed
is still caught.

**The numbers are unchanged and still mean the same number, and that is not automatic.** The
monolith composed a buff by summation too: `StatUtil.merge` calls
`playerStat.sum(stat.multipliedValue() * m)`, `Stat.sum` is `value += value`, and every armour
buff's `multiplier` is the default `1` — so a `percentage` buff landed on `base + value`, and so
does `SimulatorPlayer.getStatValue` (`result += providerStat.getValue()`). `CAPACITY` is the
clearest case: a `countable` `200` on a base of `0` is `200` in both. `GOO` is the one worth
double-checking, because its base is not zero — `percentage` `0.75` on a base of `1.4` is `2.15` in
the monolith and `2.15` here. The same operation on the same operands.

**`DEFENSE` is the one number that changed meaning, and it is documented rather than fixed.** The
monolith declared it `progressive`, and its `ProgressiveStat.sum` is a diminishing-returns curve,
`value = 1 * (sum / (1 + 1.3 * sum))`. A full hat (`0.15`) plus full boots (`0.05`) therefore
reached `0.20 / (1 + 1.3 * 0.20)` = **0.1587**, not `0.20`. This platform has no curve in
`getStatValue` — it adds — so `0.20` here is `0.20`, and the sum saturates at nothing;
`stat-monolith.yml`'s `maxValue: 0.9` is the only cap left. `progressive` is not an option in this
file either: `StatDefinitionMixin` hardcodes its `@JsonSubTypes` with only `flat` and `percent`, and
`ProgressiveStat` is documented as unreachable from configuration until the platform can resolve
the type. So `DEFENSE` is `percent` because that is what `simulator.stat` declares, and the flat-sum
reading is a deliberate, visible divergence for whoever tunes defence. The alternative — a buff
that binds and grants nothing — is strictly worse.

**And there is one visible cost of the `percentage` → `flat` port, on the stat screen.**
`Stat.getColor` and `Stat.getPrefix` both `Math.floor` the value first, and
`FlatStat.getDisplayValue` floors again, so a flat amount of `0.05` renders as `§aПыльца §70` — a
grey zero, no `+`, no fraction. **116 of the 154 buffs are below 1.0**, so most of this file's stat
lines render grey. A `PercentStat` would have rendered `+5%` and granted *nothing*. It is a
resolution problem for the text/UI pass, not a balance one, and it is called out because the
tools' `*_POLLEN` buffs are 0.35–1.25 and clear the floor — a reader comparing the two files would
otherwise think something had been dropped.

### Every buff is a constant, so none of them is a `StatRangeSet`

All 154 buffs are single scalars: a gummy-mask's `BUBBLE_POLLEN` is `0.25` on every server, every
player, every swing. A `StatRangeSet` is a **roll** — `random()` shuffles its ranges and takes
`count.random()` of them — which is what the monolith's `StatItemModifierDefinition` needed for a
modifier granting a random subset, and what slice 1 rejected for the tool for the same reason.
Expressing a balance constant as a range turns it into a dice roll. `StatRangeSet` belongs to the
modifier slice (`beeswarm/item/modifier/stat-modifier.yml`), not to this one.

### Three armour-only stat names became required

`DEFENSE`, `BEE_ABILITY_RATE` and `LOOT_LUCK` were declared in `simulator.stat` before this slice
(all three in the generated `stat-monolith.yml`, from the monolith's own 48 `StatName`s) but were
not in `BeeStatNames.allRequired()`. Deleting one from a hand-edited file would have left a green
build and a server throwing `Stat 'DEFENSE' is not registered` from `getStatValue` on whichever
player first put on a mask. All three are now required, and the Python copy in
`tools/migrate-configs/migrate_configs.py` was moved with them. The other 22 names armour grants
were already required — 9 are among the 16 original constants (`POLLEN`, `BEE_POLLEN`, `GOO`,
`GOO_CONVERSION`, `CONVERT_RATE`, `INSTANT_CONVERSION`, `CAPACITY`, `CAPACITY_MULTIPLIER`,
`BEE_ATTACK`) and the other 13 are composed by
`BeeStatNames.pollen/instantConversion/fieldCapacity`.

### What is *not* here yet

Armour is reachable — `BssEquipment.equip`/`unequip`, persisted through its own
`BssArmorDocument`, and its buffs reach `getStatValue` through the **same single** `StatProvider`
the tool uses, because `BeeSwarmPlayerInventory.getEquippedStats()` walks the slots and does not
know or care what kind of item is in each. But **nothing in production calls it**, exactly as for
the tool: the monolith's only callers were `ChangeEquipmentPayloadListener` on
`bss:change-equipment` and a starter-kit listener, and both are later slices. No shop entry, no
admin command, no starter kit, and no armour-set bonus — the monolith had none of those as config
either. `DEFENSE` is read by nothing yet (`stat-monolith.yml` declares it, this file grants it, and
no damage path multiplies by it), and neither is `LOOT_LUCK` or `BEE_ABILITY_RATE`.

## `simulator.beeswarm.item.shopItem.amulet` — all 17 amulets, a five-file collision resolved,
and the one item whose buffs are rolled rather than configured

`amulet.yml` is the third Wave 2 file to ship values, and the fourth game prefix.
`beeswarm/amulet/` held **five** catalogue files — `ant.yml` (5), `shell.yml` (5), `star.yml` (5),
`moon.yml` (1) and `king-beetle.yml` (1) — and all 17 shipped, with every name, kind and all **123**
buff ranges and `min`/`max` pairs the monolith's, checked mechanically against `e08774ee` before the
file was written.

### The collision was a monolith bug again, five files wide

**All five files declared the same key path.** Every one of them opens `beeswarm.amulet.amulets`,
not just one:

```
beeswarm.amulet.amulets
```

Five files, one path. The merged tree keeps whichever bound last, so **four of the five amulet
families were unreachable in the monolith** — a star amulet could not be obtained from `star.yml`
at all. This is the armour slice's bug exactly, at `beeswarm/amulet/amulets` rather than
`item.shopItem.armor.bag.list`, and the migration tool reported it before the fix was written:
"`beeswarm.amulet.amulets` holds 17 amulet entries across 5 files, so the file tree understates it".
Task 19 gives the family one prefix holding all seventeen.

### Why `simulator.beeswarm.item.shopItem.amulet` and not the reserved `simulator.beeswarm.amulet`

The migration tool reserved `simulator.beeswarm.amulet` for this content, and the two disagree on
one point: the **sixth** file. `beeswarm/amulet/amulet.yml` is a different thing on the same key —
`upgrade-level-period`, `upgrade-price-multiplier` and the `changeReward` price list — so that
prefix now names both a 17-entry item catalogue and an upgrade economy. One prefix would mean
either the economy's keys sitting in a class with no field for them, or this catalogue taking the
parent of a subsystem that has its own file.

`...item.shopItem.amulet` says what this is (the third `shopItem` family, beside `tool` and
`armor`), leaves `simulator.beeswarm.amulet` free for the economy it was really reserved for, and
puts all three catalogues under one tree the config gate already walks. The generated table below
still marks `beeswarm/amulet/amulet.yml` as **`deferred`** — that one file is the upgrade economy
and nothing here reads it.

### Six `EquipmentKey` amulet constants became one `EquipmentSlot` constant and a `kind`

The monolith declared `ANT_AMULET SHELL_AMULET MOON_AMULET KING_BEETLE_AMULET VICIOUS_AMULET
STAR_AMULET` — six slots, so a player could wear six amulets at once and `AmuletMap` keyed the worn
ones by `EquipmentKey`. **Each of the six carried the inventory slot id `337`, the same id as
`SPRINKLER`.** A player wears one amulet *and* places one sprinkler, so seven slots sharing one id
is a defect, not a redundancy: the second one placed displaces the first.

`EquipmentSlot` carries **no id at all**, so the collision cannot exist here — `AMULET` and a
future `SPRINKLER` are two constants and therefore two entries of the equipment map, whatever the
client draws them in. What is left of the six constants is the part that is a property of the
thing rather than of the place it goes, and that is `AmuletKind`: five constants, `ANT SHELL MOON
KING_BEETLE STAR`. **`VICIOUS_AMULET` is not ported** — no `beeswarm/amulet/vicious.yml` exists and
none of the seventeen entries names that key, so a constant would be a value nothing can name.

The cost of six becoming one is real and is not hidden: a player wearing an ant amulet and a star
amulet at the same time is a behaviour the monolith had and this does not. Swapping amulets is
still an equip (`BssEquipment.equip` replaces the slot), which is what the monolith's
`ChangeAmuletsPayload` did anyway.

### This is the one definition in the family whose buffs are **ranges**

`ToolDefinition.stats` and `ArmorDefinition.stats` are fixed `List<Stat>`s, and both javadocs argue
at length that a `StatRangeSet` is the wrong shape for them: a balance constant must not become a
dice roll. **That argument does not transfer, and the difference is why the amulet is a third type.**
A tool's `TOOL_SPEED` is 800 on every server, every player, every swing; an amulet's `WHITE_POLLEN`
is drawn from `-0.1 … 0.3` once, when the amulet is created, and never again.

So the **config** holds ranges (`AmuletBuff.range`, a platform `StatRange`), and the **instance**
holds the rolled values (`BssAmulet.originalStats`, persisted by `BssAmuletDocument`). That is why
`AmuletItemFactory.normalize` re-applies everything *except* the stats, why its idempotence has a
different argument from its siblings', and why an amulet's document is the only one in the family
that persists stats at all.

### The buff types: **ten `flat`, four `percent`, five unchanged**

The monolith's amulet buff had **no type at all**. `AmuletDefinition.Buff` was `name`, `min`, `max`
and `probability`; `AmuletService.generate` built the stat through `statService.getStat(name, value)`,
so the type came from the *player's stat registry* rather than from the buff. "The monolith's type"
for each of these is therefore whatever its own `stats.yml` said, and 14 of the 19 differ from ours.

| stat names | monolith | here | why |
|---|---|---|---|
| `POLLEN`, `WHITE_POLLEN`, `RED_POLLEN`, `BLUE_POLLEN`, `BEE_POLLEN`, `BEE_ATTACK`, `GOO`, `TOOL_POLLEN`, `BOND_TREATS`, `HONEY_PER_POLLEN` | `percentage` | **`flat`** | `stat.yml` calls each of them an amount (`defaultValue` 1.0 or 1.4). Carried over as `percent` they would have bound, validated and granted **nothing** — `Stat.canMerge` compares `getClass()`, and `PercentStatRange.supports()` requires `stat.getClass() == PercentStat.class`. `HONEY_PER_POLLEN` is the one an eyeball misses: it reads like a rate and is an amount. |
| `DEFENSE`, `GOO_CONVERSION`, `INSTANT_CONVERSION`, `CRITICAL_CHANCE` | `progressive` | **`percent`** | `progressive` **does not bind from YAML at all** — `StatDefinitionMixin` and `StatRangeMixin` hardcode their `@JsonSubTypes` with only `flat` and `percent` — so these four could not have been carried over under any type. `DEFENSE` is the armour slice's documented case; the other three are new. |
| `CONVERT_RATE`, `CRITICAL_POWER`, `MOVE_SPEED`, `CAPACITY_MULTIPLIER`, `BEE_ABILITY_RATE` | `percentage` | `percent` | already correct |

10 + 4 + 5 = 19, which is every distinct name the seventeen entries roll, across 123 range entries.

**The four `progressive` retypes are a visible balance divergence, and it is documented rather than
fixed.** The monolith's `ProgressiveStat.sum` is a diminishing-returns curve,
`value = sum / (1 + 1.3 * sum)`, so two rolled `0.05` `CRITICAL_CHANCE` buffs reach
`0.1 / (1 + 0.13)` = **0.0885**. This platform has no curve in `getStatValue` — it adds, through
`Stat.merge` — so the same two buffs are **0.10**. `BssAmuletDefinitionTest` pins both numbers.
The alternative is a buff that binds and grants nothing, which is strictly worse.

**And the grey-zero cost the armour slice already documents applies here too.** `Stat.getColor`
and `Stat.getPrefix` both `Math.floor` first and `FlatStat.getDisplayValue` floors again, so every
range in this file whose upper bound is below 1.0 — most of them — renders a grey `§70` with no
`+`. It is a stat-screen resolution problem for the text/UI pass, not a balance one.

### `probability` and `buffsAmount` are bound and validated, and not yet consumed

Eleven of the 123 entries carry `probability: 1`, and all eleven say `1`: `CONVERT_RATE` on six
amulets and `CAPACITY_MULTIPLIER` on the five stars. In the monolith those two are *always* rolled,
independently of how many ranges the roll takes — that is the whole mechanism by which an ant amulet
always has a `CONVERT_RATE`. Eleven entries declare `buffsAmount`, and the other six (all five ant
and the moon amulet) rely on the monolith's default, `ceil(buffs.size() / 2)`;
`AmuletDefinition.getBuffsAmount()` is that line, verbatim.

`BssAmuletConfig.getDefinitions()` closes the two holes nothing else can see: a buff range with no
`name` (which would build a stat nobody can read) or no `value` (`StatRange.value` has **no field
initialiser**, so a range with no `value:` block binds to `null` and `DoubleRange.random()` throws on
the first drop), and a `buffsAmount` outside `1 … buffs.size()` (the roll takes `subList(0, count)`,
so an over-large count is an `IndexOutOfBoundsException` at generation time). Note that
`buffsAmount: 0` is **not** the bad case — it is the monolith's "absent".

### One amulet-only stat name became required

`BOND_TREATS` was declared in `simulator.stat` before this slice — in the generated
`stat-monolith.yml`, `type: flat`, an amount of treats per bond — but was not in
`BeeStatNames.allRequired()`. Deleting it from a hand-edited file would have left a green build and
a server throwing `Stat 'BOND_TREATS' is not registered` from `getStatValue` on whichever player
first wore a moon amulet. It is now required, and the Python copy in
`tools/migrate-configs/migrate_configs.py` moved with it.

`TOOL_POLLEN`, the shell amulet's other new buff, is **deliberately not a constant**: `PollenColor`
has a `TOOL` colour, so `allRequired()` already composed it as `pollen(PollenColor.TOOL)` and
required it. A constant would be a second source for a name the composition already owns, which is
how `BEE_POLLEN` came to sit in both lists. The other seventeen names were already required.

### What is *not* here yet

**The roll.** This file describes the ranges an amulet's buffs are rolled *from*; nothing rolls
them. The monolith's `DefaultAmuletStatHandler` shuffles, takes `buffsAmount`, adds every buff whose
`probability` passes, then draws each value inside its range and clamps the negatives — and it also
holds `negativeCount`, which limits how many negatives a replacement amulet may roll when the
player already wears one of that kind. All of that needs a `Random` and the player's currently
equipped amulet, so it belongs with the stardust wave.
`AmuletItemFactory.create` therefore produces an amulet with no buffs yet, which is the monolith's
`new Amulet()` before `AmuletService.generate` fills it in.

**The upgrade economy.** `upgrade-level-period`, `upgrade-price-multiplier` and `changeReward` are
in `beeswarm/amulet/amulet.yml` and stay `deferred`.

**`Amulet.STAT_MULTIPLIER` is ported; the upgrade that raises `level` is not.** `BssAmulet.rescale()`
multiplies every rolled buff by `max(1, 1.01^(level-1))` and is idempotent, and
`BssAmuletDocument` persists the *unmultiplied* roll plus the level so `setLevel` is reversible —
which is the monolith's `originalStats` shape. Nothing in production calls `setLevel` yet.

**The stash.** The monolith held up to 50 amulets per player (`AmuletMap.MAX_SIZE`), one per kind
worn. `BeeSwarmPlayerDocument.equipment` is a `Map<EquipmentSlot, String>` and resolves through
`SimulatorPlayerInventory.getItem(String name)`, so with **two amulets of the same definition** in
one inventory the slot resolves to whichever the multimap yields first — silently, with the wrong
level's buffs if the two differ. This slice ships the half that fixes it (a per-instance `UUID`,
persisted, addressable through `getItem(UUID)`) and not the map entry that would carry it, because
changing a persisted `Map<EquipmentSlot, String>` is a data migration and belongs with the stash and
upgrade wave. `BssAmuletWiringTest.twoAmuletsOfOneDefinitionMakeTheSlotAmbiguousAndThatIsTheKnownLimit`
pins the current behaviour so nobody discovers it in production.

**Nothing in production calls `equip` for an amulet either**, exactly as for the tool and the armour:
the monolith's callers were `ChangeAmuletsPayloadListener` on `bss:change-amulets`, a stardust
listener, and the shops — all later slices. `BOND_TREATS` is read by nothing yet.

### The twelve `*_POLLEN` buffs are `flat` here, and that is a real translation

This is the one place a number kept its value and its *meaning* was translated, so it is worth
being precise. The monolith declared `WHITE_POLLEN`, `RED_POLLEN` and `BLUE_POLLEN` as
`percentage` buffs on eight of its twenty tools (12 entries: `0.35`, `0.8` and `1.2`). This
platform's `stat.yml` declares all three **`type: flat`**, `defaultValue: 1.0`, described as "how
much one swing gives".

Had those twelve been carried over as `percent`, the file would have bound, validated, and granted
**nothing**: `Stat.canMerge` compares `getClass()` and returns false for a mismatch, so
`getStatValue` skips the bonus with no exception, no log and no warning. That is the single
sharpest edge in the whole migration, and it is now covered from both sides —
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` includes this prefix, and
`BssItemDefinitionTest` asserts the same invariant by value so it survives a prefix that forgets to
be listed.

The numbers are unchanged and they land on the same value. The monolith stored a `PercentageStat`
with a `multiplier` and read `value * multiplier`, so `0.8` meant "+80% of 1.0" = 1.8. This
platform *sums* provider stats rather than compounding them (`SimulatorPlayer.getStatValue` adds
every `canMerge` match), so `+0.8` on a base of `1.0` reaches 1.8 by the only operation the platform
has. The two agree exactly while the base is 1.0, which is what `stat.yml` declares; they would
diverge the moment `*_POLLEN`'s base became something else, and at that point these want to be
`percent` — and `stat.yml` with them.

**Three stat names became required.** `TOOL_SPEED`, `PATCHES_COLLECT` and `POLLEN_COLLECT` were
declared in `simulator.stat` before this slice (`POLLEN_COLLECT` in the hand-written `stat.yml`, the
other two in the generated `stat-monolith.yml`) but were not in
`BeeStatNames.allRequired()`, so deleting them from a hand-edited `stat.yml` would have left a
green build and a server throwing `Stat 'TOOL_SPEED' is not registered` on whichever player first
swung a net. All three are now required, and the Python copy in
`tools/migrate-configs/migrate_configs.py` was moved with them.

### What is *not* here yet

The tool is reachable — `BssEquipment.equip`/`unequip`, persisted, and its buffs reach
`getStatValue` — but **nothing in production calls it**. The monolith's only callers were
`ChangeEquipmentPayloadListener` on `bss:change-equipment` and a starter-kit listener, and both are
later slices. There is also no shop entry, no admin command and no dig handler: `TOOL_SPEED` is
pinned by value in `BssItemDefinitionTest` because `ToolManager` read it as the swing cooldown, but
nothing reads it yet on this platform.

## `simulator.booster` — all 12 purchased boosters, and the one prefix with no ported code behind it

`booster.yml` holds the monolith's twelve `donate-booster` entries from
`e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/item/booster.yml`, verbatim by name,
`range:`, `buff:`, `duration:` and `value:`. It is the only prefix in the project that had to be
filled in without a single line of Java being written, and the reason is worth recording.

### simulator-core already owns the whole booster system

`StatBoosterItem`, `StatBoosterItemDefinition`, `BoosterItemConfig`, `BoosterItemFactory`,
`StatBoosterItemDocument`, `UseBoosterItemHandler`, `BoosterService` with `GlobalStatBoosterHandler`
and `LocalStatBoosterHandler`, `BoosterCommand`, `BoosterThxCommand`, `BoosterDonateProcessor` and
the Wada booster GUI all exist. `SimulatorModule` makes every registration the file depends on, and
`SimulatorPlayerInitializer.initializeData` hands each player the two `StatProvider`s through
`registerBoosterProviders` while `destroy` invalidates them. `GameObjectDocument.REGISTRY` holds
`stat-booster → StatBoosterItemDocument` in simulator-core's own static initialiser, so a stored
booster already resolves. `configModule.getBoosterItemConfig()` is `ConfigModule`'s own line, so
`simulator.booster` was a registered prefix before this slice ran — holding one invented
`honey-boost` entry.

So `BeeSwarmSimulatorModule.registerBeans()` registers **no** booster, and
`BssBoosterWiringTest.theCompositionRootRegistersNoBoosterBecauseThePlatformDoes` asserts that
absence. The composition root gained no field for it. What the slice added is the catalogue and the evidence
that it works.

### The values are the monolith's minus 1.0, and that is the whole re-keying

The monolith's `DonateBoosterItem.value` is a **bare multiplier**: `StatBoosterHandler.applyBooster`
called `addMultiplier(value)`, which is `multiplier *= value`, and the stat was read as
`value * multiplier`. This platform has no multiplicative path — `SimulatorPlayer.getStatValue` sums
`baseStat.getValue()` plus every provider stat for which `canMerge` holds, and
`StatBoosterHandler.createBonusStat` puts `booster.getValue()` into that stat. A booster here can
only ever add, so

```
stat.value  ==  monolith value  -  1.0
```

which is exact for the eight boosters on a base of 1.0. For the four on a base of 0.0 —
`LOOT_LUCK` and `INSTANT_CONVERSION` — it is a **visible divergence, and the monolith's own bug**:
`x2.0` on `0.0` is `0.0`, so four of the monolith's twelve boosters multiplied a zero and granted
nothing, silently, forever. The additive rule brings them to life. Carrying `0.0` forward instead
would have preserved a booster named "luck" that grants no luck.

### Three buff names are `flat` here, and the monolith declared no type at all

`DonateBoosterItem` held a bare `buff` string, so the type has to come from `simulator.stat` or the
entry is a no-op: `Stat.canMerge` compares `getClass()` and `getStatValue` skips a provider stat
that does not merge, with no exception and no log. `WHITE_POLLEN`, `RED_POLLEN` and `BLUE_POLLEN`
are `flat` amounts of pollen per swing where the monolith's catalogue called its buffs
`percentage` — the same trap the tool, armour and amulet slices each found, in six names this time.
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` already walks this prefix;
`BssBoosterWiringTest.everyBoostersBuffMergesIntoItsDeclaredStat` runs the stronger version, the
`canMerge` predicate itself against the live declared stat.

### Every entry needs an `itemDisplay`, and nothing validates that

`GlobalStatBoosterHandler.sendBoosterTitle` does `definition.getItemDisplay().<ItemStack>getItem()`
with no null check, and it runs on every activation of a GLOBAL booster — after the tower has
already taken the purchase. `itemDisplay` is optional on `BoosterItemDefinition`, so a definition
without one is a `NullPointerException` on a live server with a green build. All twelve carry one.
The materials are 1.12 `Material` names and are **invented**; so are every `displayName`,
`description` and `textureDisplay.path`, because the monolith's entries had no display fields at all
and `displayName`/`description` are `@NotBlank`.

### Three of the bonuses were fractional, and a platform defect made them inert — until it was fixed mid-slice

`BigNumber.compareTo` used to be

```
if (exponent != other.exponent) return Long.compare(exponent, other.exponent);
return Double.compare(mantissa, other.mantissa);
```

which is correct for two non-zero numbers — `normalize()` keeps every non-zero mantissa in
`[1, 10)`, so exponent order *is* magnitude order — and wrong against **zero**, which `normalize()`
leaves at exponent 0. Both directions fired, because `StatService.getNormalizedValue` calls
`setMin` and then `setMax`:

- a composed value **below 1.0** was judged *less* than the declared `minValue: 0.0` and wiped, so
  `luck-local-booster` (+0.7) and both `INSTANT_CONVERSION` boosters (+0.25, +0.15) granted nothing;
- a composed **zero** was judged *greater* than a sub-unit cap and raised to it, so a fresh player
  with no booster and no equipment read `INSTANT_CONVERSION 0.9` and `CRITICAL_CHANCE 0.8`.

The second is far wider than the booster: **eleven of the fifty-six stats in `simulator.stat` read a
number other than the one they declare**, including every per-colour `INSTANT_*_CONVERSION` and
`DEFENSE` at their 0.9 caps. `StatNormalizerClampTest` pins all eleven by name.

**simulator-core fixed `compareTo` on 2026-09-30**, mid-slice — a zero operand is now decided by the
other operand's *sign*, sign is compared before magnitude, and the mantissa is only consulted when
the two exponents are equal. Pinned artifact: `dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT`, sha1
`12aa799585c7a30ee8bb56e70ae6fa415adaacf7`. All twelve of these boosters now work, and the fix also
retired Task 4's pin in `CollectionProgressBridgeTest`, which had recorded a sub-unit honey credit
being wiped by `addResource`'s `setMin(BigNumber.ZERO)`.

The values in this file are the faithful ones and were **never inflated to dodge the defect** — that
is the only reason the numbers are still right now that it is gone. `BssBoosterWiringTest` asserts
all twelve reach `getStatValue` at `simulator.stat`'s base plus the shipped bonus.

### The booster card will show the bonus where the monolith showed the multiplier

`GlobalStatBoosterHandler.buildBooster` and `LocalStatBoosterHandler.buildBooster` both set the Wada
card title to `"x" + booster.getValue()`, and after the conversion above that value is the *additive
bonus*: `white-global-booster` renders as "x1.0" on a booster that doubles, and
`LocalStatBoosterHandler` even formats it as an integer, so `+0.7` reads "x0". The card's subtitle is
`description`, which this file owns, so every description states the real effect in words. That is
the only mitigation available from config; the title format is simulator-core's.

### What is *not* here yet

- **`donate-booster-pack`** (`booster-global-pack`, `booster-local-pack`): a donate item holding a
  *list* of booster names, expanded by `PlayerSucceedDonateBoosterEventListener`.
  `BoosterDonateProcessor` grants one definition by id and has no list form, so this is a Wave 3
  donate-menu item. The migration tool now gives it its own checklist row.
- **The eleven craftable consumables** in `beeswarm/item/usable/boostItem.yml` — `stinger`,
  `blue-extract`, `red-extract`, `enzyme`, `oil`, `glue`, `tropical-drink`, `purple-potion`,
  `super-smoothie` and two more. Also monolith `type: stat-booster`, also with a `buffs` map of
  several stats at once, and a **different mechanic**: `StatBoosterItem` holds one stat and
  `BoosterService.startBooster` goes to the tower for a queue id and a start broadcast, whereas a
  `purple-potion` lasts 1200 seconds, grants eleven buffs and carries an `unusable` set naming the
  six other potions it cancels. That set alone needs new persistent state on the player, which is a
  `BeeSwarmPlayerDocument` migration. A consumables wave, not this one.
- **Which of the twelve a player can buy.** `simulator.donate` is a Wave 3 placeholder and is one of
  the four prefixes `ConfigResourcesTest` cannot bind on the test classpath, because
  `DonateProductProperties` names a `ru.cristalix.core` type. `BoosterDonateProcessor` picks the
  boosters up by id with no further wiring once that file exists.
- **A client that presses the button.** The use path is `UseBoosterItemHandler` on
  `UseItemPayload.CHANNEL` = `sim:use-item`, which is the platform's channel. The frozen
  `BssChannel.USE_ITEMS` = `bss:use-items` has no server-side listener, and the mod module is a
  twelve-line entrypoint, so nothing in this repository sends either. No channel was added.

## `simulator.shop` — 32 products at the monolith's prices, and 50 that cannot be

Eleven shops and thirty-two products, every honey price the monolith's own honey-priced shops carried,
verbatim. One line of Beeswarm Java, and it is the one the platform does not own. The eleventh shop
and the last five products are Task 36's: `sprinkler-shop` was honey-priced in the monolith and
absent only because nothing declared a `GameObject` for a sprinkler.

### What simulator-core already had, so nothing of it was written here

`ShopService` parses this prefix, checks a purchase limit, checks the balance with
`SimulatorPlayerService.hasEnoughItems`, records the purchase in `PlayerShopStore`, takes the price,
fires `BuyShopProductRequirement` and notifies the player. `ShopMenu` serves `OpenShopMenuPayload`
and `BuyShopProductPayload`; `PlayerFlexibleNpcInteractShopEventListener` opens a shop from an NPC's
`shop` metadata. `SimulatorModule` builds all of them in `preInit()` / `registerPayloads()` and calls
`shopService.init(...)` in `postInit()`; `ConfigModule` registers the prefix. Verified against the
resolved `dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT` at sha1
`2e5ab3c4d0c597f755d33601ac94df8210c7342f` (published 2026-09-30 22:16), not the source tree.

**`registerShopHandler` is called from nowhere in simulator-core.** That is the whole gap:
`ShopService.buy` walks a `Set<ShopHandler<?>>` it was never given and throws
`IllegalStateException("No shop handler proceed purchase")` when none claims a product. So
`BssShopHandler` is the one class this slice adds — ten lines that grant the product through
`SimulatorPlayerService.addItem` — and
`BeeSwarmSimulatorModule.registerBeans()` is the one line that registers it.
`BssShopTest.withoutTheHandlerTheShopTakesNothingAndThrows` is that fact executed: build the same
`ShopService` without the handler and the purchase throws, and the player keeps their honey.

### Why the catalogue was a boot failure before, and is not now

The previous `shop.yml` held one invented product, `honey-boost`. `ShopService.init` calls
`gameObjectService.create(name)` for every product, which is `requireDefinition`, which **throws** —
and nothing in `item.yml`, `armor.yml`, `amulet.yml`, `booster.yml` or `resource.yml` declares that
name. The server could not start. `BssShopTest.everyNotRegisteredProductReallyIsUnbuildable` pins
the shape of that failure against the platform's own exception.

### The re-keying, and the one part of it that is transcription

| Monolith | Here | Why |
|---|---|---|
| `shop.list` | `simulator.shop.shops` | the platform binds a bean at a prefix |
| `- name: <npc>` | `id: <npc>` + a `displayName` | `ShopDefinition`'s identifier is `id`, and the id is what the NPC listener reads out of the NPC's `shop` metadata — so the monolith's names are kept verbatim and a Wada NPC's metadata stays meaningful. The `displayName`s are **invented**; the field is `@NotBlank` and the monolith had none |
| one flat `items` list | `categories` | `ShopCategoryDefinition.products` is `@NotEmpty` |
| `honeyPrice: <n>` | `price: {honey: <n>}` | `ShopProductDefinition.price` is a `Map<String, Long>` of **resource** names, and honey is the only one this port declares that any of these products was priced in |
| `limit: -1` | *omitted* | `ShopProductDefinition.limit` already defaults to `BigNumber(-1)`, and `ShopProduct.isLimitExceeded` is `limit.greaterThan(0) && …` — so the default **is** unlimited, which is what every product here meant |
| `itemPrice: {…}` | *dropped* | see the omission list |

**The categories are the monolith's own `# tools` / `# hats` / `# bags` / `# belts` / `# boots`
comment headers**, in that order, so only two of the five groupings survive. That is transcription, not
invention — with one exception: `configs/shop.yml` writes `§fИнструменты` and `§fРюкзаки`, because
the comment headers carry no display text and the field is `@NotBlank`.

### 55 of the monolith's 82 entries are omitted, and `BssShopTest` holds the file to that list

`BssShopTest.theOmittedProductsAreAllStillOmittedForOneOfTheThreeStatedReasons` walks all 82
monolith entries and requires each to be either shipped at its own price or covered by exactly one of
three reasons. A product quietly dropped, a price quietly changed, or a shipped product the fixture
has no row for all fail it.

1. **Not a registered `GameObject` (20).** The ten modifier lootboxes, `gold-egg`, `star-treat`, the
   four `certain-egg-*`, `basic-egg`, `gumdrops`, `stinger`, `magic-bean`, `glitter`, `hive-slot`,
   and `ticket`. The five sprinklers were on this list too, deferred until Task 36 registered
   `simulator.beeswarm.item.shopItem.sprinkler`, and are **now shipped** — see the amendment below.
   A name nothing registers throws inside `ShopService.init`, at boot.

   > **Amended by Wave 2's egg slice: six of these twenty now resolve.** `basic-egg`, `gold-egg`
   > and the four `certain-egg-*` are registered `GameObject`s — `BssEgg.TYPE` → `BssEgg`,
   > `BssEggDocument`, `BssEggConfig` at `simulator.beeswarm.item.base.egg`, and the **thirty-seven**
   > certain eggs generated from `simulator.beeswarm.bee` (the monolith generated them too, from
   > `CertainEggConfiguration`). `silver-egg` and `diamond-egg` were never in the monolith's shop
   > either.
   >
   > **Amended again by Wave 2's treat slice: three more.** `treat`, `star-treat` and `royal-jelly`
   > are registered `GameObject`s — `BssTreat.TYPE` → `BssTreat` (nine treats, all of the monolith's
   > own bonds) at `simulator.beeswarm.item.base.treat`, and `BssJelly.TYPE` → `BssJelly` (both
   > jellies, chances and all) at `simulator.beeswarm.item.base.jelly`.
   >
   > **Both amendments stay omitted from `configs/shop.yml` for the same reason, and it is a
   > different reason from the other two.** Nothing in this tree can USE an egg, a treat or a jelly
   > yet: the monolith used an item by putting it in a hive slot, which fired a client payload on
   > `bss:slot_item_use`, and the `mod` module is a twelve-line stub that sends nothing either way.
   > `BssEggHatchService`, `BssTreatFeedService` and `BssJellyTransformService` are all reachable and
   > complete server-side and none has a production caller; see each class comment. Selling one of
   > them would take a player's honey for an item that does nothing when they press it, which is
   > worse than not selling it.
   >
   > `BssShopTest` models that as `Omitted.NO_USE_PATH`, a **fourth** reason alongside
   > `NOT_REGISTERED`, `ITEM_PRICE` and `FREE`, and `treat`/`star-treat`/`royal-jelly` carry it while
   > `basic-egg`/`gold-egg`/the `certain-egg-*` still carry `NOT_REGISTERED` — the six egg names are
   > declared too, and their rows were left as they were rather than moved, so the count above is
   > still 30. `everyNotRegisteredProductReallyIsUnbuildable` walks `configs/shop.yml`, which none of
   > these slices touched, and a new assertion checks that the three moved names really are declared
   > and really are still omitted.
   >
   > **Amended a third time by Task 36, the sprinkler slice — and these five LEFT the list rather
   > than changing reason.** `simulator.beeswarm.item.shopItem.sprinkler` now exists
   > (`configs/sprinkler.yml`, five sprinklers), so `basic-sprinkler`, `silver-sprinkler`,
   > `golden-sprinkler`, `diamond-sprinkler` and `emerald-sprinkler` are buildable, and
   > `configs/shop.yml` now declares an eleventh shop, `sprinkler-shop`, with all five at the
   > monolith's own honey prices (1111111 → 35555555555, which is the only thing they were priced
   > in). Their five `BssShopTest` fixture rows moved from `Omitted.NOT_REGISTERED` to shipped, and
   > the count above is **25**.
   >
   > They are the one omission that left rather than changed its reason, because they were never
   > honey-exempt — see item 2 — and it is the reason `everyNotRegisteredProductReallyIsUnbuildable`
   > matters: that assertion looks each `NOT_REGISTERED` name up in a fully wired
   > `GameObjectService` and requires it to be absent. Leaving the sprinklers' rows as they were
   > would have made it pass on a claim about production that had stopped being true, and would have
   > failed the moment the test's own `wiredObjects()` registered the prefix.
   >
   > **The counts in this section were stale before the `item.base.other` slice touched them, and the
   > fixture is the authority.** `BssShopTest.MONOLITH` holds 82 rows and its own tally is **20**
   > `NOT_REGISTERED`, **25** `ITEM_PRICE`, **3** `NO_USE_PATH`, **2** `FREE` and **32** shipped —
   > and this prose said 30 and 23 for the first two, which matches neither. The two `*_PRICE` numbers
   > here are the measured ones. A hand-maintained count in a file a test also counts in is a
   > comment that can outlive its code, and it had; the test is the part that cannot.
   >
   > **Amended a fourth time, by the `item.base.other` slice: `ant-pass` LEFT this list for the same
   > reason the sprinklers did.** `simulator.beeswarm.item.base.other` now exists
   > (`configs/otherItem.yml`, one entry), so `ant-pass` is a declared `GameObject` — and it did not
   > become a shop product, because the monolith priced it in `itemPrice: {ticket: 10}` and that has
   > no representation in a resource map. Its `BssShopTest` row moved from `Omitted.NOT_REGISTERED`
   > to `Omitted.ITEM_PRICE`, so item 2 above is **25**, and the test asserts both halves: that the
   > name really is declared, and that the reason it cannot be sold is the price. That is
   > `gumdrops`'s and `magic-bean`'s case rather than the treats', and the distinction is worth
   > keeping: those three are omitted because nothing can USE them, this one because the shop cannot
   > express what it costs.
2. **Priced in items, or in both (25).** `itemPrice: {pineapple: 5, moon-charm: 1}` has no
   representation in a resource map. Carrying the honey half alone would make each item strictly
   cheaper than the monolith made it — invented balance — and dropping the honey half would make it
   free. The products are absent and come back with the item subsystem: `helmet`, `belt-pocket`,
   `basic-boots`, `ocelot-hat`, `belt-bag`, `hiking-boots`, `beekeepers-mask`, `mondo-belt-bag`,
   `beekeepers-boots`, `void-vacuum`, `bubble-mask`, `diamond-mask`, `plasma-scythe`, `fire-mask`,
   `demon-mask`, `honey-mask`, `quantum-collector`, `honey-combelt`, `cosmic-clipper`, `gummy-mask`,
   `gummy-boots`, `moon-amulet`. **Two whole shops vanish for this reason alone** — `badge-shop` and
   `gummy-shop` — and `products` is `@NotEmpty`, so a shop with nothing in it could not be declared
   at all. `sprinkler-shop` was the third of the three and is now **shipped**: its five products were
   honey-priced in the monolith and were absent only because nothing declared a `GameObject` for
   them, so they left item 1 rather than this one.
3. **Free (2).** `ShopProductDefinition.price` is `Map<@NotBlank String, @Positive Long>`, so
   `honeyPrice: 0` is a **validation failure**, and a product with no price at all violates
   `@NotEmpty`. `scooper` and `pouch` are the monolith's starter items; this platform has no starter
   kit, so they are not shop products. `BssShopTest.aZeroPricedProductIsAValidationFailure` runs the
   validator rather than restating the annotation.

### What the five amulet shops lose, and it is a gameplay fact

The monolith's `bronze-s-shop` … `emerald-s-shop` each also declared `giftedBees: 3 / 7 / 12 / 17 /
25`, so buying a star amulet also handed over bees. A `ShopProductDefinition` grants exactly one
`GameObject`, so that half does not exist here. The five shops' ids are kept verbatim anyway, one
per NPC as the monolith had it, and the `color` / `size` / `yaw` / `disposable` keys on the same
entries are Wada NPC geometry (`sprukkit/wada/npc/shop/*.yml`, a `wada.*` prefix this project does
not bind) with no `ShopDefinition` field to live in.

### The two things a shop of this shape can get wrong, and are pinned

- **Sharing one item instance between every buyer.** `ShopService.init` creates each product's
  `GameObject` once, at boot. Harmless for a tool; destructive for a `BssAmulet`, whose buffs are
  rolled per instance and which is an `IdentifiableGameObject` precisely so two players' amulets of
  one definition differ. `BssShopHandler` asks `GameObjectService.create(name)` for a fresh one per
  purchase, and `BssShopTest.twoBuyersOfAnAmuletGetTwoDistinctAmulets` asserts two ids.
- **Granting a stack of N to a singleton.** `quantity` is a loop of `addItem` calls, one per unit,
  and the platform decides what a unit is: a `CountableItem` merges by `getStackKey()` (the name),
  anything else is appended. No shipped product has a quantity other than the default `1`.

### Nothing here grants a stat

`ShopProductDefinition` holds a `GameObject` name and a resource price, and the buffs an item carries
are typed by its own catalogue — `item.yml` and `armor.yml`, both already covered by
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes`. So `simulator.shop` is not a
stat-referencing prefix, and `BssShopTest.theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix` says
so from the other direction.

## `simulator.beeswarm.item.shopItem.sprinkler` — 5 sprinklers, and the one family nothing had to be retyped

All five of the monolith's `beeswarm/item/equipable/sprinkler/sprinkler.yml` entries, verbatim in name
and in all fifteen of their stat values. Re-keyed three ways, and every one of them is a re-keying the
tool catalogue already established: the bare `item.shopItem.sprinkler.list` key becomes
`simulator.beeswarm.item.shopItem.sprinkler.sprinklers`, the per-entry `type: sprinkler` is dropped
because the prefix already says it, and `buffs: {NAME: {...}}` becomes `stats: [{...}]` because the
map key duplicated the stat's own `name` in all five entries, in all fifteen of them.

**The target prefix is the one the mechanical derivation already produced, and that is the first
time in this migration that has happened.** The monolith's key was the bare `item.shopItem.sprinkler`,
so `simulator.` + that path is the same string the rule declares — there is no key collision to
repair, unlike the armour's four files on `item.shopItem.armor.bag.list` and the amulet's five on
`beeswarm.amulet.amulets`.

### The retyping finding: nothing needed retyping, and that is the risk

Every other item family here has at least one stat whose monolith type could not be carried across
mechanically — the tool's twelve `*_POLLEN` buffs, the armour's `DEFENSE` (a `progressive`), the
amulet's four `progressive` buffs, the modifiers' twenty-one. **The sprinkler's three names need
none, and no `STAT_TYPE_OVERRIDES` row was added for them.**

The reason is that all three are `countable` in the monolith, `countable -> flat` is
`MONOLITH_TYPE_TO_PLATFORM`'s mechanical rule, and all three are declared `type: flat` in the
generated `stat-monolith.yml` (`defaultValue: 0.0`, `minValue: 0.0`, `maxValue: 1000.0`) — which is
what `Stat.canMerge` compares against, class first (verified with `javap -c` against the resolved
`commons` jar: `getClass()` is compared by reference and only then is the name compared, ignoring
case).

So the buffs are `flat` here, and that is worth a paragraph rather than a shrug: the one way a
literal port of this file could be wrong is `percentage`, the monolith's most common type and the
one every sibling family was fighting. Fifteen buffs of the wrong class would have **bound,
validated, and been dropped at runtime** with no exception, no log and no entry in any test report,
and the sprinkler would have watered exactly one block per placement and reported success.
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` now lists this prefix, and its
per-prefix "0 references" assertion is what makes the listing coverage rather than a claim:
`BssSprinklerDefinitionTest.everyBuffIsAFlatStatAndNotAPercentOne` and
`…aPercentageBuffForOneOfTheThreeNamesIsDroppedRatherThanMerged` cover it from the Java side.

### Why these three names had to become *required*

They were all declared in `simulator.stat` long before this slice, and being declared and being
required are different states — only the second is guarded, by `BeeStatNames.allRequired()` →
`StatRegistry.validate` at boot. Without the addition, deleting a line from the *generated*
`stat-monolith.yml` would have left a green build and a server that throws
`IllegalStateException: Stat 'SPRINKLER_RATE' is not registered` from `getStatValue` **inside the
once-per-second watering sweep**, where `SafeScheduler.guard` catches it: every placed sprinkler in
the game would stop watering and the log would show one line about one task. That is the worst
failure mode available to this project, so the three names are required and `tools/migrate-configs`'s
Python mirror of the list was bumped from 47 to 50 alongside.

### What is not here, and each exclusion has a reason

- **No `EquipmentSlot`-carrying id.** The monolith's `EquipmentKey.SPRINKLER` carried the inventory
  slot id `337`, the same value all six amulet keys carried; this project's `EquipmentSlot` carries no
  id at all, so the collision is unreachable rather than merely avoided.
- **No placement *construction* in the equipment map.** A placement is a `FieldPosition` on the
  sprinkler item, and the item's document stores the name alone — so a placement cannot survive a
  reload. That is the monolith's behaviour reached structurally rather than by its
  `GamePlayerQuitSprinklerListener`, and `BssSprinklerWiringTest.aPlacementCannotSurviveTheDocumentRoundTrip`
  is the assertion.
- **No bounding boxes.** The monolith's second sprinkler file, `sprinkler-structure.yml`, declared
  five `uniqueBoundingBoxes` ids and the boxes themselves came from the Wada registry. That is
  `migrate-configs`' `bounding-boxes` rule, `deferred`, wave 4 — it is not this prefix and saying so
  is why it is not in the migrated row above.

## `simulator.beeswarm.structure` — 10 structures, a six-file collision, and one world identity that does not exist

Every structure the monolith declared: `ant-accessor`, `blender`, `booster-red` / `-blue` /
`-white`, `ant-pass-dispenser`, `instant-converter-1..3` and `sprout-summoner`. **Ten entries across
six files that all declared the bare key `structure`**, which is the same live key collision as the
armour's four and the amulet's five: the monolith's own `StructureConfiguration` walked one
`structure` array and built `Map<String, Structure>` keyed by id, so of the last file merged only
its three converters survived. One target, all ten, in the monolith's file order.

### `location:` was never a location

Every entry wrote `location: "booster-red"` — a bare **map point name** — and a Jackson
`LocationDeserializer` turned it into a Bukkit `Location` through
`GameWorldService.getUniquePointLocation(name)`. Renaming it `point:` keeps the config Bukkit-free and
records the fact that the monolith had hidden.

The ids and the points are **not** the same strings: `ant-pass-dispenser` stands on
`ant-pass-disp`, and the three converters are `instant-converter-1..3` on `converter-1..3`. Both sets
are carried verbatim — the points live in the map files and the ids in the resource-pack texture
names (`resources/textures/npc/structure/<id>-npc.png`, ten of them, one per structure) — and neither
is this repository's to rename. A test asserting `id == point` would be asserting the bug.

**This is why the family needs no world identity at all.** `Structure.getLocation()` had exactly one
reader in the whole monolith, the NPC's placement, and nothing ever compared a structure's world to
anything. Slice 35 recorded that `BssToken.worldId` is `SimulatorWorld::getId` while
`FieldPosition.world` is `World.getName()`; the structure family takes a side on neither, because it
has no comparison to be wrong in. `StructurePlacements` carries the declaring world's id **for
diagnostics only** and `StructureNpcPlacer` hands the coordinates to Wada as a `Location`, after
which the world is a reference and not a value.

### `name:` and `answer:` are gone

`name:` was **already dead** in the monolith: all ten entries declared it, not one of the six
constructors took one, the family key was hardcoded in each `super(...)` call, and the monolith's
object mapper swallowed the unknown property. It is `StructureType.getName()` now, so a config entry
cannot disagree with its own kind.

`answer:` was a **localization key**, not text — `beeswarm.structure.answer.start` / `.use` /
`.open` / `.use-for`, all Russian, all displayed only inside a Wada `Dialog`. This project has no i18n
layer and builds no client, so there is no reader. `StructureType`'s javadoc has all four keys.

### The dispenser is the one kind with no default cooldown

Five kinds had a Java literal (`TimeUnit.MINUTES.toMillis(1)` and friends). The dispenser's only
cooldown came from its own `cooldown: "pt2h"`, so `StructureType.DISPENSER.defaultCooldownSeconds()`
is `null` and an entry that leaves `cooldownSeconds` out is a **named startup failure** rather than a
silent zero. `cooldownSeconds` is stated on every entry anyway so the file reads on its own.

### Four kinds have a press rule and two refuse by name

`StructureService` is the cooldown plus a dispatch. There is no application event bus on this
platform, so the monolith's cancellable `UserPressStructureEvent<Structure>` and its six typed
listeners become a `StructureRule` per kind held in a map.

| Kind | Rule | The missing link |
|---|---|---|
| `BOOSTER` | **ported** | — |
| `DISPENSER` | **ported**, and the shipped press **pays** | — |
| `ANT_ACCESSOR` | **ported**, and a press starts a real challenge | The **ants**: the rounds open with nothing in them, so a challenge scores zero. |
| `INSTANT_CONVERTER` | `RULE_NOT_PORTED` | A shared home for the instant conversion. It exists and is correct — `BssSpecialItemHandler.instantConvert`, for the micro-converter item — but it is private and `hive/` is frozen, and a second copy of a money-paying path is the one thing this slice refused to write. |
| `BLENDER` | `RULE_NOT_PORTED` | Nothing server-side. Its whole press path was five client payloads on `bss:blender-*`. |
| `SPROUT_SUMMONER` | **ported** | — |

`RULE_NOT_PORTED` is a **value**, not a `null` return, so a caller can log it and a test can assert
it. `StructureService.missingRule(type)` says which link each kind is waiting on and
`StructureServiceTest` asserts those strings.

### The sprout summoner arrived with the sprout catalogue

The third rule was registered by the sprout slice, and the sentence above used to say it could not
be. Task 37 refused `SPROUT_SUMMONER` with the words *"there is no `SproutService` on this platform at
all - not a stub, not a definition bean"*, and five slices inherited it. **Both of that refusal's
causes are gone:** `field/` was unfrozen and `RewardService` is the platform's own, built by
`SimulatorModule.preInit()` with its own `GameObjectRewardHandler`. The rule now draws one of five
**non-common** kinds — rare 0.5, epic 0.3, legendary 0.2, emerald 0.1, gummy 0.25, summing to 1.35
and so 37%/22%/15%/7%/19% — over `FieldService.getRandomField(ANY, bees)`, and spawns it. Pressing
this NPC is the way to get a good sprout on purpose, where the fifteen-minute random spawn draws the
common one 62% of the time.

What a sprout still has no geometry for is its **block construction**: the monolith copied it out of
a Wada `uniqueBoundingBoxes` registry, which is the same absent geometry `configs/field.yml`'s
header records for the sixteen fields' own midpoints. That costs a client the blocks to draw and
costs the server nothing — see `Sprout`'s class comment and `configs/sprout.yml`'s header.

### `items:` came back, and what it now feeds

Task 37 dropped the dispenser's `items:` key on the grounds that its one reader,
`RewardService.reward(...)`, was not ported. **It was.** The platform has a whole reward subsystem
under `dev.matswuuu.simulator.reward` — `RewardService`, `RewardHandler`, `GameObjectRewardHandler`,
`StatRewardHandler`, `RewardTarget`, `HasRewards`, `RewardDescription`, `config.Reward` /
`StatReward` / `GameObjectReward`, and its own Jackson `RewardMixin` — and
`SimulatorModule.preInit()` builds `new RewardService()` and registers the two handlers on it.
`SimulatorPlayer implements RewardTarget`. The monolith's seventeen non-binder reward classes are
either that subsystem or a `GameObjectReward` row handed to it, so **none of them was ported and
none of them needed to be**; `BssRewardSystemTest.thisRepositoryShipsNoSecondRewardSubsystem`
asserts they stay absent.

`GameObjectRewardHandler`'s body is `create(name)`, `setQuantity` if `CountableItem`,
`playerService.addItem` — which is the monolith's `ItemRewardHandler` line for line. So
`DispenserStructureService` **registers no handler and adds no payout path**: it turns the table into
`GameObjectReward`s and hands them to the platform's own service, which is what
`BeeSwarmSimulatorModule.registerBeans()` passes as the protected `rewardService` field.

Two consequences worth stating plainly:

- **The shipped press pays.** It used to answer `Outcome.NO_REWARD`, because `ant-pass` — the name
  the table names, verbatim from the monolith's `dispenser.yml` — was a monolith `item.base.other`
  inventory entry and not a `GameObject`. `simulator.beeswarm.item.base.other` declares it now, so
  the press hands over a real pass, and `BssRewardSystemTest` presses the **shipped** table and reads
  the player's inventory rather than logging a refusal.
- **A table with one unknown name still pays nothing at all**, rather than paying the resolvable half.
  A partial payout is invisible — there is no i18n layer, so the player is told nothing either way —
  and a press that quietly skipped a declared item reads as a press that worked. `stinger` is the
  standing example now: it is an `item.craftable.usable.boost` `StatBoosterItem` on a different
  prefix, carrying `duration: 30` and a `BEE_ATTACK: percentage 0.5` buff, so it is a different family
  rather than another row in this one.

### `ant-pass` is a real item, and it closed three refusals at once

The monolith declared it at `item.base.other.list[type: inventory]`, which resolves through
`AbstractItem.TYPE_MAP.put("inventory", InventoryItem.class)`, and `InventoryItem` declares **no field
at all** — the stack count is `AbstractItem`'s `long amount`. So it is a discrete counted item and
**not** a currency, which is the question worth stopping for: a `game-object` reward on a
currency-shaped thing would `addResource` a second one rather than credit a balance. Here
`CountableItem` is the right model, and the platform's own `addItem`/`takeItem` pair is the right
spend.

Its one class in this repository is `item/other/BssOtherItem`, registered on the prefix the migration
tool derives from the key path (`simulator.beeswarm.item.base.other`, `configs/otherItem.yml`), and it
is the sixth `item` family to be registered with the same four steps as the five above it. Three
refusals named it:

1. the dispenser's shipped press (`NO_REWARD` → `ACTIVATED`);
2. `StructureService`'s `ANT_ACCESSOR` rule (`RULE_NOT_PORTED` → a real
   `AntAccessorStructureService`), which is the **only production caller `AntChallengeService
   .startChallenge` has ever had** — it had three readers and a live once-a-second sweep from Task 8
   and no way in;
3. `BssShopTest`'s fixture row for `ant-pass-shop`, which moved from `NOT_REGISTERED` to
   `ITEM_PRICE` — the shop still cannot sell it, because the monolith priced it in
   `itemPrice: {ticket: 10}` and `ShopProductDefinition.price` is a map of **resource** names.

**What it does not buy:** a round still opens with no ants in it, so a challenge started today scores
zero and takes the `0` band. And **`stinger` was not in reach** — it is a `StatBoosterItem` on
`item.craftable.usable.boost`, a different file with a duration, a buff and an `unusable` list, so the
three upper reward bands stay refused (`AntChallengeConfigTest`
`.theTwoLowestBandsPayInFullAndTheThreeUpperOnesAreRefused` still reads **2 of 5**).

`Field`'s `itemDrop` is the monolith's other reward consumer and is **still** absent. Its one reader
was `GamePlayerCollectPollenRandomItemEventListener`, which needed a per-field drop table (sixteen
fields' worth, with `min`/`max` ranges), a weighted range pick and a three-minute cooldown service —
and there is no cooldown service on this platform at all (`unzip -l` over the resolved jar finds no
class matching `cooldown`). That is a slice, not a paragraph.

### The Spring mixin needed no replacement, because the platform has one

The monolith's `RewardMixin` was a Spring Boot `@JsonMixin` carrying
`@JsonTypeInfo(use = NAME, property = "clazz")` and three subtypes (`default`, `p13n`,
`item-modifier`). `dev.matswuuu.simulator.reward.RewardMixin` already exists in the platform, already
carries `@JsonTypeInfo(use = NAME, property = "type")` with `stat` and `game-object`, and is already
registered by the platform's own `ObjectMapperModule` — which is why
`ConfigResourcesTest.platformConfigMapper()` mirrors it and why this repository's `configs/` can
declare `type: stat` and `type: game-object` rows at all. **This plugin registers no second one**,
because a second `addMixIn` for the same target replaces the first and would stop every reward in
`battlePass.yml`, `quest.yml` and `rebirth.yml` from resolving at boot.
`BssRewardSystemTest.theJacksonMixinIsThePlatformsAndThisRepositoryRegistersNoSecondOne` pins both
halves.

### What the two `reward/binder/` classes are, and why nothing was done about them

`RewardBindHandler` extends Spring Boot's `AbstractBindHandler` and overrides `onSuccess`, and
`RewardHandlerAdvisor` implements `ConfigurationPropertiesBindHandlerAdvisor`. Between them their
whole content is: *wrap every `@ConfigurationProperties` bind so that an `AbstractReward` is re-bound
as the concrete class its `clazz` names.* That is a hook into Spring Boot's configuration-properties
binder. This project has no Spring, no `@ConfigurationProperties`, and no binder to advise, so there
is nothing to port them onto and reimplementing an aspect system to host them would be a container —
which `AGENTS.md` forbids. **Reported, not reimplemented.** Nothing else needed them: the platform
resolves a reward's concrete type with a Jackson mixin, which is the same job done in the layer this
platform actually has.

### One live defect found and NOT worked around

`javap -c` on `dev.matswuuu.simulator.reward.handler.player.StatRewardHandler` shows its `reward`
body is **`0: return`** — an empty method. The platform registers it, and this repository ships
**six** `type: stat` rewards: two in `battlePass.yml`, two in `quest.yml` and two in `rebirth.yml`
(`CRITICAL_CHANCE` ×3, `CONVERT_RATE` ×2, `SUPER_CRITICAL_CHANCE` ×1). Every one of them binds,
validates, is described correctly by `StatRewardHandler.getDescription` and **grants nothing**. This
is exactly the failure class this repository has been bitten by four times over.

It is upstream and it is not safe to override here: `RewardService.registerHandler` only adds to a
`HashSet`, and `RewardHandler.supports` is `GenericUtils.matchByGenericInterface(getClass(), target,
reward)`, so a second handler with the same type parameters would win **nondeterministically**. The
`Stat.canMerge` trap is **not** live here: all three stats are declared `type: percent` in
`configs/stat.yml` and all six rewards are written `percent`, and
`ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` already walks `simulator.battlePass`,
`simulator.quest` and `simulator.rebirth` and fails any stat whose declared type differs from the
type used — so this slice neither re-types them nor duplicates that guard. **Escalated to the owner.**

### The one retyped buff, and it is not in this file

The booster's buff was the monolith's `new PercentageStat(StatName.POLLEN, 1)` against a
`simulator.stat` that declares `POLLEN` **flat**. That is the usual mismatch, and it is built in
**Java** — `BoosterStructure.toFieldEffect()` — so there is nothing here for a
`STAT_TYPE_OVERRIDES` row to fix and `required_stat_names()` is still 50.

The value is **not** adjusted, and that is the trap. `configs/booster.yml`'s twelve rows carry
`monolith value - 1.0`, because there the monolith multiplied (`Stat.addMultiplier`) and this
platform's `getStatValue` only ever adds. Here the `+1` is explicit at the **read** site in both
worlds — `BssEffectMap.fieldBoost` sums `stat.getValue()` raw and `PollenManager` multiplies by
`1 + fieldBoost` — so the buff stays the monolith's `1.0` and the booster still pays double pollen.
Subtracting 1.0 here would halve it from 2× to 1×.

A literal port would not have been *dropped* (a field effect's `buffs` map is empty by construction,
so `canMerge` never runs), which is why this is the quiet version of the trap: it would have
round-tripped out of Mongo as a `PercentStat` and displayed `+100%` for fifteen minutes on a stat
the catalogue calls an amount.

### The NPC skin host is the monolith's

`StructureNpcPlacer.SKIN_URL_FORMAT` reproduces `Utils.getPngStorageUrl` byte for byte, so the ten
skins are fetched from `storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/npc/structure/<id>-npc.png`
— **the monolith's resource-pack host. This project owns none of those textures.** It is the only
reason the URL is carried rather than dropped: a nameless, skinless NPC is not the NPC anyone
recognises.

The nameplate is not carried, and it is a finding rather than a choice: the monolith formatted it with
`I18NPattern.STRUCTURE_NPC_NAME_PATTERN` = `"beeswarm.npc.%s-npc.localized-name"`, and **no entry in
either of its two structure localization files matches that key** — they hold
`beeswarm.structure.<name>.npc-name`. The nameplate was already blank upstream.

## `simulator.beeswarm.sprout` — 7 kinds, 297 rows, verbatim; and 10 of the 105 pairs that pay

Eight monolith files, **one prefix**: `sprout.yml` declared the bare key `sprout` for the weights and
the two durations, and each of the seven `<kind>-sprout.yml` files declared `sprout.type.<kind>`.
That is the same one-key-many-files shape as the ten structures and the seventeen amulets, and it is
why one `SproutConfig` holds both halves.

**Everything is verbatim.** 7 kinds, 15 fields each, **297 drop rows**, 26 distinct item names; every
`min`, `max` and `probability` is the monolith's own. Two re-keyings and nothing else: `type` →
`types` (it is the platform's reward discriminator key and these values are not rewards), and
`pt8m`/`pt15m` → `PT8M`/`PT15M` for Jackson. Each row's `type: "ITEM"` is dropped — all 297 said it,
and a sprout drop is a game object by construction — and so is each kind's redundant `name:`.

### The parent chain, and the merge order, which is the algorithm

```
commonsprout → raresprout → epicsprout → legendarysprout → emeraldsprout
gummysprout                                                          (a root)
moonsprout                                                           (a root)
```

A child's table is its parent's, enriched: the parent's rows append to each field the child
redeclares, fields the child does not mention are inherited whole, and the child's own top-level
`itemDrop` folds into each of its fields. **`SproutTables` sorts by depth ascending** — a parent must
resolve before its child — and that order is what makes the chain accumulate in one pass. With the
depths sorted the other way the deepest kind resolves first, finds its parent unresolved, and the
whole config throws; that is what the first run of `SproutConfigTest` found.

### `probability: 0` means ONE, and `min` may exceed `max`

Both are the monolith's, and both are carried. `AbstractReward.getProbability()` was
`probability == 0 ? 1 : probability` — `0` was a sentinel for "undeclared". And `min: 30, max: 20`
appears twice in the moon sprout's (dead) top level, which the monolith's
`min + (max - min) * random()` draws from `(20, 30]`. No shipped row uses `0`, so the sentinel is
unreachable from this file; both are kept because `/sim reload` typing a `0` or a reversed pair is an
obvious thing to do.

### A kind with no descendants never sees its own top-level rows

Three kinds declare top-level rows, and the monolith applied them at the moment a kind's **first
child** merged — its `withDefaultDrop` helper had no other caller. So `commonsprout`'s
`treat`/`royal-jelly`/`ticket` reach its own fields *and* all four descendants, while
`gummysprout`'s and `moonsprout`'s reach **nothing at all**. That is why the one row with `min > max`
has never once been seen to pay. Both halves of the mechanism are reproduced: the enrichment mutates
the parent's own lists, and the parent's stored table *is* those lists.

### Twelve of the twenty-six names are not `GameObject`s, and only 10 of 105 pairs pay

Fourteen resolve — `treat`, `sunflower-seed`, `strawberry`, `pineapple`, `blueberry`, `moon-charm`,
`star-treat` (treat.yml), `royal-jelly`, `star-jelly` (jelly.yml), `silver-egg`, `gold-egg`,
`diamond-egg` (egg.yml), `gumdrops`, `night-bell` (specialItem.yml). Twelve do not: `ticket`,
`stinger`, `oil`, `red-extract`, `blue-extract`, `enzyme`, `field-dice`, `super-smoothie`,
`smooth-dice`, `loaded-dice`, `glue`, `star-essence`.

Because a child's table is its parent's plus its own, almost every pair inherits at least one
unresolvable name. **`theShippedTablesPayInFullOnTenOfTheAHundredAndFivePairs` counts them: only
`gummysprout` and `moonsprout` — the two childless roots, and therefore the two whose top-level rows
are dead — pay, and only on the five fields their own rows name.** A commonsprout pays nothing
anywhere, because its top level contributes `ticket`.

The sprout system is nonetheless working end to end, and a gummy or moon sprout pays real items into
a real inventory — `BssSproutSystemTest.aSproutIsSpawnedGrowsOnCollectionAndIsRemoved` does exactly
that through the platform's own `GameObjectRewardHandler`. What the other 95 pairs do is pop, remove
and pay nothing. The tables are carried unchanged; closing the gap is an item-family question.

### `ant` has no row in any table

All seven tables name fifteen of the sixteen fields, and `ant` — the one `INFINITIVE` field — is the
missing one, which is consistent: neither producer can reach it (`getRandomField` skips `INFINITIVE`
unconditionally and the random spawn filters it too). The monolith would have thrown a
`NullPointerException` on `/sprout spawn … ant`; `SproutTables.tableFor` answers an empty list.

### `sprout-structure.yml` is not this file

It declares `game.world.uniqueBoundingBoxes` and its boxes came from the Wada registry, so it stays
on the deferred `bounding-boxes` rule. `configs/sprout.yml` grants a sprout no world text either —
a Wada hologram only a client draws — and no construction, for the geometry reason above.

## `simulator.perk` — 9 entries for 7 perks, because the platform needs two names of its own

Every perk the monolith sold, and the whole of the perk data model. A platform `PerkDefinition` is a
name plus three display fields, so this file is a catalogue of names and nothing else — and the two
names the platform needs are as load-bearing as the seven the monolith had.

### The platform owns the subsystem, and `simulator.perk` was already a bound prefix

`ConfigModule` line 105 registers `PerkConfig.class` on `simulator.perk`, so this was never a prefix
this project had to create. `SimulatorModule` registers both `GameObject.REGISTRY` subtypes (lines
440-441), both factories (494-495) and the config (502), and builds the `PerkService` (506).
`SimulatorPlayerInitializer.initializeData` line 127 calls `initializePerks` on every login, and
`SimulatorPlayer.hasPerk(String)` is the monolith's `User.hasPerk`. The menu is the platform's too:
`OpenPlayerInventoryPayload.perks` carries them to the mod and simulator-core's own `InventoryMenu`
lays them out in its `perkLayout`. So there was **no registration to add** and the file is most of
the slice.

What the platform does not have is anything that *hands* a perk over, and that is the one line of
Java this prefix owed: `BssPerkDonateProcessor`, the monolith's
`PlayerSucceedDonatePerkEventListener`. `DonateService.getDonateProcessor` throws
`IllegalStateException("No donate processor found for %s")` when nothing claims a product, and
`SimulatorModule` registers eleven processors of which **none** claims a perk name — so a purchase of
`double_pollen` was billed, merged into `purchasedDonate`, and then thrown. The player was charged
and told the item could not be issued, and the perk did not arrive until they reconnected.

### `vip-perk` and `cargo-module` are the two that are not the monolith's

They fail in opposite ways, which is why neither can be left to a later wave.

- **`vip-perk` (`type: vip-perk`) is loud.** `PerkService`'s second built-in provider is
  `gameObjectService.create("vip-perk")`, and `GameObjectService` keys `allDefinitions` by
  `GameObjectDefinition#getName()` — **not** by type. So the entry has to be *named* `vip-perk`.
  Without it `requireDefinition` throws on every VIP login, and the initializer calls
  `initializePerks` on *every* login. It is `VipPerkDefinition` rather than a `PerkDefinition`
  because that is the one subtype `PerkDefinition`'s `@JsonSubTypes` declares, and because
  `PerkService` calls `VipPerk#setEndTime` on the result.
- **`cargo-module` is louder, because it is silent.** `SimulatorPlayerService.initializeInventory`
  reads `hasPerk(CargoModuleDonateProcessor.ID)` — the literal `"cargo-module"` — and merges
  `PlayerConfig.cargoModuleLimits` into the inventory limits when it is true. A missing definition is
  not an error anywhere: the branch is simply never taken, the extra slots are never granted, and
  nothing logs.

`cargo-module` is the platform's **collapsed** form of the monolith's two storage perks
(`amulet-storage`, 50 amulet slots, and `modifier-storage`, 300 modifier slots, both read at limit
time in the monolith's `ItemService`). Both monolith names are *also* declared, because the Wave 3
donate menu sells them by id. The 50 and the 300 themselves belong in
`simulator.player.cargoModuleLimits`, which is `simulator.yml`'s prefix and the **item wave's** half,
not this file's. So `cargo-module` is reachable today and grants nothing, and that is a stated gap.

### Nothing here grants a stat, and nothing here could

`javap -p` on the resolved `dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT` jar (sha1-prefix
`596a1ccc0cdd859378734bd856b4a095fae2498b`) shows `PerkDefinition` with exactly four declared fields
— `name`, `displayName`, `description`, `textureDisplay` — and `VipPerkDefinition` adding none. So
`simulator.perk` cannot hide a `Stat.canMerge` type mismatch, and it must **not** be added to
`ConfigResourcesTest.STAT_REFERENCING_PREFIXES`: that test fails any listed prefix from which it
collects zero references, so listing a prefix that grants no stat breaks the guard rather than
strengthening it. `BssShopTest.perkDefinitionsGrantNoStatAndSoCannotHideAMismatch` is the existing
reflection sweep; `BssPerkWiringTest.aPerkGrantsNoStatEvenThroughItsSuperclass` is the wider one,
which walks the class hierarchy and asserts the prefix's absence from the guard's list as a value.

The consequence for the port is the load-bearing one: **every perk effect in the monolith was applied
at a call site, as a multiplier chosen in Java** — never as a config value, because the bean cannot
hold one. The monolith's `4D` for `double_pollen` (`ServerBeeGatherHandler`) and its `4D` for
`honey_speed` (`PollenConversionService`) are `BssPerk` constants; `speed-walk`'s `1.15` has no
application site here at all, because the monolith applied it in a `User.getWalkSpeed()` override
this port has no counterpart for. No number in this file is one the game reads.

### The text contradicts the code, and both are carried as the monolith had them

The monolith's own localisation — `localization/item/perk/en_US.json`, its only perk localisation —
calls `honey_speed` "в 2 раза" and names `double_pollen` "Двойная пыльца", while the code it shipped
multiplied **both** by 4. The names and the descriptions below are the monolith's, verbatim; the 4 is
the monolith's code, verbatim. One of the two is a balance or copy decision for a human and this port
does not get to pick which, so the contradiction is recorded rather than resolved.

The `§cДействует до конца текущего сезона` line every one of those descriptions ended with is the
one thing that did **not** survive. A platform `Perk` has a single `description` String and no
per-perk expiry field; `getExtraDescription()` exists only on `VipPerk`, whose expiry the platform
computes from `vipEndTime`. There is no season subsystem here to date an expiry against, so the line
would have been a promise nothing could keep.

## `simulator.beeswarm.ability.*` — 35 abilities in 18 prefixes, and the subsystem that does not exist yet

All 35 of the monolith's ability entries, from its sixteen files under `beeswarm/bee/ability/`,
across **eighteen** prefixes — one per kind of ability.

### Nothing on this platform can produce an ability, and the file is still worth having

The whole of the monolith's ability lifecycle was a token. `ServerBeeAbilityHandler.getToken` built
an `AbstractToken` per flight, the bee flew to it, `spawnToken` handed it to `TokenService`, and
`TokenService.tick` resolved it to a player by intersecting `net.minecraft.server.v1_12_R1
.AxisAlignedBB`s and fired `UserCollectTokenEvent` to one of **eighteen** listeners, each of which
did `instanceof <SomeAbility>` and applied the effect.

**The token half of that is ported** — `dev.matswuuu.simulator.beeswarm.token.BssToken`,
`TokenService`, `CollectedToken` and `TokensRemovePayload` — and three of the five blockers below
are gone with it:

- `AbstractToken.getBoundingBox()` and the `PlayerUtil.getEntity(player).boundingBox` intersection
  are the monolith's own NMS wrappers, `sprukkit`'s, over a 1.12.2 server. `BssToken.intersects(V3)`
  writes the same two boxes out in `double`s: the monolith's `side = 0.5` token box, and Bukkit's
  0.6 × 1.8 standing-player box. The tick's world filter moved from a Bukkit `World` identity to a
  `SimulatorWorld` id, which is the identity `EnemyMobService` and `HiveZone` already use.
- `TokenService` no longer needs `GamePlayerService`, `MessageService` or `SchedulerService`. It takes
  two player-resolution functions and a clock parameter, and **`UserCollectTokenEvent` is not
  reproduced**: `collect`, `collectAll` and `tick` *return* what they collected and `CollectedToken`
  is the record the sixteen ability listeners will be handed. (`EventService` is a scheduled arena
  lifecycle, not a bus, and reintroducing one inside `token/` would add a second, invisible way for
  income to be lost.)
- `bss:tokens-remove` was already on `BssChannel` and needed no addition; `TokenService`
  `.removeClientTokens` sends it for the one caller that had to be told — triangulation — because a
  proximity collection is already known to the client, which ran the same intersection itself.

**What still blocks a producer**, and none of it is the token: three steps of `getToken`, and one
thing a collect listener would need that is not one of the eight above:

- `User.getTargetMobs()`, which `getAbilityType` reads to choose `ATTACK` over `POLLEN`, is the mob
  system, and "which field is the player standing in" is not a notion this port has.
- The passability ray-trace behind the `ATTACK` area scan needs the NMS `World`.
- `Field.getRandomFlowerBlock()`, which the beam-storm listener needs to pick where to pay, is not
  ported and `field/` is frozen.
- `beeType.yml` — which is where a bee's ability slots (`AbilitySlot`: `probability`, `gifted`)
  come from — is `simulator.beeswarm.bee`, still `deferred`.

So `ServerBeeAbilityHandler` is **not** registered, and `TokenService` is a statement with no
assignment in `registerBeans()` and no scheduled sweep — a 1.25 Hz walk over an always-empty registry
is a Bukkit task that can never do anything. `BeeAbilityHandler` — the chain contract, its
`Integer.MAX_VALUE - 2` priority and its `handle` shape — is ported and nothing constructs it,
because a bee that left the swarm for a point in the field and arrived at a token nothing collects
would cost a player their formation and their pollen trip once every 10–45 seconds and pay nothing
for it. `BssAbilityWiringTest.theCompositionRootRegistersNoAbilityHandler` and
`BssTokenWiringTest.noAbilityHandlerIsRegisteredBecauseNothingProducesTheFirstToken` pin that.

What the file buys today is that 35 abilities, 37 buffs and six derived arithmetic methods **bind,
validate and are type-checked against `simulator.stat` at boot**, where before this wave the prefix
was `deferred` and nothing looked at them at all.

### One prefix per kind, and why not one

`ConfigurationService.registerConfig` takes a `(class, prefix)` pair, so a prefix binds exactly one
shape, and the eighteen kinds have eighteen genuinely different shapes (`BeamStorm` is `(int, int)`,
`Glob` is `(int)`, `BearMorphAbility` is `(String, Map<String, Stat>)`, `EasterBunnyAbility` is a
list of bunny records). One bean carrying every field as optional would have let `radius` be a legal
field on a heart-wave. The alternative — one bean holding a polymorphic `List<AbstractAbility>` —
needs `@JsonTypeInfo` and `@JsonSubTypes`, which live in `com.fasterxml.jackson.annotation` **even in
Jackson 3**; `AGENTS.md` forbids that package, the `:plugin` shadow jar relocates it, and
`ru.cristalix.core:bukkit-api` may not go on the test classpath precisely because it bundles a
pre-2.12 copy of those annotations.

So `class:` is gone from every entry and the **class is the prefix**: `simulator.beeswarm.ability.bomb`
binds a `BombConfig` and nothing else. The monolith read `class:` with `Class.forName` and threw on a
typo at boot, but a *missing* `class:` key returned `null` and the ability vanished silently; a wrong
kind here is a bind failure at `reload()`.

### The four-file collision, split four ways

`bearMorph.yml`, `bomb.yml`, `boost.yml` and `vicious.yml` **all** declared the bare
`hive.bee.abilities`, so the merged tree kept whichever bound last and three of the four families
were unreachable. `tools/migrate-configs` could only reserve one `simulator.beeswarm.ability` for
them. The other twelve prefixes are the ones it had already reserved, verbatim; these six are the
split. It is the same fix `BssArmorConfig` applied to `item.shopItem.armor.bag.list`.

### Thirty buffs are retyped, and one stat type could not have been carried over at all

`Stat.canMerge` compares `getClass()`, so a `PercentStat` offered to a stat the player's registry
holds as a `FlatStat` is skipped with no exception and no log. In `simulator.beeswarm.ability.*` that
is **every** buff the monolith typed `percentage` on an amount:

| buff | monolith | here | buffs affected |
|---|---|---|---|
| `POLLEN`, `BEE_POLLEN`, `TOOL_POLLEN`, `BOMB_POLLEN`, `BEE_ATTACK`, `HONEY_PER_POLLEN` | `percentage` | `flat` | 14 bear + 6 bomb + 4 boost + 4 bunny + 1 mark = 29 |
| `DEFENSE` | `progressive` | `percent` | 1 — 30 retyped in all, out of 37 |

`DEFENSE` is the awkward one: `progressive` **does not bind from YAML at all** —
`StatDefinitionMixin` hardcodes its own `@JsonSubTypes` and never consults `Stat.REGISTRY`, which is
what `ProgressiveStatDefinition`'s javadoc has been saying since Task 4. It could not have been
carried over under any type. `MOVE_SPEED`, `CRITICAL_CHANCE`, `CRITICAL_POWER`, `LOOT_LUCK`,
`INSTANT_CONVERSION` and `INSTANT_BOMB_CONVERSION` were already `percentage` in the monolith and are
`percent` here, and are unchanged.

The five prefixes that grant a stat are in `ConfigResourcesTest`'s `STAT_REFERENCING_PREFIXES`
(`bear-morph`, `bomb`, `boost`, `easter-bunny`, `pollen-mark`); the thirteen that grant none are not,
because the guard now **fails** a listed prefix it finds no `Stat` in.

### `bearMorph.yml` is the only file that used `multiplier`, and a `multiplier` does not exist here

The monolith's `Stat` had `value` plus a separate `multiplier` (default `1`, and `setMultiplier`
clamps it to `>= 1`), and `StatUtil.merge` did **both** `playerStat.sum(stat.value * stat.multiplier *
m)` and `playerStat.addMultiplier(stat.multiplier)`. This platform's `Stat` has only `value`, and both
`PercentStat.merge` and `FlatStat.merge` **add**. So every one of the fifteen bear buffs became
`defaultValue * (m - 1)` — the same "minus 1.0 because the monolith multiplied and this platform
adds" the booster slice applied:

```
POLLEN            m=2    default 1.0 -> flat    1.0     (1.0 -> 2.0)
BEE_POLLEN        m=2    default 1.0 -> flat    1.0
TOOL_POLLEN       m=2    default 1.0 -> flat    1.0
BOMB_POLLEN       m=2    default 1.0 -> flat    1.0
BEE_ATTACK        m=2    default 1.0 -> flat    1.0
POLLEN            m=2.5  default 1.0 -> flat    1.5     (science bear)
MOVE_SPEED        m=1.07 default 0.3 -> percent 0.021
DEFENSE           m=1.5  default 0.0 -> percent 0.0     <- dead in the monolith too
CRITICAL_CHANCE   m=1.1  default 0.0 -> percent 0.0     <- dead in the monolith too
CRITICAL_POWER    m=2    default 0.0 -> percent 0.0     <- dead in the monolith too
INSTANT_CONVERSION     m=1.1 default 0.0 -> percent 0.0
INSTANT_BOMB_CONVERSION m=1.1 default 0.0 -> percent 0.0
```

**Five of the fifteen are zero, and they were zero in the monolith too.** The monolith's merge does
`sum(0 * m) = 0` and then raises the player's own multiplier, and a stat whose `value` is `0` stays
`0` however many times its multiplier is raised. They are carried as `0.0` rather than dropped,
because a table that silently omits five buffs is worse than one that shows five zeroes — and
`AbilityCatalogueTest.everyMultiplierBuffIsItsDefaultScaledByTheMonolithsMultiplier` pins the whole
table, so a balance pass cannot quietly edit one.

**The conversion is exact only at the stat's declared default**, and that is a balance-visible
decision rather than a transcription detail. `x2` is a *relative* bonus and this platform's stats are
*absolute*: a player already holding twice the default `POLLEN` from an amulet receives the same
`+1.0` the fresh player does rather than another doubling. Every bear declares `maxAmount: 1`, so the
bears do not stack with each other; they compose with other sources differently. If that is not the
intent, the fix is a `StatProvider`-level rescale (the shape `BssAmulet#rescale` already uses) and
not a bigger number here.

### `festive-gift` is the nineteenth class and it is absent on purpose

The monolith's `FestiveGift` — `players: int` and `items: Map<String, Integer>`, handing items to the
N players nearest the token — has **no YAML file anywhere in its tree**: no `festiveGift.yml`, and
nothing in the sixteen files names the key. There are no values to migrate, and inventing some would
be inventing balance. Writing the class without the values would have been a shape with no data and
no caller, so there is no `FestiveGift` class and no `festive-gift` prefix. Eighteen and 35 are the
numbers this slice owes, and `AbilityCatalogueTest` pins both.

### Four abilities are declared and granted to no bee

`ice-blast`, `soul-ascender`, `soul-reaper` and `water` are configured, bound, indexable and
**never selectable**: `beeType.yml` names thirty-one abilities and not these four.
`AbilityService.select` only reaches an ability through a bee's slot, so they are catalogue entries
nothing points at until that file lands and changes. They are ported because dropping them would
make the catalogued set differ from the monolith's in a way nothing could see.

### Two numbers that are wrong, and are kept

`water`'s `duration: 10000` is the monolith's own number in the wrong unit — every other ability's
duration is seconds (`4`, `15`, `45`), and `AbstractAbility.getDuration0()` turned `10000` into
`10000 * 1000` ms, a hundred minutes. Either the author meant milliseconds and wrote a seconds field,
or a water ability really does last a hundred minutes, and **nothing in this repository can tell
which**. So it is carried verbatim, `WaterAbility`'s javadoc says why, and
`AbilityCatalogueTest.watersDurationIsTheMonolithsAndNotACorrection` is what stops somebody "fixing"
it silently.

`soul-reaper` is an `AbstractBoostAbility` that declares **neither `buffs` nor `maxAmount`** — the
reward for completing the soul was "get the token", and the buff was never filled in on either side.
Both fields are the monolith's Java defaults (an empty map and `0`), kept. Its prefix is deliberately
**not** in `STAT_REFERENCING_PREFIXES` for exactly that reason.

### What is *not* here yet

Everything in "Nothing on this platform can produce an ability" above, plus:

- **`AbilityService.createToken`.** It built a `Location`, added the player to
  `ability.getAvailablePlayers()` and pushed `HIVE_BEE_TOKEN_SPAWN`. The channel **is** on
  `BssChannel` already and stays frozen, and so does the token — **until this slice, which is where
  it landed.** `BssToken.ability(name, worldId, position, playerId, spawnTime)` builds the state
  `createToken` used to mutate onto the definition, and `TokenService.spawn` puts it in the world.
  What is deliberately **not** ported is the mutation itself and the push: one shared definition per
  catalogue entry is this platform's shape, so a position on an ability would let one player's bee
  move every other player's token, and the push's only caller is the un-registered
  `ServerBeeAbilityHandler`. When that handler is written it builds the token, and the client is
  told about it there.
- **The per-bee ability map.** The monolith copied `probability` and `gifted` onto a fresh ability
  instance per bee (`AbilityService.createAbility` overwrote them after deserialising). Here one
  definition is shared and the bee-side pair is `AbilitySlot`, so a `Stat` is not shared between two
  bees' buffs. `AbilityService.select(slots, type, beeGifted)` takes it as parameters because
  `BeeEntry` has `type`, `level` and `bond` and no abilities.
- **The client half.** `ClientBeeAbilityHandler`, `BeamStormManager`, `SpawnBeeAbilityListener`,
  `MarkLinkRenderer`, `MarkZone` and the eighteen activate listeners are all `mod`-module or
  `beeswarm-mod-ui` code, and the `mod` module has no bee code in this port.

## `simulator.resource` — the currency, and why it is two resources

`honey` is the **balance**: what the player has, what the shop spends
(`ShopProductDefinition.price` is a map of resource names, and `SimulatorPlayerService.takeItems`
subtracts), and what a `resource` quest requirement reading "have N honey" sees.
`honey-earned` is the **counter**: every honey this player has ever been paid, which nothing ever
subtracts from.

**There is no third option, and the platform does not offer one.** A `ResourceRequirement` reads a
*balance* — `ResourceRequirementHandler.getCompleted` is
`target.getResource(name).map(GameResource::getValue)` — and the monolith's counter for the same
number accumulated, because `UserCompleteTaskEvent(MAKE_HONEY, honey)` only ever went up. On one
store, the first purchase at the shop makes a completed "make ten honey" quest incomplete again.
`GameResourceDefinition` carries no monotonic flag, and of the thirteen
`dev.matswuuu.simulator.requirement.config.Requirement` subtypes only `ResourceRequirement` reads a
resource at all, so a `MAKE_HONEY` line **must** name a resource nothing ever subtracts from.

The shipped `battlePass.yml` makes the shape visible: its `bp-daily-collect` requirement is
`type: resource, resourceName: honey, value: 1000`, which is a balance requirement and is correct as
one. It is `simulator.quest`'s tree that will need a `honey-earned` line, and that is the quest
wave's file.

### The balance used to be stored twice, and the shop is what stopped it

Until this wave `BeeSwarmPlayer` carried a `double honey` field **and** the platform's inventory
document carried a `honey` `GameResource`, and `CollectionProgressBridgeTest` pinned that they agreed.
A shop can only spend a balance the platform can see, so the field is gone:
`BeeSwarmPlayer.getHoney()` and `setHoney(double)` are now views onto the resource, and
`BeeSwarmPlayerDocument` no longer declares a `honey` field at all. The accessors were kept rather
than the two pay sites rewritten, because both live in `user/PollenManager` and
`hive/PollenConversionService`, which this wave may not edit.

`CollectionProgressBridge` credits the **counter** now, not the balance — crediting both would have
paid every collection twice, silently, the day the two stores became one store. That is the whole
reason the bridge and the pay site can no longer each touch the same resource, and it is worth
naming because the alternative is invisible: no exception, no log, and a player's balance at double
the rate the leaderboard reports.

`CollectionProgressBridgeTest.honeyHasOneStoreAndACounterBesideIt` replaces the old
"they never diverge" test, which the previous revision of this README predicted would fail — and did,
because a claim that two stores agree becomes a tautology once they are one store. The replacement
makes three claims that were not checkable before: the document declares no `honey` field, the
balance and the counter hold the same number after a collection, and **spending the balance leaves the
counter alone**.

## `simulator.quest` — two nodes, three working links and two that do not

The quest prefix is not a placeholder any more, and not a port of the monolith's tree either. It is
the smallest tree that exercises the platform's whole quest engine, and it is two nodes wide for a
reason worth stating precisely.

### What the platform owns, and it is nearly everything

Thirty-five of the monolith's thirty-eight quest classes are `dev.matswuuu.simulator.quest` itself:
`QuestService`, `QuestMenu`, `QuestData`, `PlayerQuestStore`, `QuestHudProvider`, `QuestCommand`,
`ClaimQuestPayloadListener`, `PlayerFlexibleNpcInteractQuestEventListener`,
`QuestRequirementContext`, `QuestRequirementDelegateListener`, the persistent pair, and the whole of
`quest.config`. `SimulatorModule` builds them, registers the command and the NPC listener, and runs
`hudService.updateHud()` every twenty ticks — which is the monolith's `QuestUpdateProgressScheduled`,
already scheduled. `BssQuestSystemTest.theWholeFamilyStaysAbsentFromThisRepository` pins all
thirty-eight paths absent so a later slice cannot reintroduce one by judgement.

Three links work, and `BssQuestSystemTest` drives all three against the **shipped** file through the
platform's own `QuestService`: a quest is **offered** (`QuestService.claim`, which the platform's
`ClaimQuestPayloadListener` calls on `sim:quest-claim`), its **progress advances** (the `honey`
resource, read by `ResourceRequirementHandler` through a `QuestRequirementContext`), and it
**completes** (`QuestService.isCompleted`). The `parents` edge is exercised too, which is what the
second node was added for, and a below-threshold/above-threshold pair makes "completed" a claim about
the boundary rather than about honey arriving at all.

### Two links that do not work, and neither is a config mistake

**Nothing turns a completed quest in, so nothing is ever paid.** No class in the resolved jar that
references `RewardService` calls `reward(` on behalf of a quest — there are exactly four callers and
they are `GuideService`, `RebirthService`, `TalentService` and `BattlePassRewardEventListener`. And
`QuestService` has no `complete`, `finish` or `turnIn`; its whole public surface is ten methods, listed
in the test. `QuestData` has no state field, so there is nowhere for a completed-but-unclaimed flag to
live. The monolith's counterpart was `QuestService.finishQuest` and the two files that depend on it —
`CompleteQuestCommand` and `UserEndQuestEvent` — are the two of the thirty-eight that are neither
ported nor superseded, because porting either would be porting a call to nothing.

**The trigger was deliberately not invented here.** The monolith paid on a click of a quest-giver NPC,
and `PlayerFlexibleNpcInteractQuestEventListener` already owns that event (it reads NPC metadata
`questMenu` and `questBranch` — note the keys differ from the monolith's `quest-giver`) and opens the
menu for it, so a second listener would answer every NPC click. A scheduled sweep would be a different
product: the monolith paid on a timer only for a player holding the `AUTO_QUEST` perk. And the
platform is actively building this subsystem — it added `QuestService` to the initializer's
constructor during the quest slice's own session — so a game-side finisher racing an upstream one is
how a reward gets paid twice. **Escalated as a design decision.**

**Both rewards pay nothing anyway**, which is the reward slice's finding landing here: two of the six
`type: stat` rows with a `0: return` handler are the two on this tree. A `type: game-object` row with
a real item name is the fix, and
`BssQuestSystemTest.theShippedTreeGrantsNothingBecauseBothOfItsRewardsAreStatRewards` fails on
exactly that edit.

### The monolith's 61-node tree stays deferred, and one platform gap closed

The nine `configs/beeswarm/quest/*.yml` files hold 61 quest nodes using exactly five requirement kinds
— `COLLECT_ABILITY`, `COLLECT_ANY_POLLEN_FROM_FIELD`, `FEED_TREAT_TO_BEE`, `KILL_MOB`,
`RAISE_BEE_LEVEL`. **None of the five is expressible.** Of the monolith's 26 `QuestRequirement`
values, two have any platform form at all (`MAKE_HONEY` as `type: resource` naming
`CollectionProgressBridge.HONEY_EARNED_RESOURCE`, and `COMPLETE_QUEST`), because the platform declares
thirteen `Requirement` subtypes and every one is named for a platform subsystem rather than for a bee.
The other twenty-four are named in the test class's javadoc. Porting the tree would have produced 61
permanently incomplete nodes, so the prefix stays `deferred | 2`.

`COMPLETE_QUEST` is the one of the two that looks wired and is not: it has a registered handler and
**no registered listener**, and the handler does not read the quest store — it inherits `getCompleted`
from `AbstractRequirementHandler`, which reads whichever store the *context* names. So a quest asking
for a completed quest reports zero forever.
`BssQuestSystemTest.aCompleteQuestRequirementStillHasNoProducer` asserts that, as a canary that fails
the day a producer is registered.

**What did close is the one the previous revision of this file got wrong.** Three places — this
README's badge section, `CollectionProgressBridge`'s class comment and `configs/quest.yml`'s header —
said that the platform ships no `QuestRequirementDelegateListener` and that nothing anywhere writes
`QuestData.requirementsProgress`. That was true of every build resolved before the quest slice and is
**false now**: `SimulatorModule.preInit()` builds one and hands it to the `GuideShop`, `OpenLootBox`,
`GuideAwake`, `TeleportToWorld`, `JoinEvent` and `Reborn` listeners, and registers
`QuestRequirementContext.HANDLER` as the delegate of the six matching handlers. So the eleven
progress-incremented requirement types do move a quest now, and
`BssQuestSystemTest.aProgressIncrementedRequirementNowMovesAQuest` drives the whole chain — listener,
delegate, progress store, `isCompleted` — and fails if it stops.

What did **not** change is why this tree is still two nodes wide: a progress-incremented requirement
needs a pay site that calls `callListeners`, and none of those six is a place a bee collects pollen.

## Task 31 — item modifiers and modifier crates

Two prefixes, and the interesting fact about both is that **neither one is a list of entries in a
file**. Each ships its data and its generator's inputs, and the definitions are computed.

### `modifier.yml` — 321 definitions, 320 of them generated

The monolith generated these too. `ItemModifierConfiguration` held `colors` (8), `gems` (8) and
`ModifierRarity.values()` (5), and its `@PostConstruct` walked the cross product —
`log.info("Created {} modifiers properties", colors.size() * gems.size() * rarities.length)` — with a
`rarity-multiplier` of `1 + rarityMultiplier * ordinal` scaling each colour's stat ranges. The YAML
carried 48 stat ranges, five upgrade tables and a passive table; it did not carry 320 entries.
`BssModifierConfig.getDefinitions()` is that `@PostConstruct`, and `GameObjectService.cacheConfig`
calls it on every register **and on every `/sim reload`**, so a changed range reaches every
modifier without a restart.

**The names are the monolith's `ItemModifier.id`, not its `ItemModifier.name`.** The monolith built
five definitions per (colour, gem) pair that all *shared* a `name` of `<colour>-<gem>` and were
told apart by a separate `id` of `<colour>-<gem>-<rarity>` — which is exactly what
`createBaseModifier` stamped onto the instance. That is not portable: `GameObjectService.cacheConfig`
keys every definition by `getName()` across all configs and throws on a duplicate, so 64 shared names
is a boot failure. Every definition here is named with the id, which is also what
`ItemModifierConfiguration.getDefinition(id)` resolved, so no other lookup changes.

**`amount` + `stats` became one `StatRangeSet`, and that is not a consolidation.** The monolith's
`createModifier` drew `amount.getRandom()`, copied `stats` into a list, `Collections.shuffle`d it
and walked it taking `amount` entries; and `StatRangeSet.random()` — read out of the **resolved
jar** with `javap -c`, because simulator-core's source tree has diverged from what it publishes (its
`StatRange` still has `displayName` and `textureDisplay` fields the published one does not) — is
`count.random()`, then `new ArrayList<>(stats)`, then `Collections.shuffle`, then
`subList(0, count).map(StatRange::random)`. Same operations, same order, same distribution. So the
roll *is* `statRangeSet.random()` and no slice before this one ever needed to write one.

**21 more stat names had to be retyped, and this is the same silent trap as slices 1, 2, 4, 8 and
11.** The monolith declared all 46 of its ranges `type: percentage` except the two `countable` ones.
`simulator.stat` declares nineteen of them `flat` because they are amounts — `RED_POLLEN`,
`FLAME_POLLEN`, `BEE_RED_ATTACK`, `RED_FIELD_CAPACITY`, `BOND_TREATS`, `BLUE_POLLEN`,
`BUBBLE_POLLEN`, `BEE_BLUE_ATTACK`, `BLUE_FIELD_CAPACITY`, `TOOL_POLLEN`, `POLLEN`, `BOMB_POLLEN`,
`HONEY_PER_POLLEN`, `BEE_POLLEN`, `BEE_ATTACK`, `WHITE_POLLEN`, `GOO`, `BEE_COLORLESS_ATTACK` and
`WHITE_FIELD_CAPACITY` — plus `PATCHES_COLLECT` and `CAPACITY`, which were `countable` and became
`flat`. Carried as the monolith had them they would have bound, validated and **granted nothing**:
`Stat.canMerge` compares `getClass()` and `PercentStatRange.supports()` insists on
`PercentStat.class`, so a mismatch is dropped with no exception and no log. The prefix is in
`ConfigResourcesTest.STAT_REFERENCING_PREFIXES`, and that prefix is the one the guard most needed to
see — a generated table is exactly the shape that can go invisible without any error, because nothing
about it is written in the YAML a reader would check.

Two smaller re-keyings: `stats` per colour became `statRanges`, because
`StatItemModifierDefinition` has a `statRangeSet.stats` of its own; and `passives` is a
`Set<PassiveAbility>` in the monolith and a **list of opaque ids** here, because that enum belongs to
a passive subsystem this project has not ported and `EquipableItem.PASSIVE_COUNT` has nothing to
read. `targetType` is dropped outright — it was commented out at all three ends in the monolith.

**The upgrade tables are carried and not charged, and that is a refusal rather than a gap.**
`upgradeItems` names `strawberry`, `gumdrops`, `royal-jelly`, `stinger`, `magic-bean`, `glitter` —
`GameObject`s. `SimulatorPlayerService.hasEnoughItems(SimulatorPlayer, Map<String, ? extends Number>)`
calls `requireResource(key)`, so that overload is a **currency** API and would throw
`IllegalStateException` for an undeclared resource name; `SimulatorPlayerInventory.addItem` and
`removeItem` are package-private; and `takeItem(GameObject)` removes a whole object. So there is no
way to spend three of a stack, and `BssModifierService.upgrade` **refuses every shipped rarity with
one `error` naming the rarity, its items and the missing API** rather than charging the honey half
alone — which would have made a level cost a twentieth of what the balance says. `exchange` is not
written at all: every `change-reward` entry is `stardust`, which is neither a ported `GameObject` nor
a `simulator.resource`, so the payout has nowhere to go. Both tables stay in the file because they
are balance data and the wave that adds an amount-based item API (and the stardust wave) is where
they become spendable — exactly as `amulet.yml` treats `stardustAmount`.

### `lootboxModifier.yml` — 40 crates, and why it is not `simulator.lootBox`

**The platform owns the lootbox subsystem, and none of it is reimplemented.**
`dev.matswuuu.simulator.lootbox.LootBoxService` is 289 lines of resolved bytecode.
`ModifierLootboxHandler` picks its winner with `dev.matswuuu.simulator.util.WeightedRandomPicker` —
**the same class `LootBoxService.roll` constructs** — and grants through `gameObjectService.create`,
which is what `roll` does with its winner. What is deliberately not borrowed is `roll`'s currency
charge and `OpenLootBoxRequirement`: a crate is paid for by holding it.

**But the platform's crate is a WORLD BLOCK, and this game's is an inventory item.**
`initializeLootBox` calls `worldService.requireLocation(location)`, which resolves a `WorldPoint`
baked into a world map, then sets the block to `BARRIER`, spawns an invisible `ArmorStand` and
requires a Wada `WorldText` by key — throwing `IllegalStateException("No world text found for key:
%s")` without one. Neither the point nor the text is declarable from this repository:
`configs/world.yml` has no `locations` tree and `WorldConfig` carries only `startingWorldId`,
`worlds` and `entityGroups`. Forty missing map points is forty throws inside
`SimulatorModule.preInit()`. The monolith's crate had exactly one entry point,
`PlayerUseLootboxEventListener`, a listener on `UserActivateUsableItemEvent<LootboxItem>` — which
the platform replaced with `UseItemHandler`, and which this project registers a subclass of on the
platform's own hard-coded `sim:use-item` channel. So `simulator.lootBox` keeps its one placeholder
crate, which needs a map point whoever builds the apiary map has to add, and the crates live here.

**The monolith's two nested draws are flattened into one, and it is exact rather than a
compromise.** It picked a gem and then picked a rarity, weighted independently, so
`P(gem, rarity) = P(gem) × P(rarity | crate)`. Here each crate holds one row per (gem, rarity) pair
at `gemWeight × rarityWeight`, and `WeightedRandomPicker` normalises by the total — the same joint
distribution sampled in one draw instead of two. A `common` crate is therefore 8 gems × 2 rarities =
16 rows, and it can hand out an **uncommon** modifier half the time, because the monolith's table
says `{COMMON: 0.8, UNCOMMON: 0.8}`. That is why `ModifierLootboxRarity` and `ModifierRarity` are
separate enums despite the overlapping names.

One bind consequence worth recording: the file's **outer** keys are lower case (`common:`) and its
**inner** ones are upper (`COMMON:`), and Jackson 3 resolves an enum map key by exact name — so
`Cannot deserialize Map key of type 'ModifierLootboxRarity' from String "common"` until one of the
two changes. Upper-casing the YAML was the smaller edit and the wrong one: these keys are data
copied from the monolith's file and the rest of it is verbatim for exactly that reason. So the outer
map is a `Map<String, …>` and `getDefinitions()` resolves each tier by name — which turns a typo
into a boot failure naming the missing tier rather than a crate that grants nothing.

### What this family still does not do

The upgrade cost is refused (above). The **menu** is not built: the monolith's `ItemModifierMenu`,
`ItemModificationMenu` and `ModifierChangeMenu` are `beeswarm-mod-ui` screens, and this project's
`mod` module is a twelve-line entrypoint that sends nothing. A crate therefore *is* reachable — a
client pressing "use" on one hits the platform's own channel and this server's listener — while
socketing and upgrading a modifier are reachable only from a service, because the payloads that
drove them were `bss:` client messages with no counterpart. `AttachedItemModifiers` carries seven
slots because the monolith's menu drew seven (`getModifierSlot(0)` … `getModifierSlot(6)`, index 6
the donate-gated extra), and nothing enforces the gate: `modifier-slot` is a Wave 3 donate product
this repo does not define, and a gate on a capability nothing can purchase is a gate that is always
closed.

## Task 34 — donate, and it was NOT config only

`simulator.donate`, 35 products at the monolith's own prices, and — unlike booster, shop and perk —
three processors of Java, because the platform ships eleven `DonateProcessor`s and **none of them
claimed 26 of the 37 products the monolith's own donate menu offered**.

### What the platform already owns, which is most of the subsystem

Forty-two files under `donate/` in the resolved `plugin-1.0.0-SNAPSHOT.jar` (sha1 `4212c715…`): the
`DonateService`, the `DonateProcessor` SPI, `PurchaseData`/`PurchaseStatus`, `DonateConfig` /
`DonateProductProperties` / `DonateBundle`, `SimulatorBalanceProvider`, five payload listeners, three
commands, and eleven processors. `ConfigModule` line 105 registers the prefix, `SimulatorModule`
builds the service and registers all eleven, and the menu, the invoice, the balance, the coupons and
the purchase pipeline are all simulator-core's. **Nothing in the pipeline needed porting and nothing
needed registering.** What the platform does not own is the catalogue and the three processors that
hand a product over.

### The hole was loud and free, which corrects the perk slice

`DonateService.getDonateProcessor` throws `IllegalStateException("No donate processor found for %s")`
when nothing claims a product, and in the **current** build it resolves the processor *before*
`invoiceService.bill`. `javap -c` off the resolved jar: `proceedPurchase(player, PurchaseData)` calls
`getDonateProcessor` at offset 3 and `invoiceService.bill` at 150, and `processPurchase` resolves it
at 19 and merges into `purchasedDonate` at 62 — the merge is *inside* the `try`, so it never
happens on the throwing path. So an unclaimed product threw out of
`BuyDonateProductPayloadListener.onMessage` with **nothing charged, nothing recorded, and no response
packet sent to the client**.

The perk slice recorded this as "billed, recorded, and then thrown away". That described the
`596a1ccc` build this project was on when it wrote that down; the pipeline was tightened since. The
defect was real and the fix was still owed — the products were unbuyable either way — but the cost
was a stack trace, not a charge. The comment in `BeeSwarmSimulatorModule.registerBeans()` says so.

### Three processors, and the dispatch rule that makes them safe

`DonateService.getDonateProcessor` is `donateProcessors.stream().filter(supports).findFirst()
.orElseThrow(...)` over a **`Set`** — a `HashSet`, so the order is not the registration order. Two
claimants make dispatch a coin flip, which is why `BssItemDonateProcessor.supports` excludes the
four definition families another processor already owns, each by that processor's own filter:

| Product | Category | Claimed by | Whose |
|---|---|---|---|
| `honey_speed`, `double_pollen`, `fast-mob-respawn-perk`, `speed-walk`, `auto-quest` | `GAME_ITEM` | `BssPerkDonateProcessor` | this repo, Task 25 |
| `magic-bean`, `night-bell`, `micro-converter` | `GAME_ITEM` | `BssItemDonateProcessor` | **this slice** |
| the eight `*-modifier-legendary-lootbox` | `GAME_ITEM` | `BssItemDonateProcessor` | **this slice** |
| `certain-egg-bear`, `-love`, `-easter` | `PET` | `BssCertainEggDonateProcessor` | **this slice** |
| `vip-p1d`, `vip-p7d`, `vip-p30d` | `SUBSCRIPTION` | `VipDonateProcessor` | the platform, keyed on `vip.yml` |
| the twelve `*-global-booster` / `*-local-booster` | `BOOSTER` | `BoosterDonateProcessor` | the platform |
| `honey` | `GAME_CURRENCY` | `BssHoneyDonateProcessor` | **this slice** |

`BssDonateWiringTest.everyProductIsClaimedByExactlyOneProcessor()` walks all 35 products against all
ten constructible processors and asserts exactly one claim each. The four that cannot be built on the
test classpath — `VipDonateProcessor` (its `VipService` needs `ru.cristalix.core.tab.ITabService`),
`BundleDonateProcessor` (`simulator.donate` declares no bundles), `LootBoxDonateProcessor` and
`EventDonateProcessor` (both key on prefixes this repository does not author) — are covered
structurally, each with the reason inline.

### Why the processors do not test `category`, although the monolith's did

Every monolith listener opened with `if (itemProperties.getCategory() != TransactionCategory.X)
return;`, and `DonateProductProperties.category` **is** a `ru.cristalix.core.invoice.TransactionCategory`
— the same enum the monolith used. So the rule is available… and unusable here: `bukkit-api` is a
**provided**-scope dependency, on this project's `compileClasspath` and absent from both
`runtimeClasspath` and the test classpath, where a standing constraint keeps it. A class naming it
cannot be loaded by a test, and an untested rule in an unordered set is exactly the hazard this
subsystem exists to remove. The three processors say the same thing by definition class instead, and
`BssHoneyDonateProcessor` narrows further to the one product — which is *narrower in the right
direction*: `stardust` was the monolith's other currency product, and a category-keyed rule would have
credited **honey** for a stardust purchase.

### `simulator.donate` cannot be bound in a test, and that shaped the whole test class

`ConfigResourcesTest.UNRESOLVABLE_ON_TEST_CLASSPATH` lists `simulator.donate` for the same reason,
so there is no `supplier(DonateConfig.class, …)` recipe. `DonateCatalogue` is the substitute: the
same fields with `category` relaxed to a `String`, bound through the platform's own
`ClasspathConfigProvider` and `platformConfigMapper()`. That is strictly more than a snakeyaml read —
it proves the file is under `configs/`, parses, is a shape the config layer accepts, and has field
names a real config bean declares.

**The one thing it cannot prove is that the category strings name members of the enum.** It is
checked by hand against `javap` on the resolved `bukkit-api` jar (twelve constants; the seven this
catalogue uses are all the monolith's own) and constrained by
`BssDonateWiringTest.everyCategoryIsAMonolithCategory()`, which permits exactly five and asserts all
five are used. And the constraint itself is asserted rather than commented:
`theProductBeanStillCannotBeLoadedHereAndThatIsWhatTheMirrorIsFor` fails if
`DonateProductProperties.class.getDeclaredFields()` ever stops throwing, and says exactly what to do
when it does.

### A global-state bug the suite caught, worth recording

`BssTestConfigs.withBalance` seeds only `honey`. A fixture that needs the honey processor also needs
`honey-earned`, because `CollectionProgressBridge.creditResource` logs-and-returns on an absent
resource. The first version of the seeding helper wrote `BigNumber.ZERO` — a **shared mutable
singleton** — into it, and `GameResource.setValue` keeps the reference, so the processor's own credit
mutated the constant in place and **21 tests across six classes** then read `10000` where they
expected `0`. `StatNormalizerClampTest.thePlatformsZeroConstantIsStillZero` is that test suite's own
canary for exactly this, and it is the only reason the bug was found in one run. Fixed with `new
BigNumber(0)`; recorded here because the trap is a live global in a `public static final`.

### The `cargo-module` gap is HALF closed, and the half is not this slice's

`simulator.player.cargoModuleLimits` now holds `{amulet: 50, stat-modifier: 300}` — the monolith's
`ItemService.getLimit` `donateAmount`, verbatim. And the arithmetic is the monolith's, because
`SimulatorPlayerService.initializeInventory` does
`limits.merge(key, cargoValue, Integer::sum)`.

**But `Map.merge` only ADDS where the base already declares the type, and
`inventoryBaseLimits` is still empty.** So a `cargo-module` holder's modifier limit rises from 50 to
300, while their amulet limit stays at 50 — arithmetically inert, because the bonus *equals* the
fallback. The base numbers are the monolith's own `item/item.yml`:
`limit: {stat-modifier: 150, amulet: 10}`, which would give 60 and 450.
`BssDonateWiringTest.theMergeAddsTheBonusToABaseLimitRatherThanReplacingIt` proves that with a
fixture-only config, so the item wave knows the fill is worth it.

It is **not** filled here, and the reason is a balance change rather than a port: the base table
governs the limit for *every* player including non-buyers, so setting it moves 50 amulets down to 10
for everyone. That is the monolith's balance, but it is the item family's call. The perk is
functional the moment the table has those two numbers, and it has no product — see below.

### Every exclusion, with its reason

Sixteen of the monolith's 62 products are not in `donate.yml`, and each is a name a reader can check
(`BssDonateWiringTest.everyExcludedProductIsAbsentAndThePlaceholderIsGone` asserts every absence):

| Excluded | Why |
|---|---|
| `apiary-upgrade` | the invented Wave 2 placeholder this file replaces |
| `modifier-slot` | a declared perk and **inert**: nothing reads it. `AttachedItemModifiers` carries seven modifier slots (index 6 was the donate-gated one) and its class comment says the gate needs the modifier menu, which is `beeswarm-mod-ui` screens this repository has no client for |
| `amulet-storage`, `modifier-storage` | declared perks and **inert**: the bonus is `cargo-module`'s, and `initializeInventory` reads `hasPerk("cargo-module")`. Both are functional now — `cargo-module` raises the modifier limit to 300 — but neither of the monolith's two names is what this platform tests |
| `cargo-module` | functional and **unpriced**. The monolith sold TWO storage products; this platform has ONE perk, and a price for the collapsed form is a commercial decision, not a port |
| `booster-global-pack`, `booster-local-pack` | a `DonateBoosterPackItem` holding a *list* of booster names. `BoosterDonateProcessor` grants one definition by id and has no list form; `DonateConfig.bundles` is the platform's list-shaped product, but a bundle expands to twelve purchases, which is a design question |
| `royal-jelly`, `ticket`, `loaded-dice`, `super-smoothie` | no `GameObject` of that name in this repository. The last two are `boostItem.yml` stat-boosters among the eleven unported craftable consumables |
| `stardust` | the exchange currency. `configs/` carries the exchange table and `simulator.resource` declares no such resource, so a `GAME_CURRENCY` product would credit the wrong balance. The stardust wave owns the resource |
| `amulet-restoration` | a service in the monolith — restoring an amulet — not an item |
| `donate-battle-pass`, `gift-donate-battle-pass`, `skip-battle-pass-level` | `BattlePassService.giftBattlePass(UUID)` sends `TryGiftBattlePassPayload` over the **tower socket**, keyed by a UUID, and is not a `DonateProcessor`; there is no entry point at all for the other two |

And the two files the tool classifies differently, because they answer different questions:
`sprukkit/core/donate.yml` is **`migrated`** and `sprukkit/wada/menu/donate-menu.yml` stays
**`deferred` with nothing carried** — the platform binds the whole menu
(`RequestDonateProductPayload`, `BuyDonateProductPayload`, `GetDonatePurchaseStatePayload`,
`DonateButton` are simulator-core's) and the price tiers it reads are the `price` map that migrated.
Marking the menu `dropped` would trip the tool's own value-leak guard on exactly the product ids and
prices the catalogue rule is supposed to carry, because the menu reaches them through Spring
placeholders (`${sprukkit.core.donate.items.honey_speed.price.1}`).

### One purchase proved end to end, and the one link that is not this repository's

`aBoughtPerkAndABoughtBoosterAreBothReal()` runs the platform's `BoosterDonateProcessor`, checks the
item lands in a real inventory as one merged stack of three — `setQuantity(count)`, which is exactly
why `BssItemDonateProcessor` refuses `BoosterItemDefinition` — and then feeds **that purchased
object's** stat to the platform's own `LocalStatBoosterHandler`, reaching `WHITE_POLLEN` 1.5 through
`BoosterStatProvider`.

The missing link is named rather than hidden: turning the item into a *running* booster is
`UseBoosterItemHandler` on `sim:use-item`, a client payload, and this repository's `mod` is a
twelve-line entrypoint that sends nothing. So a purchased booster sits in the inventory until a
client presses "use". That is the booster slice's recorded gap, unchanged. Every other family in the
catalogue is proved through its own path: `magic-bean` → a merged stack of ten,
`green-modifier-legendary-lootbox` → three, `certain-egg-love` → an egg object (and three, on the
non-`CountableItem` loop `BssEgg` needs), `honey` 10000 → the balance, the `honey-earned` counter and
the `TOTAL_HONEY` leaderboard, `double_pollen` → `hasPerk`.

## Task 32 — enemy mobs, and the finding that there is no source of them

`simulator.beeswarm.mob`, all nine of the monolith's `mob.enemy` entries from nine files, verbatim
in every number. One prefix, one bean (`EnemyMobConfiguration`) and one entry bean
(`BssEnemyMobDefinition`), and one flat rule in `tools/migrate-configs` that moves nine rows from
`deferred | later` to `partial | 3` without moving the prefix — which is the shape every rule has
taken, because the tool's `game_target()` already derived `simulator.beeswarm.mob` from `mob.enemy`
(a key whose value is a list, so `document_keys` collapsed it to `mob`).

### There is no source of mobs on this platform, and that is the finding

The monolith's chain is four links. This repository has the data for two of them.

1. **`EnemyMobConfiguration`** read `mob.enemy` and deserialised nine mobs onto each player's
   `User.mobs`. **Ported.**
2. **`AreaMobSpawnTask`** ran at 1 Hz and asked, per mob, whether the player was inside
   `mob.getSpawnArea()`. **The area resolves to nothing here.** The monolith's
   `BoundingBoxDeserializer` answered a name with a `FieldService` field if one existed and otherwise
   with a Wada world-object box, then grew it five blocks taller — and `configs/field.yml`'s own
   header says that the second of those "does not exist on this platform". **Since Task 43 all
   sixteen fields are ported, so all six of the nine mobs that name one now resolve against a real
   `FieldService` field** (`spider`, `mushroom`, `pineapple`, `blueflower`, `rose`, `cactus`); the
   other three (`cavebear`, `kingbeetle`, `stumpsnail`) still name boxes that nothing reads. The
   geometry those six resolve to is the placeholder cylinder, not the monolith's — see the
   `simulator.beeswarm.field` section above — so the column below is carried data against real
   fields rather than a resolved one.
3. **`EnemyMobService.getSpawnLocation`** read the map point `enemy-mob/<name>`. **Ported**, with the
   same "an absent point is a warning, not a boot failure" rule `hiveconvert` and `hiveslot` use. The
   platform has **no group-scoped point lookup**: verified in the resolved
   `dev.matswuuu.world:world:1.0.0-SNAPSHOT` jar, `BaseWorld.getPoints(String)` is `points.get(name)`
   (a group) while `findPoints(String group, String name)` — which `getPoint(group, name)` delegates
   to — walks *every* group and ignores its first argument, so the two-argument `getPoint` is a
   global name lookup and cannot express "the `enemy-mob` point called `spider%1`". The service reads
   the group itself and filters by name, which is both narrower and what the monolith meant.
4. **`AreaMobManager`** built an NMS `EntityMonster` subclass, targeted the player and added the mob
   to `User.targetMobs`. **Unported**, and `targetMobs` — the map `BeeAttackHandler` reads — is a
   transient list only this step ever populated.

So a bee on this platform has nothing to target, and **`ServerBeeAttackHandler` is not registered**.
`BeeAttackHandler` itself *is* ported: the chain contract at `Integer.MAX_VALUE - 1`, the three hooks,
the `<= 2.5` squared-distance hit and the "return the mob position even after attacking" rule that
makes a bee commit to one mob without a state flag. `HandlerPriorityTest` now pins all four chain
positions — hive/ability tie → attack → gather — and `BssEnemyMobWiringTest` pins that nothing
constructs a subclass.

The argument is the same one slice 7 made about the ability handler and it is worth stating precisely
because the two cases are *not* symmetric. A registered ability handler would have **claimed** every
bee every 10–45 seconds and delivered nothing: a measurable cost to a player's swarm formation and
pollen income. A registered attack handler would **decline** before touching a player, a position or
a stat, because `handle` reads the empty target map and returns `null`. Registering it would be inert —
which is still the wrong answer, because an inert service with no reader is the lie the composition
root exists to prevent. And it is not free of work: a `ServerBeeAttackHandler` needs a `CooldownService`
(the monolith's came from `sprukkit`, which is not a dependency here), the per-colour `BEE_*_ATTACK`
stats, a crit roll and an entity head rotation, none of which exists.

### Four keys are dropped, and the file does not carry them either

| Monolith key | Verdict | Why |
|---|---|---|
| `class:` | **dropped** | `Class.forName` over `TexturedEnemyEntity` / `BedrockEnemyEntity`, so Jackson could pick a subclass per entry and the entity's NBT could write *either* a Bedrock model path *or* a resource-pack texture. Those classes are link 4 above and do not exist here. The information `class:` selected is carried instead by `modelPath` and `texturePath`, and `BssEnemyMobDefinition.isBedrockModelled()` is the portable half of the same branch. A shipped config full of FQCNs naming classes that are not here is worse than neither key — it reads as a reference to something real. |
| `reward:` | **dropped** | The largest block in all nine files; `scorpion.yml` alone lists a hundred modifier rolls with a per-rarity weight table. `List<AbstractReward>` of `BATTLE_POINTS` leaderboard writes, item drops with `min`/`max`/`probability`, and `item-modifier` rolls. The payout side is `UserAttackEnemyMobEvent` → `UserDefeatEnemyMobEvent` → listeners, none ported, and nothing in this slice reads a reward. Same call `configs/bee.yml` made dropping `passives:`. |
| `honeyReward:` | **dropped** | Declared by exactly one mob (`scorpion`, `1000`). Grepping `e08774ee` for `honeyReward` returns this key and nothing that reads it. |
| `spawnArea:`, `boundingBox:`, `scale:` | **carried, read by nothing** | All three are consumed by links 2 and 4. `spawnArea` is the load-bearing one and is the paragraph above. |

The drop is asserted twice, and the second assertion is the one that matters: `EnemyMobConfiguration`
has no property for any of the three, and **Jackson 3 ignores unknown properties by default**, so had
`configs/mob.yml` kept them the file would have bound perfectly and ~900 lines of reward table would
have been discarded with no error anywhere.
`EnemyMobConfigTest.theThreeDroppedKeysAreAbsentFromTheShippedFileToo` reads the resource body with
whole-line comments stripped and fails if any of the three keys appears — and separately counts nine
`- name: '` entries, so the assertion cannot pass on an empty body.

### The one prefix the migration tool moved nine rows for, and the two it did not

`beeswarm/mob/ant.yml` (the ant family, key `mob.ant`) and
`beeswarm/mob/event/rogue-vicious-bee.yml` (key `beeswarm.mob.rogue-vicious-bee`) share the
directory and configure subsystems with no platform counterpart at all. A `_path_under("beeswarm/
mob/")` would have taken **eleven** files and been wrong about two, silently, because the generated
table would simply show them as partial. So the rule is a list of nine explicit paths, and
`test_the_mob_rule_moves_nine_files_and_not_the_two_that_share_their_directory` checks all nine by
name and both of the others by name.

### Three numbers the config holds and a reader would get wrong

- **`cavebear`'s health is 12959, not 12960.** `12 * 0.6` is `7.199999999999999` in binary floating
  point, so `(int)(1800 * that)` truncates one lower. It is the only shipped mob whose health is not
  the decimal-arithmetic answer, and `EnemyMobTest.healthIsTheTruncatedLevelScaledValue` pins it as a
  literal so a future "fix" to the constant has to change a named number.
- **`stumpsnail`'s health saturates at `Integer.MAX_VALUE`, not wraps negative.** Its
  `maxHealth: 2000000000` at level 6 gives a product of ~7.2e9, and Java's narrowing `double → int`
  conversion *saturates*. An earlier draft of the test asserted a wrap and failed, which is how the
  language rule got written down; it is also what the monolith got, same cast in the same language.
- **Six names carry a `%1` suffix and the lookup uses it.** `spider%1`, `ladybug%1`, `mantis%1`,
  `rhino_beetle%1`, `scorpion%1`, `werewolf%1` — and the map's `enemy-mob` point is named after the
  definition, so the map point is literally named `spider%1`. `EnemyMob.getOriginalName()` is the
  suffixed string for exactly that reason and `getName()` is the display form. The three names with
  no suffix are exactly the three bosses.

### `MOB_RESPAWN_TIME` became *required*, and it is read bare

`EnemyMobService.respawnCooldown` is `(long) (mob.getRespawnCooldown() * (1 - t))` where `t` is the
stat plus the perk's `0.15`. The stat was **declared** in `stat-monolith.yml` since Task 23 and
`flat` — the migration tool's `STAT_TYPE_OVERRIDES` retypes it from the monolith's `percentage` and
says why ("0 seconds, 1 treat — amounts, not fractions") — but it was not *required*, which is the
state that lets a regenerated generated-file lose a name silently. `BEE_STAT_CONSTANTS` and
`BeeStatNames.allRequired()` now carry it, so `ConfigResourcesTest.
everyRequiredStatNameIsDeclaredInSimulatorStat` fails the build if it disappears; proven by mutation.

It is read **bare**, like `CAPACITY_MULTIPLIER` and `CONVERT_RATE`: a value is a fraction *removed*,
so the shipped default of `0.0` is the full cooldown, and applying `1 + value` would double every
cooldown on a server where nobody bought the stat. There is deliberately **no clamp at zero** — a
value above 1 makes the product negative, and `(long)` keeps the sign, which every
`deathTime < now - cooldown` comparison reads as "due long ago".

One sub-millisecond divergence is recorded rather than hidden: `getStatValue` answers a `BigNumber`
and its `toDouble()` is a decimal round trip, so `new BigNumber(0.3).toDouble()` is `0.30000000000000004`.
Adding the perk gives `0.45000000000000007` where the monolith's pure-double arithmetic gives
`0.44999999999999996`; those straddle the truncation, so a stat of `0.3` with the perk is 23759999 ms
here against 23760000 ms in the monolith. On a twelve-hour cooldown that is nothing, and a
pure-double reimplementation would be off by a millisecond — which is why
`EnemyMobServiceTest` pins both the agreeing case (`0.25`) and the differing one (`0.3`).

### `simulator.beeswarm.mob` is deliberately **not** in `STAT_REFERENCING_PREFIXES`

`mob.yml` grants no stat: the monolith's `reward:` entries were leaderboard writes and item drops,
neither of which is a `Stat` or `StatRange` leaf, and the reward table is dropped here anyway. Listing
the prefix would make `statReferencesMatchTheDeclaredStatTypes` fail its own "0 references" assertion —
which is that guard working, not the guard being wrong. Proven both ways by mutation: adding the
prefix to the list fails the gate with the prefix named, and
`BssEnemyMobWiringTest.theMobPrefixGrantsNoStatAndSoIsNotInTheStatReferencingList` fails if it is
there.

## `simulator.beeswarm.challenge.ant` — 5 bands, 18 rows, and the reward that does not pay

Task 56. The thirteenth `deferred | later` file to land, and the one Task 37 refused by name when it
said `challenge/ant/` "does not exist here". It exists now: `AntChallengeService` runs a challenge's
rounds, its once-a-second sweep, its pollen progress and its reward band, and
`AntChallengePollenListener` is the fourth listener on `PollenManager`'s composed consumer.

Every number in the file is the monolith's own, out of
`e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/challenge/ant.yml`. Two re-keyings and
nothing else: `challenge.ant.duration: "5m"` becomes `PT5M` (Jackson reads `java.time.Duration` as
ISO-8601 and Spring's relaxed shorthand does not parse), and every row's `type:` is dropped — the
eighteen rows said `ITEM` or `AMULET` and **both are a `GameObject` here**, so there is nothing left
to select between, exactly as `configs/sprout.yml` dropped its own 297.

### The five amulet rows are written out even though they declared nothing

The monolith's amulet rows carry no `min`, no `max` and no `probability`. That is not an omission in
this file: `Reward.min` defaulted to `1`, and `AbstractReward.getProbability()` returned `1` for a
declared zero (`probability == 0 ? 1 : probability`). So `AntChallengeConfig` fills `1 / 1 / 1.0` and
the YAML writes all three out rather than leaning on the defaults — a row whose meaning depends on a
sentinel is worth writing down.

### **Two of the five bands pay, and three are refused whole**

Of the eighteen rows: the five ant amulets are real `GameObject`s (`configs/amulet.yml`),
`sunflower-seed` and `pineapple` are `BssTreat`s (`configs/treat.yml`), and **`stinger` is a monolith
`item.base.other` inventory entry that is not a `GameObject` in this build**. The `50`, `100` and `150`
bands each carry it, and `AntChallengeService.pay` refuses a whole band for one unknown name — the
same rule as `SproutService.pay` and `DispenserStructureService`, and for the same reason: a partial
payout is invisible, because there is no i18n layer and the player is told nothing either way.

`AntChallengeConfigTest.theTwoLowestBandsPayInFullAndTheThreeUpperOnesAreRefused` is the assertion, so
a slice that ports the inventory family sees the count move.

### `waves` and `lawnmowerRound` are carried with **no reader**

Their only readers in the monolith were `AntChallengeStartRoundMobEventListener` and
`LawnmowerMovementScheduled`, and neither is ported — the ant entity family (`RegularAnt`, `FireAnt`,
`FlyingAnt`, `AimingAnt`, `ArmyAnt`, `GiantAnt`, `CollidableAnt`, `Lawnmower` and their NBT-carrying
entities) does not exist here, and Task 32 established that no enemy mob's `spawnArea` resolves either.
The five wave keys and their thirteen counts are carried anyway because they are the numbers the
mob-entity wave needs **verbatim**.

`AntChallengeConfigTest.noAntNameIsInTheShippedMobCatalogue` reads `configs/mob.yml`'s own nine
`- name:` values and asserts that **none of the five ant names is among them** — which is the concrete
form of "nothing spawns the ants": the catalogue has no entry a wave could ask for, before the missing
entity even comes up.

### `lawnmowerRound: 6` does **not** mean round six

Its one reader skipped four rounds: `if (round < lawnmowerRound - 4) continue;`, so the lawnmower
appeared at round **two**. `AntChallengeConfig`'s field javadoc says so, because a reader who takes
`6` at face value is off by four.

### The arena's shape is the shipped field's own, and it is placeholder

`AntChallengeService` reads the `ant` entry of `configs/field.yml` and grows its cylinder by the
monolith's `+2` radius and `+8` height. That file's geometry is the placeholder described above, so the
arena a player is ejected from is a placeholder too and will move when the apiary layout lands.
Reading it rather than restating it is what means it moves — and `AntChallengeService.arena()` reads
it **live**, where the monolith snapshotted it in the task's constructor, so a `/sim reload` that
changed the shape takes effect on the next sweep.

### `simulator.beeswarm.challenge.ant` is deliberately **not** in `STAT_REFERENCING_PREFIXES`

Its reward rows are all `ITEM` or `AMULET`, never a `Stat` or `StatRange` leaf, so a
`statReferencesMatchTheDeclaredStatTypes` walk would find zero references and listing the prefix would
make the guard fail its own "0 references" assertion. Same claim as `simulator.beeswarm.mob`, and
`BssAntChallengeWiringTest` asserts it from both sides.

<!-- BEGIN GENERATED by tools/migrate-configs/migrate_configs.py -->

## Monolith parity checklist (136 files, from `e08774ee`)

Every file in the monolith's `configs/` tree, its key path in that tree, the prefix it belongs to here, and what this task did about it. Keys are paths inside a merged tree, so the key column is the file's real identity: the tree rooted at **14 different top-level keys** — `badge`, `beeswarm`, `challenge`, `field`, `game`, `hive`, `item`, `kit`, `mob`, `shop`, `spring`, `sprout`, `sprukkit`, `structure` — and not one of them is its directory name. Generated by `tools/migrate-configs/migrate_configs.py`; regenerate with `python3 tools/migrate-configs/migrate_configs.py`.

| Status | Wave | Files |
|---|---|---|
| deferred | 2 | 10 |
| deferred | 3 | 1 |
| deferred | 4 | 20 |
| deferred | later | 13 |
| dropped | 1 | 6 |
| migrated | 1 | 3 |
| migrated | 2 | 44 |
| migrated | 3 | 14 |
| migrated | 54 | 8 |
| migrated | 56 | 1 |
| migrated | 63 | 1 |
| partial | 1 | 2 |
| partial | 2 | 1 |
| partial | 3 | 9 |
| partial | 57 | 1 |
| reconciled | 1 | 2 |

`migrated` and `reconciled` rows are values in this project's tree today. `partial` rows are values with a known gap. `deferred` rows are structure only: the key and the owning wave, with the values left for that wave, because a prefix with no subsystem behind it would be config for fiction. `dropped` rows are the prefixes the platform genuinely supersedes.

**Two of the `migrated` rows are not a subsystem port.** `sprukkit/core/permission.yml` and `sprukkit/wada/chat.yml` were restored verbatim by owner order against this tool's own recommendation, and they are inert: the platform's `PermissionConfig` binds only `permissions: Map<UUID, Set<String>>`, so the monolith's `groups` and `groupMembers` are ignored unknown properties, and `simulator.chat` is not a registered prefix at all. They are a faithful record of the monolith carrying five real player UUIDs, and they sit outside `check_superseded`'s scope because that guard scans on `status == "dropped"`. The section near the top of this file has the full accounting.

| Monolith file | Monolith key | Target prefix | Status | Wave | Note |
|---|---|---|---|---|---|
| `application.yml` | `spring.application + logging.level + server + management` | `—` | dropped | 1 | Spring Boot's own server.port and actuator endpoints; no analogue on this platform |
| `beeswarm/amulet/amulet.yml` | `beeswarm.amulet` | `simulator.beeswarm.amulet` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/amulet/ant.yml` | `beeswarm.amulet` | `simulator.beeswarm.item.shopItem.amulet` | migrated | 2 | all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key collision, since the last file merged won; key: is a per-entry kind: bound to the AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED per instance, and 14 of the 19 granted stat names are retyped against simulator.stat |
| `beeswarm/amulet/king-beetle.yml` | `beeswarm.amulet` | `simulator.beeswarm.item.shopItem.amulet` | migrated | 2 | all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key collision, since the last file merged won; key: is a per-entry kind: bound to the AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED per instance, and 14 of the 19 granted stat names are retyped against simulator.stat |
| `beeswarm/amulet/moon.yml` | `beeswarm.amulet` | `simulator.beeswarm.item.shopItem.amulet` | migrated | 2 | all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key collision, since the last file merged won; key: is a per-entry kind: bound to the AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED per instance, and 14 of the 19 granted stat names are retyped against simulator.stat |
| `beeswarm/amulet/shell.yml` | `beeswarm.amulet` | `simulator.beeswarm.item.shopItem.amulet` | migrated | 2 | all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key collision, since the last file merged won; key: is a per-entry kind: bound to the AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED per instance, and 14 of the 19 granted stat names are retyped against simulator.stat |
| `beeswarm/amulet/star.yml` | `beeswarm.amulet` | `simulator.beeswarm.item.shopItem.amulet` | migrated | 2 | all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key collision, since the last file merged won; key: is a per-entry kind: bound to the AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED per instance, and 14 of the 19 granted stat names are retyped against simulator.stat |
| `beeswarm/badge.yml` | `badge` | `simulator.beeswarm.badge` | migrated | 2 | all 23 badges, and 23 not 24 - the monolith's I18N names two more (coconut, pepper) that have no entry in its badge.yml, and its 16-field ladder is 15 badges long because no badge keys on `ant`; localizedName is dropped (no i18n layer here), imagePath becomes textureDisplay.path under the simulator:textures/ prefix, requirement becomes the BssBadgeRequirement enum (9 of the monolith's 27), and `buff` + `buffValues` becomes a List<Stat> of one entry per rank so the 161 stat references are type-checkable at all - which matters because Stat.canMerge drops a mismatched bonus silently. The 322 numbers are the monolith's UNCHANGED: this buff was summed, not multiplied, so there is no minus-1.0 conversion here, and 9 of the 18 stat names are flat where the monolith said percentage because they are amounts |
| `beeswarm/battle-pass/battle-pass.yml` | `beeswarm.battle-pass` | `simulator.battlePass` | migrated | 2 | three tiers and three quest categories, and NOT the monolith's fifty tiers or twenty missions: their rewards are twelve item names from five families this tree has not ported plus two p13n client models, and eleven of their twelve criteria have no platform Requirement subtype at all. The only registerable item rewards are the four *-local-booster names, and both reward lists are @NotEmpty, so a level carrying only a migrated free reward could not bind. Every criterion is a buy-shop-product COUNTER and not the honey BALANCE the previous revision shipped, because a resource criterion in a battle pass quest reads the player's pocket - BigNumberRequirementHandler overrides supports and needs no delegate - and reopens on the first purchase |
| `beeswarm/bee/ability/beamStorm.yml` | `hive.bee.abilities.beam-storm` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/bearMorph.yml` | `hive.bee.abilities` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/bomb.yml` | `hive.bee.abilities` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/boost.yml` | `hive.bee.abilities` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/celebration/easter-bunny.yml` | `hive.bee.abilities.easter-bunny` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/flower-tsunami.yml` | `hive.bee.abilities.flower-tsunami` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/glob.yml` | `hive.bee.abilities.glob` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/gumdropBarrage.yml` | `hive.bee.abilities.gumdrop-barrage` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/heart-wave.yml` | `hive.bee.abilities.heart-wave` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/ice-blast.yml` | `hive.bee.abilities.ice-blast` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/mark.yml` | `hive.bee.abilities.pollen-mark` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/soul-ascender.yml` | `hive.bee.abilities.soul-ascender` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/soul-reaper.yml` | `hive.bee.abilities.soul-reaper` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/tokenLink.yml` | `hive.bee.abilities.token-link` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/triangulation.yml` | `hive.bee.abilities.triangulation` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/vicious.yml` | `hive.bee.abilities` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/ability/water.yml` | `hive.bee.abilities.water` | `simulator.beeswarm.ability.<kind>` | migrated | 2 | all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and not a name: it is one prefix per kind, configs/ability.yml is where they are written, and mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the table cannot name one target for seventeen files. class: becomes the prefix (one bean per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, and bearMorph.yml - the only file that used `multiplier` rather than `value` - became defaultValue * (m - 1), exact only at the stat's declared default |
| `beeswarm/bee/bee.yml` | `beeswarm.bee` | `simulator.beeswarm.bee.feed` | partial | 2 | 1 of the file's 5 keys - `favourite-treat-multiplier: 2`, carried because a favourite treat is worth twice its bond and without it a bee colour means nothing. It needs a prefix of its own because `bee.yml` and `beeType.yml` both collapse onto `beeswarm.bee`, BssBeeTypeConfig already binds there, and ConfigurationService binds one class at one prefix - so this is the only CHILD prefix in the tree. The other 4 are named: `egg-returnable` is already `BssEggHatchService.RETURNABLE_RARITIES`; `favourite-food` is DEAD in the monolith (nothing read it - the authority is the `Bee.Color` enum constant, which `BssBeeColor.favoriteTreats` carries); and `treat-giftable` plus `treat-gift-amount` gate a gifting path that cannot fire while `BeeEntry` has no `gifted` field |
| `beeswarm/bee/beeType.yml` | `beeswarm.bee` | `simulator.beeswarm.bee` | migrated | 2 | all 37 bee types, every name, colour, rarity and all three numbers verbatim; passives: (empty in the class and in every entry), abilities: (a per-bee probability roll whose consumer is the unported ServerBeeAbilityHandler) and giftedBonus: (~30 Stats only a gifted bee could read, and no bee on this platform can be gifted) are dropped, each for a stated reason. The three numbers are boxed Integer + @NotNull + @PositiveOrZero because baby carries a real `damage: 0` and a primitive cannot tell an absent key from a zero. This is what retired UnportedBeeProduction and UnportedBeeGatherAmount, the two seams that threw on every hive payout and every completed flight |
| `beeswarm/beeswarm.yml` | `beeswarm` | `simulator.beeswarm` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/bubble.yml` | `beeswarm.bubble` | `simulator.beeswarm.bubble` | migrated | 3 | all six keys, unchanged, and none of them a stat - so this prefix is deliberately NOT in ConfigResourcesTest's STAT_REFERENCING_PREFIXES, since that test fails a listed prefix yielding zero references. The mirror image of flame.yml's pollen-per-color and a much wider patches-collect (29 is not a square, so it is a radius-2 disc of thirteen plus four axis blocks at distance three, against a flame's five). gifted-blue-bee-multiplier is carried and never applied because ServerBee.isGifted() is a constant false; no spawn-probability-multiplier key is here either, because that is a phenomenon-side field carried on BubbleService at 1. lifetime 4s is the only key not verbatim: it becomes PT4S, because Spring's relaxed Duration shorthand does not parse here and configs/event.yml's PT1H already shows the spelling that does |
| `beeswarm/celebration/easter.yml` | `beeswarm.celebration.easter` | `simulator.beeswarm.celebration.easter` | migrated | 63 | name `easter` and the two dates, verbatim and unquoted-safe; no key re-keyed and no @DateTimeFormat survives because Jackson reads ISO-8601 LocalDate itself. Grants NO stat, so the prefix is out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES. THE SHIPPED WINDOW CLOSED IN MAY 2025 and is carried unchanged, so the subsystem is dormant on a server started today and an operator moves the dates; that is also why CelebrationService takes an injected clock, because with the real calendar no branch of its sweep is reachable |
| `beeswarm/challenge/ant.yml` | `challenge.ant` | `simulator.beeswarm.challenge.ant` | migrated | 56 | the one monolith file under the bare `challenge.ant` key, on the CHILD prefix the tool had already reserved; 5m -> PT5M and `type:` dropped from all 18 reward rows because both ITEM and AMULET are a GameObject here. Every number verbatim: lawnmowerRound 6, requirementPerRound 2000, five wave keys with their 13 counts, five reward bands with 18 rows. The 5 amulet rows state no range and no probability, which is the monolith's min=1 default and its getProbability() zero-means-one sentinel, so min/max/probability are written out as 1/1/1.0. NOT carried: `antsJson`, which a setter filled with Class.forName over ant entity classes that do not exist and held as raw GSON JsonObjects - the NAMES it keyed are the six ant kinds in `waves`, and those are carried; and antField/lawnmowerArea, which the monolith derived from fieldService.getField('ant') and AntChallengeService reads from configs/field.yml instead. `waves` and `lawnmowerRound` are carried with NO reader: their only readers are the mob spawn listener and the lawnmower task, neither ported because nothing spawns ants. Grants NO stat, so the prefix stays out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES |
| `beeswarm/discord.yml` | `beeswarm.discord` | `simulator.beeswarm.discord` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/flame.yml` | `beeswarm.flame` | `simulator.beeswarm.flame` | migrated | 3 | all nine keys, unchanged. This is the only GAME prefix that grants a stat - flame-heat's two buffs, which the monolith shipped COMMENTED OUT and which therefore came from a Java field initialiser typed `percentage` against a simulator.stat that declares RED_POLLEN and BEE_ATTACK `flat`; written out as `type: flat` here, unchanged in value, because Stat.canMerge compares getClass() and a mismatched class is dropped with no log and no throw. The flame's red-bee-multiplier and gifted-red-bee-multiplier were carried and read by nothing for three slices - their spawn path's producer needs PlayerCollectPollenEvent, which the then-frozen PollenManager never fired - and both now have a reader, because PollenManager fires that notification as a flattened Consumer<PollenCollection> on its own exact line; gifted-red-bee-multiplier is still never applied, because ServerBee.isGifted() is a constant false. Two more re-keyings and neither changes a number: `lifetime: 4s` and `duration: 3s` become PT4S and PT3S, because Spring's relaxed Duration shorthand does not parse here and configs/event.yml's PT1H already shows the spelling that does; and `buffs`, which the monolith wrote as a MAP keyed by stat name whose values repeated that name, becomes the LIST of {type, name, value} every other stat-granting config in configs/ is, so there is exactly one place a buff's name comes from |
| `beeswarm/item/booster.yml` | `item.special.donatebooster` | `simulator.booster` | migrated | 2 | all 12 purchased boosters; type: donate-booster is the platform's stat-booster, range: becomes boosterType:, buff: becomes a stat: with the three *_POLLEN names retyped to flat because simulator.stat declares them flat, and every value is the monolith's minus 1.0 because the monolith multiplied and this platform adds |
| `beeswarm/item/donate-booster-pack.yml` | `item.special.donateboosterpack` | `simulator.booster` | deferred | 2 | a donate-booster-pack item holding a LIST of booster names; BoosterDonateProcessor grants one definition by id and has no list form, so this is a Wave 3 donate-menu item |
| `beeswarm/item/egg.yml` | `item.base.egg` | `simulator.beeswarm.item.base.egg` | migrated | 2 | all 4 declared eggs, verbatim in name and rarity, `type: egg` becomes `kind: RANDOM`; the 37 certain eggs are NOT in the file because they were not in the monolith's either - CertainEggConfiguration was an ItemProvider that generated one per bee type at config time, and here they are computed from simulator.beeswarm.bee by BssCertainEggConfig, so a new species gains an egg with no second edit. No texture and no description in either kind: the monolith set neither, drawing the picture from the item-name convention and the display name through I18NPattern |
| `beeswarm/item/equipable/armor/bag.yml` | `item.shopItem.armor.bag` | `simulator.beeswarm.item.shopItem.armor` | migrated | 2 | all 34 pieces across 4 files that ALL declared item.shopItem.armor.bag.list - a monolith key collision, since the last file merged won; part: is a per-entry slot: bound to EquipmentSlot, and 14 of the 25 granted stat names are flat where the monolith said percentage because simulator.stat declares them flat |
| `beeswarm/item/equipable/armor/belt.yml` | `item.shopItem.armor.bag` | `simulator.beeswarm.item.shopItem.armor` | migrated | 2 | all 34 pieces across 4 files that ALL declared item.shopItem.armor.bag.list - a monolith key collision, since the last file merged won; part: is a per-entry slot: bound to EquipmentSlot, and 14 of the 25 granted stat names are flat where the monolith said percentage because simulator.stat declares them flat |
| `beeswarm/item/equipable/armor/boots.yml` | `item.shopItem.armor.bag` | `simulator.beeswarm.item.shopItem.armor` | migrated | 2 | all 34 pieces across 4 files that ALL declared item.shopItem.armor.bag.list - a monolith key collision, since the last file merged won; part: is a per-entry slot: bound to EquipmentSlot, and 14 of the 25 granted stat names are flat where the monolith said percentage because simulator.stat declares them flat |
| `beeswarm/item/equipable/armor/hat.yml` | `item.shopItem.armor.bag` | `simulator.beeswarm.item.shopItem.armor` | migrated | 2 | all 34 pieces across 4 files that ALL declared item.shopItem.armor.bag.list - a monolith key collision, since the last file merged won; part: is a per-entry slot: bound to EquipmentSlot, and 14 of the 25 granted stat names are flat where the monolith said percentage because simulator.stat declares them flat |
| `beeswarm/item/equipable/sprinkler/sprinkler-structure.yml` | `game.world` | `simulator.beeswarm.world.boxes` | deferred | 4 | 17 bounding-box ids, and the boxes themselves came from the Wada registry -- this is the evidence that field geometry was never in config |
| `beeswarm/item/equipable/sprinkler/sprinkler.yml` | `item.shopItem.sprinkler` | `simulator.beeswarm.item.shopItem.sprinkler` | migrated | 3 | all five sprinklers; the target is the prefix the mechanical derivation already produced because the monolith's key was the bare `item.shopItem.sprinkler`, type: is dropped and buffs becomes a stats list, and NONE of the three stat names needed retyping - all three are `countable` in the monolith and `flat` in simulator.stat, so a literal port's only way to be wrong was to write `percentage` and have Stat.canMerge drop all fifteen buffs silently. The sprinkler-structure.yml sibling is the deferred bounding-boxes rule, not this one |
| `beeswarm/item/equipable/tool/tool.yml` | `item.shopItem.tool` | `simulator.beeswarm.item.shopItem.tool` | migrated | 2 | all 20 tools; buffs re-keyed to stats, and the 12 percentage *_POLLEN buffs are flat here because simulator.stat declares them flat |
| `beeswarm/item/inventory.yml` | `item.base.other` | `simulator.beeswarm.item.base.other` | partial | 57 | 1 of the monolith's 4 entries: `ant-pass`, verbatim. `item.base.other.list` -> ...other.items because the monolith's ItemConfiguration walked to the first `list` array, so `list` was a structural key rather than a name; `type: inventory` is dropped and `BssOtherItem.TYPE` carries the monolith's TYPE_MAP key instead. NOT migrated because the other three (`ticket`, `slime`, `star-essence`) have no reader here - the first is priced in items and ShopProductDefinition.price is a resource map, the second is amulet-upgrade material with no consumer, and the third was not even an ItemName constant in the monolith. No display name, no description and no texture, because the monolith's inventory.yml declared none: its ItemConfiguration set `type` and `name` and drew the picture from the item-name convention and the display name through I18NPattern. Grants NO stat - InventoryItem declared no `buffs` - so the prefix stays out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES |
| `beeswarm/item/item.yml` | `beeswarm.item.limit` | `simulator.beeswarm.item.limit` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/item/jelly.yml` | `item.base.jelly` | `simulator.beeswarm.item.base.jelly` | migrated | 2 | both jellies, verbatim in name, giftedChance and every chance; `type: jelly` is dropped because the prefix already says it. `chances` is a rarity LADDER the transform walks rather than samples, re-keyed by chance value exactly as the monolith's `new TreeMap<>(Comparator.comparingDouble(chances::get))` did - so RARE at chance 1.0 is the CHEAPEST rung at one jelly and MYTHIC the dearest at fifty million, which is the reverse of both the file's order and the rarity enum and is the single most mis-portable fact about a jelly. `giftedChance` is carried and read by NOTHING: no bee here can be gifted, because BeeEntry has no `gifted` field. `availableRarities` is a gate on the BEE's rarity, not a roll range, and it is the whole of why a jelly refuses an EVENT or SECRET bee. A tie in `chances` is a config defect that would silently drop a rung in the monolith and is a boot failure here |
| `beeswarm/item/lootbox/modifier-lootbox.yml` | `beeswarm.item.lootbox.modifier` | `simulator.beeswarm.item.lootbox` | migrated | 2 | moved OFF the platform's simulator.lootBox, which is WORLD-shaped - initializeLootBox resolves a WorldPoint baked into a map, sets the block to BARRIER, spawns an invisible ArmorStand and requires a Wada WorldText, none of which is declarable from this repo and one missing point takes the plugin down in preInit(). The monolith's crate was an inventory item. reward-probability 0.2 and all five probability tables verbatim, the outer keys still lower case (so the bean's outer map is Map<String,...>; Jackson 3 resolves an enum key by exact name), and 40 crates generated from the 8 colours x 5 tiers with the monolith's two nested draws flattened to one row per (gem, rarity) pair at gemWeight x rarityWeight - the same joint distribution in one WeightedRandomPicker draw instead of two. simulator.lootBox keeps its one placeholder crate |
| `beeswarm/item/modifier/stat-modifier.yml` | `beeswarm.item.modifier` | `simulator.beeswarm.item.modifier` | migrated | 2 | all 48 stat ranges, five upgrade tables, eight colours, eight gems and the one declared modifier verbatim; the 320 definitions are GENERATED (8 colours x 8 gems x 5 rarities) because the monolith generated them, and each is named with the monolith's ItemModifier.id rather than its ItemModifier.name - the five rarities of one colour-gem pair shared a name and were told apart by a separate id, and GameObjectService throws on a duplicate name; `amount` + `stats` collapse into ONE StatRangeSet because StatRangeSet.random() IS StatItemModifierDefinition.createModifier; `rarity-multiplier` and `amount-multiplier` are carried and 1 + rarityMultiplier * ordinal makes ModifierRarity's DECLARATION ORDER a balance number; 21 stat names are retyped against simulator.stat or the buff is dropped silently; `passives` is a Set<PassiveAbility> there and a list of opaque ids here because that subsystem is not ported; `targetType` is dropped because it was commented out at all three ends in the monolith; the upgrade tables are bound but not charged |
| `beeswarm/item/special/gumdrops.yml` | `item.special.gumdrops` | `simulator.beeswarm.item.special` | migrated | 2 | all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because this platform binds one ConfigSupplier per family and five prefixes would mean five beans and five factories for five items that differ only in what a use handler does with them; item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT carried because they are commented out in the monolith, as is that item's entire activation body |
| `beeswarm/item/special/jellyBeans.yml` | `item.special.jellyBeans` | `simulator.beeswarm.item.special` | migrated | 2 | all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because this platform binds one ConfigSupplier per family and five prefixes would mean five beans and five factories for five items that differ only in what a use handler does with them; item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT carried because they are commented out in the monolith, as is that item's entire activation body |
| `beeswarm/item/special/magicBean.yml` | `item.special.magicBean` | `simulator.beeswarm.item.special` | migrated | 2 | all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because this platform binds one ConfigSupplier per family and five prefixes would mean five beans and five factories for five items that differ only in what a use handler does with them; item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT carried because they are commented out in the monolith, as is that item's entire activation body |
| `beeswarm/item/special/microConverter.yml` | `item.special.microConverter` | `simulator.beeswarm.item.special` | migrated | 2 | all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because this platform binds one ConfigSupplier per family and five prefixes would mean five beans and five factories for five items that differ only in what a use handler does with them; item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT carried because they are commented out in the monolith, as is that item's entire activation body |
| `beeswarm/item/special/nightBell.yml` | `item.special.nightBell` | `simulator.beeswarm.item.special` | migrated | 2 | all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because this platform binds one ConfigSupplier per family and five prefixes would mean five beans and five factories for five items that differ only in what a use handler does with them; item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT carried because they are commented out in the monolith, as is that item's entire activation body |
| `beeswarm/item/stardust.yml` | `item.base.other` | `simulator.beeswarm.item.base.other` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/item/treat.yml` | `item.base.treat` | `simulator.beeswarm.item.base.treat` | migrated | 2 | all 9 treats, verbatim in name and bond; `type: treat` is dropped because the prefix already says it and the definition is concrete. This is the file that makes bond WRITABLE - BeeEntry.bond had been read since Task 8 and written by nothing, so every bee was level 1 and the arrival rate and the whole `rate x t x step` economy were constant. No texture and no description: the monolith drew the picture from the item-name convention and the display name through I18NPattern, and `moon-charm` has no texture file either and none is invented |
| `beeswarm/item/usable/boostItem.yml` | `item.craftable.usable.boost` | `simulator.beeswarm.item.craftable.usable.boost` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/item/usable/diceItem.yml` | `item.craftable.usable.dice` | `simulator.beeswarm.item.craftable.usable.dice` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/item/usable/glitter.yml` | `item.craftable.usable.glitter` | `simulator.beeswarm.item.craftable.usable.glitter` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/kit-start.yml` | `kit.start.items` | `simulator.beeswarm.kit.start.items` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/mob/ant.yml` | `mob` | `simulator.beeswarm.mob` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/mob/cave-bear.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/event/rogue-vicious-bee.yml` | `beeswarm.mob.rogue-vicious-bee` | `simulator.beeswarm.mob.rogue-vicious-bee` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/mob/king-beetle.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/ladybug.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/mantis.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/rhino-beetle.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/scorpion.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/snail.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/spider.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/mob/werewolf.yml` | `mob` | `simulator.beeswarm.mob` | partial | 3 | all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped (no ported consumer, and absent from the shipped file so there is no Jackson unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no mob can spawn and no ServerBeeAttackHandler is registered |
| `beeswarm/perks.yml` | `beeswarm.perk` | `simulator.perk` | migrated | 2 | all 7 of the monolith's perks, and 9 entries: the platform additionally needs a definition NAMED `vip-perk` (PerkService creates it by name, so a VIP login throws without it) and one named `cargo-module` (CargoModuleDonateProcessor.ID, read by SimulatorPlayerService.initializeInventory and silently never true without it, the collapsed form of the two storage perks); a perk grants NO stat on this platform, so the monolith's 4D multipliers are BssPerk constants and the prefix must stay out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES |
| `beeswarm/phenomenon/draught.yml` | `beeswarm.phenomenon.draught` | `simulator.beeswarm.phenomenon.draught` | migrated | 3 | all three keys, one re-keying: `conflicting-phenomenons` and `flame-lifetime-multiplier` become camelCase, and duration 10m becomes PT10M. flameLifetimeMultiplier 2 is the number that finally writes FlameService.setLifetimeMultiplier - the writer slice 38 left missing - and it is applied at SPAWN, so a flame born during a draught is serviced by eight sweeps of FlameService.tick instead of four. NOT carried: the effect: block's four buffs (no global-effect registry), waterStateService/iceStateService.setEnabled(false) (no such flag exists), and BiomeUtil.changeBiome over +-250 blocks, which is an NMS v1_12_R1 biome-array write whose stop half overwrote the region with PLAINS and would permanently destroy the map's own biome |
| `beeswarm/phenomenon/goo-slime.yml` | `beeswarm.phenomenon.goo-slime` | `simulator.beeswarm.phenomenon.goo-slime` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/phenomenon/phenomenon.yml` | `beeswarm.phenomenon` | `simulator.beeswarm.phenomenon` | migrated | 3 | both keys verbatim: the four relative weights (rain 0.5, draught 0.5, goo-slime 0.3, snow 0.25, summing to 1.55 because ProbabilityMap normalises and a weight is a ratio and not a percentage) and period 15m, which becomes PT15M because Spring's relaxed Duration shorthand does not parse here. TWO OF THE FOUR IDS HAVE NO HANDLER in this build - snow needs a FlowerIceStateData in the frozen field/ package, goo-slime needs NMS slimes - so the service filters them out of its picker and warns once naming them; that is a deliberate divergence from the monolith, where every configured phenomenon had a handler and a literal port of its conflict loop made STARTING A DRAUGHT THROW, because draught's conflictingPhenomenons names snow. Grants NO stat: the monolith's per-phenomenon effect: blocks are not carried, because there is no global-effect registry on this platform and effect/ is frozen, so this prefix is deliberately absent from ConfigResourcesTest's STAT_REFERENCING_PREFIXES |
| `beeswarm/phenomenon/rain.yml` | `beeswarm.phenomenon.rain` | `simulator.beeswarm.phenomenon.rain` | migrated | 3 | all three keys, the draught's two re-keyings again. bubbleSpawnProbabilityMultiplier 1.8 is the number that writes BubbleService.setSpawnProbabilityMultiplier, the other writer slice 38 left missing. Rain is the only phenomenon with THREE ported effects: the bubble chance, `world.setStorm(true)` over every game world (the only client-visible part needing no mod), and FlowerWaterStateData on EVERY flower for the duration, which shortens each flower's regrowth period from 10_000 to 7_000 ms through FlowerBlock.getNextIncrease(). READ THIS: that WET state is never removed, because the state-removal sweep was not ported and FlowerBlock has no removeState, so the first rain leaves every flower in the game regrowing 43% more often permanently - and a phenomenon starts on the first sweep, five seconds after boot. NOT carried: the effect: block's three buffs |
| `beeswarm/phenomenon/snow.yml` | `beeswarm.phenomenon.snow` | `simulator.beeswarm.phenomenon.snow` | migrated | 3 | both keys, `conflicting-phenomenons` re-keyed to camel and 5m to PT5M. Registered with NO CONSUMER, which is the fourth case of a convention this module already follows three times (simulator.beeswarm.mob, simulator.beeswarm.structure, simulator.beeswarm.bee.feed): a config that binds and validates at boot is a file whose typo is a startup failure. What is missing is the HANDLER, and its two effects are each refused: the BiomeUtil biome rewrite for the reason the draught's is, and iceStateService.freeze, which needs a FlowerIceStateData in the frozen field/ package. What would be left is world.setStorm, and vanilla renders RAIN for a storm on a temperate biome - a phenomenon announced as snow that rains is worse than one that does not happen. Its 0.25 weight stays in phenomenon.yml and is filtered out of the picker. NOT carried: the effect: block's two buffs |
| `beeswarm/quest/black-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/brown-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/bunny.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/cupid.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/mother-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/panda-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/polar-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/quest/science-bear.yml` | `beeswarm.quest` | `simulator.quest` | deferred | 2 | 9 bear/bunny quests |
| `beeswarm/realm-menu.yml` | `beeswarm.realm.selection-menu` | `simulator.beeswarm.realm.selection-menu` | deferred | later | no registered prefix: the subsystem this configures does not exist on this platform yet |
| `beeswarm/shop/largeShop.yml` | `shop` | `simulator.shop` | migrated | 2 | 10 shops and 27 products at the monolith's honey prices; the monolith's two files both landed on shop.list, shop.list becomes simulator.shop.shops, the flat items list becomes categories named after the monolith's own '# tools'/'# bags' comment headers, and 55 of the 82 entries are omitted for a stated reason - priced in items, not a registered GameObject, or free (honeyPrice 0 fails @Positive) |
| `beeswarm/shop/smallShop.yml` | `shop` | `simulator.shop` | migrated | 2 | 10 shops and 27 products at the monolith's honey prices; the monolith's two files both landed on shop.list, shop.list becomes simulator.shop.shops, the flat items list becomes categories named after the monolith's own '# tools'/'# bags' comment headers, and 55 of the 82 entries are omitted for a stated reason - priced in items, not a registered GameObject, or free (honeyPrice 0 fails @Positive) |
| `beeswarm/sprout/common-sprout.yml` | `sprout.type.commonsprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/emerald-sprout.yml` | `sprout.type.emeraldsprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/epic-sprout.yml` | `sprout.type.epicsprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/gummy-sprout.yml` | `sprout.type.gummysprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/legendary-sprout.yml` | `sprout.type.legendarysprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/moon-sprout.yml` | `sprout.type.moonsprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/rare-sprout.yml` | `sprout.type.raresprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/sprout/sprout-structure.yml` | `game.world` | `simulator.beeswarm.world.boxes` | deferred | 4 | 17 bounding-box ids, and the boxes themselves came from the Wada registry -- this is the evidence that field geometry was never in config |
| `beeswarm/sprout/sprout.yml` | `sprout` | `simulator.beeswarm.sprout` | migrated | 54 | all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes `types` (it is the platform's reward discriminator and these values are not rewards), `pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one min > max row are all carried - SproutTables has the argument for each, including the quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay anything as a result; the tables are carried unchanged and the rule is that one unknown name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes rule - it is the Wada registry, not this one |
| `beeswarm/stats.yml` | `beeswarm.stat` | `simulator.stat` | migrated | 1 | the monolith's 48 StatNames, folded into the platform's stat catalogue |
| `beeswarm/structure/antAccessor.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/blender.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/booster.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/dispenser.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/instantConverter.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/sprout-summoner.yml` | `structure` | `simulator.beeswarm.structure` | migrated | 3 | all ten structures across 6 files that ALL declared the bare key `structure` - a monolith key collision, since only the last file merged survived StructureConfiguration's own walk; class: becomes an enum type:, name: and answer: are dropped (the first was already dead and the second has no reader without a dialog), location: becomes point: because it was always a map point name, and the dispenser's items and the blender's recipes are dropped with their unported subsystems. The dispenser is the one kind with no default cooldown, because the monolith read its only one from its own entry. One of the six kinds has a ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes rule, not this one |
| `beeswarm/structure/structure.yml` | `game.world` | `simulator.beeswarm.world.boxes` | deferred | 4 | 17 bounding-box ids, and the boxes themselves came from the Wada registry -- this is the evidence that field geometry was never in config |
| `beeswarm/world.yml` | `beeswarm.world` | `simulator.world` | partial | 1 | 1 of 7 worlds; the monolith's gates need maps this platform does not paste yet |
| `beeswarm/world/field.yml` | `field` | `simulator.beeswarm.field` | partial | 1 | all 16 fields, every beesRequired/value/fieldColor/colour weight verbatim; mid/radius/height/world are placeholders because the monolith read them from the world registry, and localizedName/itemDrop are dropped because FieldDefinition declares neither |
| `mongo.yml` | `spring.data.mongodb + mongodb.hardware` | `simulator.database.mongo` | dropped | 1 | platform supersedes: seeded with MONGO_* env overrides |
| `sprukkit/core/donate.yml` | `sprukkit.core.donate` | `simulator.donate` | migrated | 3 | 35 of the monolith's 62 products, at its own prices key by key: 5 perks, 3 special items, 8 legendary modifier crates, 3 certain eggs, 3 VIP periods, 12 boosters and honey (whose price KEYS are amounts of honey, because the monolith's listener did `addHoney(gamePlayer, event.getAmount())`). The other 16 are excluded with a reason each in configs/donate.yml's header - modifier-slot and the two storage perks grant nothing, the two booster packs are a list shape no processor has, six have no GameObject here, stardust has no simulator.resource, and the three battle-pass products ride the tower socket rather than a DonateProcessor. `globalDiscount: 0` is the monolith's own |
| `sprukkit/core/permission.yml` | `sprukkit.core.permission` | `simulator.permission` | migrated | 1 | restored verbatim BY OWNER ORDER against this tool's own recommendation: the 4 groups, their permissions, and the 5 personal player UUIDs under groupMembers are all in the tree again. Inert -- PermissionConfig binds only `permissions: Map<UUID, Set<String>>`, so groups/groupMembers are ignored unknown properties and nothing reads them |
| `sprukkit/core/realm.yml` | `spring.config.activate + sprukkit.core.realm` | `core.realm` | reconciled | 1 | readableName/maxPlayers/groupName differ from the monolith's; see configs/README.md |
| `sprukkit/core/spectate.yml` | `sprukkit.core.spectate` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/guide.yml` | `sprukkit.guide` | `simulator.guide` | deferred | 2 | — |
| `sprukkit/resource-pack.yml` | `sprukkit.resource-pack` | `simulator.resourcePack` | dropped | 1 | platform supersedes: seeded with an env-overridable URL instead of a pinned one |
| `sprukkit/sound.yml` | `sprukkit.sound` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/sprukkit-dev.yml` | `spring.config.activate + sprukkit` | `simulator.whitelist` | dropped | 1 | platform supersedes: the whitelist is per-realm now, and the queue realmType is the tower's |
| `sprukkit/sprukkit-prod.yml` | `spring.config.activate + sprukkit` | `simulator.whitelist` | dropped | 1 | platform supersedes: the whitelist is per-realm now, and the queue realmType is the tower's |
| `sprukkit/sprukkit-test.yml` | `spring.config.activate + sprukkit` | `simulator.whitelist` | dropped | 1 | platform supersedes: the whitelist is per-realm now, and the queue realmType is the tower's |
| `sprukkit/wada/board.yml` | `sprukkit` | `simulator.leaderboard` | deferred | 4 | roots at both sprukkit.board and sprukkit.wada |
| `sprukkit/wada/chat.yml` | `sprukkit.wada.multi-chat` | `simulator.chat` | migrated | 1 | restored verbatim BY OWNER ORDER: the per-realm chat id is back in the tree. Inert -- simulator.chat is not a registered prefix on this platform, so nothing binds it |
| `sprukkit/wada/menu/battle-pass-menu.yml` | `sprukkit.wada.menu.battle-pass` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/menu/donate-menu.yml` | `sprukkit.wada.menu.donate` | `simulator.donate` | deferred | 3 | the monolith's donate MENU: five categories, a `type: dropDown` tier picker per product, a per-item image path and an i18n key. Deferred with nothing carried, because the platform binds the whole thing - `RequestDonateProductPayload`, `BuyDonateProductPayload`, `GetDonatePurchaseStatePayload` and `DonateButton` are simulator-core's - and the price tiers it reads are the `price` map the catalogue rule migrated. No wave will port this file; it is `deferred` because that is the status the tool has for platform-bound content |
| `sprukkit/wada/menu/tutorial-menu.yml` | `sprukkit.wada.menu.tutorial` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/nametag.yml` | `sprukkit.wada.nametag` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/amulet-master.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/battle-pass.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/blacksmith.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/chibiks.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/donate.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/guide-npc.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/hive-master.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/quest.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/shop/large-shop.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/shop/small-shop.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/wada/npc/tutorial-menu.yml` | `sprukkit.wada.npc` | `wada.*` | deferred | 4 | a wada.* platform prefix; deferred, with the content the platform binds |
| `sprukkit/world.yml` | `game.world` | `simulator.world` | reconciled | 1 | the monolith's map group 'beeswarm' becomes this project's map group |

### Spring profiles and `${}` references

Only the files that have either. Spring's `spring.config.activate.on-profile` becomes a `profiles:` block here, because `ConfigurationService.setProfiles` reads `PROFILE` from the environment and merges only the matching blocks — so a monolith file gated on `dev,test,prod` becomes three blocks, or one block plus the `PROFILE`-conditional half of a shared file. The `${}` column is `JsonMerger.ENV_PATTERN`: a name is either an environment variable or a dotted path into the merged tree, and **a bare `${NAME}` throws when unset**, which is why every migrated placeholder needs a `:fallback`.

| Monolith file | Spring profiles | `${}` references |
|---|---|---|
| `application.yml` | — | `${SERVER_PORT}` |
| `beeswarm/discord.yml` | — | `${DISCORD_TOKEN}` |
| `mongo.yml` | — | `${MONGO_DATABASE}`, `${MONGO_PASSWORD}`, `${MONGO_USERNAME}` |
| `sprukkit/core/realm.yml` | dev, test, prod | `${REALM_ID}`, `${REALM_TYPE}` |
| `sprukkit/sprukkit-dev.yml` | dev | — |
| `sprukkit/sprukkit-prod.yml` | prod | — |
| `sprukkit/sprukkit-test.yml` | test | — |
| `sprukkit/wada/board.yml` | — | `${MONGO_COLLECTION}` |
| `sprukkit/wada/menu/donate-menu.yml` | — | `${beeswarm.storage}`, `${sprukkit.core.donate.items.amulet-storage.price.1}`, `${sprukkit.core.donate.items.auto-quest.price.1}`, `${sprukkit.core.donate.items.blue-global-booster.price.1}`, `${sprukkit.core.donate.items.blue-global-booster.price.3}`, `${sprukkit.core.donate.items.blue-global-booster.price.5}`, `${sprukkit.core.donate.items.blue-local-booster.price.1}`, `${sprukkit.core.donate.items.blue-local-booster.price.3}`, `${sprukkit.core.donate.items.blue-local-booster.price.5}`, `${sprukkit.core.donate.items.blue-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.blue-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.blue-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.booster-global-pack.price.1}`, `${sprukkit.core.donate.items.booster-global-pack.price.3}`, `${sprukkit.core.donate.items.booster-global-pack.price.5}`, `${sprukkit.core.donate.items.booster-local-pack.price.1}`, `${sprukkit.core.donate.items.booster-local-pack.price.3}`, `${sprukkit.core.donate.items.booster-local-pack.price.5}`, `${sprukkit.core.donate.items.brown-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.brown-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.brown-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.certain-egg-bear.price.1}`, `${sprukkit.core.donate.items.certain-egg-easter.price.1}`, `${sprukkit.core.donate.items.certain-egg-love.price.1}`, `${sprukkit.core.donate.items.cyan-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.cyan-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.cyan-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.double_pollen.price.1}`, `${sprukkit.core.donate.items.fast-mob-respawn-perk.price.1}`, `${sprukkit.core.donate.items.green-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.green-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.green-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.honey.price.10000}`, `${sprukkit.core.donate.items.honey.price.250000}`, `${sprukkit.core.donate.items.honey.price.50000}`, `${sprukkit.core.donate.items.honey.price.500000}`, `${sprukkit.core.donate.items.honey_speed.price.1}`, `${sprukkit.core.donate.items.instant-conversion-global-booster.price.1}`, `${sprukkit.core.donate.items.instant-conversion-global-booster.price.3}`, `${sprukkit.core.donate.items.instant-conversion-global-booster.price.5}`, `${sprukkit.core.donate.items.instant-conversion-local-booster.price.1}`, `${sprukkit.core.donate.items.instant-conversion-local-booster.price.3}`, `${sprukkit.core.donate.items.instant-conversion-local-booster.price.5}`, `${sprukkit.core.donate.items.loaded-dice.price.1}`, `${sprukkit.core.donate.items.loaded-dice.price.10}`, `${sprukkit.core.donate.items.loaded-dice.price.5}`, `${sprukkit.core.donate.items.luck-global-booster.price.1}`, `${sprukkit.core.donate.items.luck-global-booster.price.3}`, `${sprukkit.core.donate.items.luck-global-booster.price.5}`, `${sprukkit.core.donate.items.luck-local-booster.price.1}`, `${sprukkit.core.donate.items.luck-local-booster.price.3}`, `${sprukkit.core.donate.items.luck-local-booster.price.5}`, `${sprukkit.core.donate.items.magic-bean.price.1}`, `${sprukkit.core.donate.items.magic-bean.price.10}`, `${sprukkit.core.donate.items.magic-bean.price.100}`, `${sprukkit.core.donate.items.micro-converter.price.1}`, `${sprukkit.core.donate.items.micro-converter.price.10}`, `${sprukkit.core.donate.items.micro-converter.price.100}`, `${sprukkit.core.donate.items.micro-converter.price.500}`, `${sprukkit.core.donate.items.modifier-slot.price.1}`, `${sprukkit.core.donate.items.modifier-storage.price.1}`, `${sprukkit.core.donate.items.night-bell.price.1}`, `${sprukkit.core.donate.items.night-bell.price.3}`, `${sprukkit.core.donate.items.night-bell.price.5}`, `${sprukkit.core.donate.items.orange-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.orange-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.orange-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.quest-progress-global-booster.price.1}`, `${sprukkit.core.donate.items.quest-progress-global-booster.price.3}`, `${sprukkit.core.donate.items.quest-progress-global-booster.price.5}`, `${sprukkit.core.donate.items.quest-progress-local-booster.price.1}`, `${sprukkit.core.donate.items.quest-progress-local-booster.price.3}`, `${sprukkit.core.donate.items.quest-progress-local-booster.price.5}`, `${sprukkit.core.donate.items.red-global-booster.price.1}`, `${sprukkit.core.donate.items.red-global-booster.price.3}`, `${sprukkit.core.donate.items.red-global-booster.price.5}`, `${sprukkit.core.donate.items.red-local-booster.price.1}`, `${sprukkit.core.donate.items.red-local-booster.price.3}`, `${sprukkit.core.donate.items.red-local-booster.price.5}`, `${sprukkit.core.donate.items.red-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.red-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.red-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.royal-jelly.price.1}`, `${sprukkit.core.donate.items.royal-jelly.price.10}`, `${sprukkit.core.donate.items.royal-jelly.price.100}`, `${sprukkit.core.donate.items.speed-walk.price.1}`, `${sprukkit.core.donate.items.stardust.price.10}`, `${sprukkit.core.donate.items.stardust.price.250}`, `${sprukkit.core.donate.items.stardust.price.50}`, `${sprukkit.core.donate.items.super-smoothie.price.1}`, `${sprukkit.core.donate.items.super-smoothie.price.3}`, `${sprukkit.core.donate.items.super-smoothie.price.5}`, `${sprukkit.core.donate.items.ticket.price.1}`, `${sprukkit.core.donate.items.ticket.price.100}`, `${sprukkit.core.donate.items.ticket.price.500}`, `${sprukkit.core.donate.items.vip--p1d.price.1}`, `${sprukkit.core.donate.items.vip-p30d.price.1}`, `${sprukkit.core.donate.items.vip-p7d.price.1}`, `${sprukkit.core.donate.items.white-global-booster.price.1}`, `${sprukkit.core.donate.items.white-global-booster.price.3}`, `${sprukkit.core.donate.items.white-global-booster.price.5}`, `${sprukkit.core.donate.items.white-local-booster.price.1}`, `${sprukkit.core.donate.items.white-local-booster.price.3}`, `${sprukkit.core.donate.items.white-local-booster.price.5}`, `${sprukkit.core.donate.items.white-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.white-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.white-modifier-legendary-lootbox.price.5}`, `${sprukkit.core.donate.items.yellow-modifier-legendary-lootbox.price.1}`, `${sprukkit.core.donate.items.yellow-modifier-legendary-lootbox.price.3}`, `${sprukkit.core.donate.items.yellow-modifier-legendary-lootbox.price.5}`, `${sprukkit.global-discount}` |
| `sprukkit/wada/menu/tutorial-menu.yml` | — | `${beeswarm.bubble.bee-level-multiplier}`, `${beeswarm.bubble.gather-spawn-probability}`, `${beeswarm.bubble.gifted-blue-bee-multiplier}`, `${beeswarm.bubble.lifetime}`, `${beeswarm.bubble.patches-collect}`, `${beeswarm.bubble.pollen-per-color.BLUE}`, `${beeswarm.bubble.pollen-per-color.RED}`, `${beeswarm.bubble.pollen-per-color.WHITE}`, `${beeswarm.flame.flame-heat.duration}`, `${beeswarm.flame.flame-heat.maxAmount}`, `${beeswarm.flame.gather-spawn-probability}`, `${beeswarm.flame.gifted-red-bee-multiplier}`, `${beeswarm.flame.lifetime}`, `${beeswarm.flame.patches-collect}`, `${beeswarm.flame.pollen-per-color.BLUE}`, `${beeswarm.flame.pollen-per-color.RED}`, `${beeswarm.flame.pollen-per-color.WHITE}`, `${beeswarm.flame.red-bee-multiplier}`, `${beeswarm.mob.rogue-vicious-bee.entity.founder-reward-percent}`, `${beeswarm.mob.rogue-vicious-bee.spike-appear-delay}`, `${beeswarm.mob.rogue-vicious-bee.spike-damage}`, `${beeswarm.mob.rogue-vicious-bee.spike-lifetime}`, `${beeswarm.phenomenon.draught.duration}`, `${beeswarm.phenomenon.draught.flame-lifetime-multiplier}`, `${beeswarm.phenomenon.goo-slime.duration}`, `${beeswarm.phenomenon.goo-slime.field-percentage}`, `${beeswarm.phenomenon.goo-slime.goo-duration}`, `${beeswarm.phenomenon.goo-slime.per-field-amount-range.max}`, `${beeswarm.phenomenon.goo-slime.per-field-amount-range.min}`, `${beeswarm.phenomenon.probability.goo-slime}`, `${beeswarm.phenomenon.probability.rain}`, `${beeswarm.phenomenon.probability.snow}`, `${beeswarm.phenomenon.rain.bubble-spawn-probability-multiplier}`, `${beeswarm.phenomenon.rain.duration}`, `${beeswarm.phenomenon.snow.duration}`, `${beeswarm.version}` |
| `sprukkit/wada/npc/amulet-master.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/battle-pass.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/blacksmith.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/donate.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/guide-npc.yml` | — | `${beeswarm.storage}` |
| `sprukkit/wada/npc/hive-master.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/quest.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/shop/large-shop.yml` | — | `${beeswarm.version}` |
| `sprukkit/wada/npc/tutorial-menu.yml` | — | `${beeswarm.version}` |

**No value from a dropped or superseded prefix reaches a generated file.** The monolith's `beeswarm/discord.yml` holds a bot token and `sprukkit/core/permission.yml` holds five player UUIDs, the latter as *mapping keys* under `groupMembers`; this tool reads key paths, type discriminators and placeholder *names*, so neither can appear here, and `check_superseded` asserts it over the whole tree it produces, `configs/README.md` and this file's own source included.

The narrower claim is the one that is true of the rest of this region: values from `reconciled` and `partial` prefixes *are* quoted, because a divergence is the finding. There are exactly two such sites, and neither prefix is one that holds a secret — `check_realm` (readableName, maxPlayers, groupName, extraSlots) and `check_world` (the map ids). `partial` rows quote no values at all, only counts.

### Findings the checklist cannot hold


### Dynamic stat names, and the gaps in them

The monolith composed three stat names per pollen colour at runtime, so its YAML holds only the literals it happened to reach. Composed over all eight `PollenColor` values that is 8 + 8 + 8 = **24** names, and the monolith declared **8 / 6 / 3** of them. Every name below is declared here, and the ones the monolith left out are marked as gaps rather than filled with an invented number:


| Composed name | In the monolith | In `simulator.stat` | Monolith value |
|---|---|---|---|
| `WHITE_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_WHITE_CONVERSION` | yes | yes | default 0, max 0.9 |
| `WHITE_FIELD_CAPACITY` | yes | yes | default 0, max None |
| `RED_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_RED_CONVERSION` | yes | yes | default 0, max 0.9 |
| `RED_FIELD_CAPACITY` | yes | yes | default 0, max None |
| `BLUE_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_BLUE_CONVERSION` | yes | yes | default 0, max 0.9 |
| `BLUE_FIELD_CAPACITY` | yes | yes | default 0, max None |
| `BOMB_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_BOMB_CONVERSION` | yes | yes | default 0, max 0.9 |
| `BOMB_FIELD_CAPACITY` | **no — a gap** | yes | — |
| `BEE_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_BEE_CONVERSION` | **no — a gap** | yes | — |
| `BEE_FIELD_CAPACITY` | **no — a gap** | yes | — |
| `TOOL_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_TOOL_CONVERSION` | **no — a gap** | yes | — |
| `TOOL_FIELD_CAPACITY` | **no — a gap** | yes | — |
| `FLAME_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_FLAME_CONVERSION` | yes | yes | default 0, max 0.9 |
| `FLAME_FIELD_CAPACITY` | **no — a gap** | yes | — |
| `BUBBLE_POLLEN` | yes | yes | default 1, max None |
| `INSTANT_BUBBLE_CONVERSION` | yes | yes | default 0, max 0.9 |
| `BUBBLE_FIELD_CAPACITY` | **no — a gap** | yes | — |

So the gaps are **7** of the 24 composed names -- 8 colours x 3 templates -- and all of them fall in `INSTANT_<COLOR>_CONVERSION` (6 of 8 present) and `<COLOR>_FIELD_CAPACITY` (3 of 8 present). All 8 `<COLOR>_POLLEN` names are present; the missing ones are exactly the 7 the monolith never reached. A name no wave reads costs nothing to declare -- `PollenColor`'s own javadoc says so -- which is why the catalogue declares all 24 rather than the 17 the monolith has. Every gap is declared with this platform's placeholder `defaultValue`/`maxValue`, not a monolith number, because there is no monolith number to migrate.

<!-- END GENERATED -->
