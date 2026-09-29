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
ends in `reload()`. The platform registers 55 prefixes (27 from `ConfigModule`, 4 from
`BaseConfigModule`, 21 from `WadaConfigModule`, 2 from `WadaAddonsConfigModule`, and one game prefix
of ours); 26 of them need at least one value, and an empty collection fails validation just as hard
as a missing one. Everything below exists so the server can boot. Each row still needs real content
before its wave ships.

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
`simulator.permission`, `simulator.whitelist`, `simulator.donate.vip`, `simulator.inventory`,
`simulator.chat` and `simulator.visual.worldDisplay` — every field on those classes is optional or
has a default. They are not tracked here. 4 + 21 + 29 = 54 platform prefixes, plus the one game
prefix below.

A stat name used under `simulator.booster`, `simulator.aura`, `simulator.pet`, `simulator.rebirth`,
`simulator.quest` or `simulator.battlePass` must exist in `simulator.stat` **with the same `type`**:
`Stat.canMerge` rejects a different class, so a mismatched bonus is dropped silently, and
`PercentStatRange.supports()` requires `stat.getClass() == PercentStat.class`, so a mismatched range
is dropped just as quietly. `ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes` enforces it.

| Prefix | File | Owning wave | Status |
|---|---|---|---|
| `simulator.beeswarm.field` | `field.yml` | Wave 1 (Task 9) | **partial — 4 of the monolith's 16 fields, verbatim; the other 12 are deferred with the geometry. See below.** |
| `simulator.stat` | `stat.yml` | Wave 1 (Task 6) | partial — 6 of the monolith's 47 `StatName`s; Task 6 replaces it |
| `simulator.world` | `world.yml` | Wave 1 | real — the starting apiary; later worlds are Wave 1's job |
| `simulator.resource` | `resource.yml` | **unassigned** | placeholder — one `honey` entry |
| `simulator.aura` | `aura.yml` | Wave 2 | placeholder |
| `simulator.battlePass` | `battlePass.yml` | Wave 2 | placeholder |
| `simulator.booster` | `booster.yml` | Wave 2 | placeholder |
| `simulator.guide` | `guide.yml` | Wave 2 | placeholder |
| `simulator.leaderboard` | `leaderboard.yml` | Wave 2 | placeholder |
| `simulator.lootBox` | `lootbox.yml` | Wave 2 | placeholder |
| `simulator.perk` | `perk.yml` | Wave 2 | placeholder |
| `simulator.pet` | `pet.yml` | Wave 2 | placeholder |
| `simulator.quest` | `quest.yml` | Wave 2 | placeholder |
| `simulator.shop` | `shop.yml` | Wave 2 | placeholder |
| `simulator.visual.donateButton` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.object` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.text` | `visual.yml` | Wave 4 | placeholder |
| `simulator.visual.tutorialButton` | `visual.yml` | Wave 4 | placeholder |
| `simulator.donate` | `donate.yml` | Wave 3 | placeholder |
| `simulator.awakening` | `awakening.yml` | not planned | placeholder |
| `simulator.rebirth` | `rebirth.yml` | not planned | placeholder |
| `simulator.event` | `event.yml` | not planned | **blocked — see below** |

`simulator.resource` is the one prefix with no owner. It holds the game's currencies, which Wave 1
introduces; the orchestrator needs to route it.

## `simulator.event` is blocked on the platform, not on this config

`event.yml` cannot bind, and no YAML can fix it. `EventProperties` is abstract and carries
`@JsonTypeInfo(use = NAME, property = "type")` with an empty `@JsonSubTypes`, so the platform
delegates event subtypes to each game. `AlienSimulatorPlugin` registers four of them on its
`ObjectMapper` (`EggRescueProperties`, `GalacticBossProperties`, `MeteorShowerProperties`,
`StarExpeditionProperties`); Beeswarm has no events, so no subtype is registered and the load fails
with:

```
Could not resolve type id '...' as a subtype of `dev.matswuuu.simulator.event.config.EventProperties`:
known type ids = []
```

`EventConfig.events` is `@NotEmpty`, so leaving it empty does not help either. Registering a
subtype is **not sufficient on its own**: `EventProperties.titleItemStack` is also `@NotNull`, so
without that key the load fails a second time, on validation instead of on the type id.
`event.yml` supplies it, and its single entry is otherwise complete. The fix is one of:

- drop `@NotEmpty` from `EventConfig.events` in `simulator-core` (a game that ships no events then
  needs no entry), or
- give Beeswarm a concrete `EventProperties` subclass and register it via
  `ObjectMapperModule.configure(builder -> builder.registerSubtypes(...))`, the way
  `AlienSimulatorPlugin` does.

`ConfigResourcesTest.KNOWN_GAP` records this, and the gap stays open until one of the two lands.

### What is proven, and what is not

**Proven:** `ConfigurationService.reload()` throws on `simulator.event`. It is the *only* prefix
it throws on — `ConfigResourcesTest.everyRegisteredConfigPrefixValidates` asserts that the set of
failing prefixes is exactly `{simulator.event}`, so 50 of the 55 registered prefixes bind and 4
are skipped for environment reasons. `simulator.beeswarm.field` was added to that set by Task 9 and
binds: `FieldConfigTest` additionally feeds the shipped `field.yml` to a real `FieldService`, so
"it binds" and "the game can use it" are both covered.

**Not proven:** that the server refuses to boot because of it. As of Task 4 no boot gets far
enough to reach config binding, for two reasons that have nothing to do with this prefix — the
composition root's three `getPlayer*` methods throw from `SimulatorModule.preInit()` and
`postInit()`, and CoreAPI blocks indefinitely in `ISocketClient.waitForHandshake()` on a host that
cannot reach `tower.c7x.dev:8587`. The two blockers mask each other: a boot that failed here
would look identical to one that died earlier.

So this is a **config-binding** failure, not a confirmed **boot** failure. Do not upgrade the
wording above to "the server will not start" until a boot has actually got past both blockers.

## `simulator.beeswarm.field` — 4 of 16 fields, verbatim; the shape is invented

`field.yml` is the only config file Task 9 added, and it is the first game prefix in the table.

**The monolith's `beeswarm/world/field.yml` declares 16 fields. Four shipped: `sunflower`,
`dandelion`, `strawberry` and `ant`.** Those four are copied exactly — names, `beesRequired`
gates, stage caps, and the raw colour weights (`WHITE: 68, RED: 17, BLUE: 15` and so on, a zero
meaning "never draws"). **The other 12 are deferred, not ported.** The deferred set is
`mushroom`, `blueflower`, `clover`, `spider`, `bamboo`, `pineapple`, `stump`, `cactus`,
`pumpkin`, `pinetree`, `rose` and `mountain`; adding one is a config edit, not a port.

One gap in the shipped four is worth naming, because a reader counting `field.yml` will not see
it:

- **No shipped field has `fieldColor: BLUE`.** The monolith had four — `blueflower`, `bamboo`,
  `stump`, `pinetree` — and all four are deferred. `FieldColor.BLUE` is therefore carried in the
  enum and exercised by no config. It has no production effect in Wave 1 either: of the five
  values only `INFINITIVE` decides anything, by selecting `InfinitiveFlowerBlock`.

A zero colour weight — which means "never draws", and which the monolith used to exclude a colour
from a field that is thematically about another one — *is* exercised: `strawberry` ships
`BLUE: 0`, verbatim. The monolith had nine such weights across eight of its sixteen fields
(`mountain` had the only `WHITE: 0`; the other eight are `BLUE: 0` or `RED: 0`). Of the four
shipped fields, `strawberry` is the only one carrying a zero weight.

**`mid`, `radius` and `height` are placeholders and are not the monolith's values.** The monolith
read each field's shape out of the Wada world-objects registry —
`gameWorldService.getUniqueBoundingBox(field.getName())` — and neither that nor the `sprukkit`
`CylinderBB` it returned exists on this platform. The numbers in `field.yml` were chosen so a
field is one flower layer of `radius 8` rather than a whole map, and they have to be replaced with
the real apiary layout before a player can walk onto a field. `FieldArea` reproduces the
monolith's expansion arithmetic, including its three-dimensional radius test, so only the three
numbers are wrong; changing them changes nothing else.

Two *per-entry* keys were dropped rather than migrated, both because the systems behind them are
later waves: `itemDrop` (the reward and item system) and `localizedName` (this project has no
i18n layer — user-facing strings are hardcoded literals). Note that those are keys, not fields —
the distinction matters, because the paragraph above is about which *entries* shipped.
