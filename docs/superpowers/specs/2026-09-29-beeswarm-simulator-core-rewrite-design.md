# Beeswarm → simulator-core Rewrite — Design

**Date:** 2026-09-29
**Status:** Approved (design), awaiting implementation plan
**Branch:** `refactor/simulator-core`
**Base commit:** `e08774ee` (monolith `beeswarm`, branch `5.0.0`)

---

## 1. Summary

Rebuild the Beeswarm Minecraft simulator from a blank project onto the
`simulator-core` platform, dropping Spring Boot and the Sprukkit framework
entirely, and porting the monolith's feature set across six dependency-ordered
waves.

The existing 12 283-LOC port in this repository is **discarded**. The monolith
at `e08774ee` is the single source of truth for behaviour.

The reference implementation for all platform conventions is
`~/IdeaProjects/cristalix/simulators/alien-simulator`.

---

## 2. Locked decisions

| # | Decision | Choice |
|---|---|---|
| 1 | Repository | Stay in `simulators/beeswarm-simulator`; graft monolith history, branch from `e08774ee` |
| 2 | Feature source | Monolith `e08774ee` only; existing port discarded |
| 3 | Target end state | Full parity, delivered in six waves |
| 4 | Composition root | Single `BeeSwarmSimulatorModule` class (matches `alien-simulator` game side) |
| 5 | Localization | Hardcoded strings; no i18n layer, no codegen |
| 6 | Coordinates | `dev.matswuuu.simulator.beeswarm` package and group |
| 7 | Testing | JUnit 5 + Mockito; mandatory core-math tests; compile gate per wave |
| 8 | Event server | Skipped — ship `commons` / `plugin` / `mod` only |
| 9 | Config location | In-project `configs/`, served by `ClasspathConfigProvider` |

---

## 3. Context and measurements

### 3.1 The two repositories

| | `~/IdeaProjects/cristalix/beeswarm` @ `e08774ee` | `simulators/beeswarm-simulator` @ `f7dc28e` (discarded) |
|---|---|---|
| Built on | Sprukkit `0.0.9-test` + `custom-blocks` + Spring Boot 3.5.3 | `simulator-core` `1.0.0-SNAPSHOT` |
| Size | 2167 files, 1200 `.java`, 63 042 LOC | 302 files, 228 `.java`, 12 283 LOC |
| Mongo | Spring Data reactive repositories | `MongoModule` → `IPlayerDataService` |
| Tests | none | 4 suites (uncommitted) |
| Branches sharing history | — | none — unrelated lineages |

The two repos share zero commits. `refactor/simulator-core` is grafted so that
every ported file retains git blame back to its monolith origin.

### 3.2 Framework entanglement

Measured across all 1200 `.java` files at `e08774ee`:

| Count | Share | Condition |
|---:|---:|---|
| 620 | 52% | import `dev.matswuuu.sprukkit` — no equivalent in simulator-core; rewrite |
| 469 | 39% | import `org.springframework` — dropped entirely |
| 365 | 31% | import both — fully rewritten |
| **476** | **40%** | import neither — liftable near-as-is |

Spring beans in the monolith: 354 `@Component`, 60 `@Service`, 28
`@Configuration`, 1 `@Repository`, 2 `@JsonComponent` ≈ **445 managed beans**,
plus 6 `@JsonMixin` and 12 data converters.

`simulator-core` contains **zero** Spring and zero Guice. There is no
composition container, no annotation scanning, and no `ServiceLoader`; objects
are constructed with plain `new` and registered in an explicit order.

### 3.3 Clean/dirty split by subsystem

Plugin-side package, clean / total:

- **Near-clean:** `data` 4/4, `utils` 9/15, `security` 5/8, `celebration` 5/10,
  `perk` 2/4, `beeswarm-constants` **148/148**, `beeswarm-core-packet` **12/12**
- **Half-dirty:** `entity` 29/62, `hive` 21/44, `field` 12/34, `shop` 11/30,
  `quest` 9/35, `amulet` 5/20
- **Almost fully rewritten:** `item` **8/62**, `bee` 5/38, `description` 4/26,
  `user` 4/24, `stat` 2/14; **zero** clean for `command` (18), `listener` (12),
  `bytebuf` (4), `donate` (11), `challenge` (11), `glossary`, `realm`,
  `passive`, `discord`

Client side is far healthier: `mod-ui/element` 6/6, `quest` 14/20, `hud` 12/33,
`item` 11/38.

### 3.4 Porting traps

- `@Value` yields 105 grep hits in the monolith; **103 are `lombok.@Value`**.
  Only 2 are Spring property injection
  (`discord/configuration/JDAConfiguration.java:20`,
  `BeeSwarmDonateConfiguration`).
- `ru.cristalix.core:custom-blocks:1.4.8` is declared but imported by **zero**
  files.
- `jgrapht-core` is `compileOnly` and imported nowhere.
- The queue repository's `save()` / `findById()` are `Mono.just` / `Mono.empty`
  stubs — the monolith's queue server has no persistence.
- `ProtectionAspect` has 3 implementors and **0** usages of `@Protecting`.
- Only `en_US` localisation exists and its content is Russian.

---

## 4. Repository and git topology

```
~/IdeaProjects/cristalix/simulators/beeswarm-simulator/
  master                    f7dc28e  abandoned first attempt, untouched
  archive/first-attempt-wip ba698ba  4 uncommitted JUnit suites + settings page, preserved
  origin                    gitlab.com/matswuuu_cristalix/simulators/beeswarm-simulator
  monolith                  git remote → ~/IdeaProjects/cristalix/beeswarm
  refactor/simulator-core   e08774ee  all work happens here
```

Executed sequence:

```sh
git switch -c archive/first-attempt-wip     # commit WIP, incl. untracked tests
git switch master
git remote add monolith ~/IdeaProjects/cristalix/beeswarm
git fetch monolith 5.0.0                    # 5.0.0 == e08774ee
git switch -c refactor/simulator-core FETCH_HEAD
```

A local-path remote will not serve an arbitrary SHA (`allowReachableSHA1InWant`
is off), so the fetch targets the branch that points at `e08774ee` rather than
the SHA itself.

The monolith tree remains present on the branch for the duration of Wave 0 and
is removed by Wave 0 task 1, which replaces it with the blank scaffold. After
that, monolith sources remain readable at
`~/IdeaProjects/cristalix/beeswarm` and via
`git show refactor/simulator-core~1:<path>`.

---

## 5. Module layout

Three modules, following `alien-simulator`; `event-commons` / `event-mod` /
`event-plugin` are omitted per decision 8.

| Module | Java | Packaging | Entrypoint | Artifact |
|---|---|---|---|---|
| `commons` | 8 | plain jar | — | jar |
| `plugin` | 25 | ShadowJar | `dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorPlugin` | `game-server/plugins/Simulator-plugin.jar` |
| `mod` | 8 | Cristalix Bundler | `dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorMod` | `game-server/mods/Simulator-mod.jar` |

- `group` = `dev.matswuuu.simulator.beeswarm`
- `version` = `1.0.0-SNAPSHOT`
- `settings.gradle.kts` applies `org.gradle.toolchains.foojay-resolver-convention`
  1.0.0 — mandatory, since the CI image ships only JDK 25 and must
  auto-provision the Java 8 toolchain for `commons` and `mod`.
- `gradle/libs.versions.toml` declares exactly three entries: `lombok`
  1.18.44, `jakarta.validation` 3.1.1, `cristalix-bundler` 6.1.4. The rest of
  `alien-simulator`'s version catalog is inherited dead weight.

Build files are near-verbatim copies of `alien-simulator`'s, because that build
encodes four fixes that must not be re-derived:

1. The `ext { sourcePath, outputPath, dockerName }` contract consumed by
   `deployment.gradle` and CI.
2. Mandatory `relocate("com.fasterxml" / "tools.jackson" / "jakarta" /
   "com.github.ben-manes.caffeine")` in `shadowJar`, or CoreAPI's
   `custom-blocks` clobbers DiamondPaper server classes.
3. `mergeServiceFiles()`.
4. The ~120-line ASM `stripDebugAttributes` routine in `mod/build.gradle.kts`,
   plus the Java 8 `rt.jar` fallback. Without the fallback ProGuard fails with
   roughly 34 000 unresolved references on a stripped CI JDK, because the
   bundler feeds the daemon JVM's `jmods/` to ProGuard as its platform library
   and that directory is absent.

**Deviation from `alien-simulator`:** omit
`compileJava { dependsOn("clean") }`. It was added there to defeat stale Lombok
artifacts, but it forces a full rebuild on every compile and will be
counterproductive when many agents invoke Gradle concurrently.

### 5.1 Infrastructure

Copied from `alien-simulator`: `deployment.gradle` (applied from
`allprojects`), `docker/plugin/Dockerfile`, `docker-compose.yml` with
`dev`/`test`/`prod` overlays, `.gitlab-ci.yml`, `entrypoint.sh`, `jvm.options`,
`server-config/`.

CI builds jars in a `build` job and ships them as artifacts; the Dockerfile does
**not** run Gradle in-image, because that would resolve the dependency graph
from `repo.c7x.dev` a second and third time per pipeline and trip that
repository's rate limiter.

`gradle.properties` uses the comma-separated alias convention: each key holds a
list of candidate names and the build takes the first that resolves from the
environment or from properties.

---

## 6. Boot sequence

```java
public class BeeSwarmSimulatorPlugin extends SimulatorPlugin {
    @Override
    public void init() {
        ObjectMapperModule mapperModule = registerModule(new ObjectMapperModule());
        ObjectMapper objectMapper = mapperModule.buildMapper();

        BeeSwarmConfigModule configModule = registerModule(new BeeSwarmConfigModule(objectMapper));
        MongoModule mongoModule = registerModule(
                new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmSimulatorModule(
                this, objectMapper, configModule, mongoModule.getC7xDatabase()));
    }
}
```

Order is load-bearing, because `SimulatorPlugin.registerModule` calls
`init()` eagerly:

1. `ObjectMapperModule` — every `NamedType` for game objects and documents
2. `BeeSwarmConfigModule` — needs the mapper; eagerly loads and merges all
   config files
3. `MongoModule` — needs `configModule.getMongoConfig()`; installs
   `IPlayerDataService` into CoreAPI
4. `WadaModule(this, true)` — `true` on the game server
5. `BeeSwarmSimulatorModule` — consumes all of the above

---

## 7. Composition root

`BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule>` is the
only wiring class. `SimulatorModule.preInit()` (722 LOC in the base class)
constructs the platform's ~40 services; this subclass adds to it.

It implements exactly the three abstract methods:

- `getPlayerFactory()`
- `getPlayerInitializer()`
- `getPlayerService()`

Three constraints prevent it degenerating into a 381-line monolith:

1. **Composition only.** No gameplay logic. Any conditional or loop over game
   state belongs in a service.
2. **`registerBeans()` is split into labelled ordered private methods:**
   `registerGameObjectTypes()`, `registerDocumentTypes()`, `registerServices()`,
   `registerMenus()`, `registerListeners()`, `registerSchedulers()`,
   `registerDonateProcessors()`, `registerHudProviders()`. Each stays under
   ~60 LOC and the ordering is explicit in source rather than emergent from
   field-initialisation order.
3. **No 28-argument constructor.** `alien-simulator`'s
   `getPlayerInitializer()` takes 29 positional arguments, and 9 of its call
   sites re-cast `(AlienSimulatorPlayerService) playerService`. Instead the
   module holds a single `GameServices` record and passes that. This adds one
   indirection, removes every cast, and keeps the signature stable as Waves 2–5
   add services.

---

## 8. Cross-repo change to `simulator-core`

`BaseConfigModule.init()` hardcodes `GitConfigProvider`, and its
`configService` field is `private` with only a `@Getter`, so a subclass cannot
substitute a provider. `dev.matswuuu.config` already ships
`ClasspathConfigProvider` and `PathConfigProvider` alongside `GitConfigProvider`,
so the fix is a five-line seam:

```java
// simulator-core: BaseConfigModule
protected ConfigProvider createConfigProvider(ConfigFormatRegistry registry) {
    return GitConfigProvider.builder()
            .formatRegistry(registry)
            .username(username).token(token)
            .gitUrl(gitUrl).branch(branch)
            .filter(getConfigFilter())
            .build();
}
// init() now calls createConfigProvider(registry) instead of building GitConfigProvider inline
```

```java
// beeswarm: BeeSwarmConfigModule
@Override
protected ConfigProvider createConfigProvider(ConfigFormatRegistry registry) {
    return new ClasspathConfigProvider("configs", registry).filter(getConfigFilter());
}
```

Default behaviour is unchanged, so `alien-simulator` and `new-year-simulator`
are unaffected. This is the only change made to `simulator-core` by this project.

---

## 9. Package layout

```
dev.matswuuu.simulator.beeswarm                       (:plugin)
├── BssChannel.java               101 channels; string values preserved verbatim
├── BeeSwarmSimulatorPlugin.java
├── GameServices.java             the record from §7
├── config/          BeeSwarmConfigModule, per-feature config DTOs
├── player/          BeeSwarmPlayer, Factory, Service, Initializer
│                    persistence/BeeSwarmPlayerDocument
├── stat/  field/  bee/  hive/  user/  utils/        Wave 1
└── quest/  item/  amulet/  shop/  entity/  structure/ …   Waves 2–3

dev.matswuuu.simulator.beeswarm                       (:commons)
├── payload/  data/  util/       shared DTOs, no server dependencies
```

Channel names keep their existing `"bss:<name>"` values. The client mod and the
resource pack already assume them, and renaming would silently break both.

---

## 10. Platform substitution table

Every row is a mechanical replacement verified against `simulator-core`.

| Monolith (Sprukkit / Spring Boot) | simulator-core replacement |
|---|---|
| 445 Spring stereotype beans | fields of `BeeSwarmSimulatorModule`, `new`'d in labelled phases |
| `@Scheduled(fixedRate = …)` ×34 | `Bukkit.getScheduler().runTaskTimer(plugin, …)` or the injected `executor` |
| `callEvent()` / `@EventListener`, 30 event classes | `pluginManager.registerEvents(l, plugin)`; `EventContext.subscribe` where scoped |
| `ReactiveMongoRepository`, `@Document`, `@EnableReactiveMongoRepositories` | `SimulatorPlayerDocument` + `MongoModule` → `IPlayerDataService`; per-object docs via `c7xDatabase.upsert(collection, id, {$set: doc})` |
| 12 `@Reading`/`@WritingConverter` pairs | Jackson `NamedType` registered on `ObjectMapperModule` |
| `ModTransferManager.send / sendBulk / sendAll` | `messageService.send(…)` |
| `@PayloadListener`, `@BufferPayload` | `messageService.registerListener(new XPayloadListener(…))` |
| `AdvancedByteBuf` + `ByteBufWriter<T>` (`bytebuf/*`) | `visualObjectService` / batched payloads |
| `@Command` / `@SubCommand` / `@CompleterHandler` / `@Sender`, 45 commands | `ru.cristalix.core.commander.BukkitCommand` with typed `StringArgument` / `EnumArgument` / `TimeArgument`, `setPermission`, registered on `IBukkitCommanderService` |
| `GamePlayer` (Sprukkit base) | `SimulatorPlayer` |
| `@SprukkitApplication` / `AbstractSpringPlugin` | `SimulatorPlugin.init()` |
| `@ConfigurationProperties` + `configs/**.yml` | `ConfigSupplier<T>` + in-project `configs/**` via `ClasspathConfigProvider` |
| `I18n`, `I18N` (1 585 constants), `generateI18n` task | hardcoded strings |
| `sprukkit-management` Gradle plugin (i18n codegen, deploy) | `deployment.gradle` + `.gitlab-ci.yml` + docker |
| `ISocketClient` / `Capability` (boosters, service) | `CoreApi.get().getSocketClient()` |
| `IOpenStatService` / leaderboard | `leaderboardService` inherited from `SimulatorModule` |
| `IRealmService`, `ITransferService`, `RealmId` | same, provided by core |
| Wada `Zone`, `StructureService` | same, via `WadaModule` |
| `jgrapht`, `custom-blocks`, `mongodb-driver-reactivestreams` | dropped — zero imports in the monolith |

---

## 11. Porting method

Three file classes. The **Lift**/**Rewrite** boundary is measured (§3.3); the
**Adapt**/**Rewrite** boundary inside the rewritten set is a judgement call, not
a measurement, and is refined per subsystem as each Wave begins.

Of the 1200 files, 724 import Spring, Sprukkit, or both, and 476 import neither.

- **Lift — 476 files (40%), measured.** Near-verbatim
  `dev.matswuuu.beeswarm` → `dev.matswuuu.simulator.beeswarm`; no Spring or
  Sprukkit imports. All of `beeswarm-constants` (148),
  `beeswarm-core-packet` (12), `controller/bee/*`, `mod-ui/element` (6/6), and
  most of `mod-ui/quest` (14/20).
- **Adapt** — the subset of the 724 whose only framework usage was `@Component`,
  `@Scheduled`, `@Value` or an event type. Same design, plumbing replaced per
  §10. Judgement call, refined per subsystem.
- **Rewrite** — the remainder, including every file importing Sprukkit at all,
  since `ModTransferManager`, `AdvancedByteBuf`, `@Command`, `GamePlayer` and
  `ISocketClient` have no simulator-core equivalent. Concentrated in `item`
  (54), `bee` (33), `quest` (26), `field` (22), `description` (22), `user` (20),
  `hive` (23), `shop` (19), `structure` (17), the 19 `hive/bee/ability`
  classes, plus all of `command` (18), `listener` (12), `bytebuf` (4),
  `donate` (11) and `challenge` (11).

---

## 12. Wave plan

| Wave | Contents | Gate |
|---|---|---|
| **0** | Skeleton | build green; server boots, connects to Mongo, `/sim reload` round-trips |
| **1** | Core loop: pollen → honey | a bee gathers pollen and a player converts it to honey end-to-end |
| **2** | Progression: `item`, `amulet`, `tool`, `quest`, `battlepass`, `badge`, `shop`, `booster`, `perk`, and the 19 `hive/bee/ability` classes that add the `Ability` handler | player inventory round-trips |
| **3** | World content: `entity/mob/enemy`, `effect`, `token`, `phenomenon`, `structure/*`, `donate`, `flame`, `bubble`; adds the `Attack` handler | a mob spawns, fights, dies, and rewards |
| **4** | Presentation: full `mod-ui`, HUD, menus, resourcepack | every menu opens with live data |
| **5** | Extras: easter, passive abilities, hide areas, sprinkler/sprout, glossary, security | parity review against `e08774ee` |

Waves 0 and 1 are specified in full below. Waves 2–5 receive their own spec and
plan when reached. Wave 2 is expected to be re-scoped because `item` is 54/62
rewritten — it is large enough to warrant its own plan rather than riding the
wave.

`challenge`, `discord`, `queue` and `beeswarm-service` were removed from the
wave map during self-review. They are candidates for permanent drop rather than
port: `challenge/ant` is 11 files with 0 clean, the queue repository's
persistence is stubbed to `Mono.just` / `Mono.empty`, and `discord` is two files
of JDA slash commands. If a later parity review shows a real gap, they re-enter
scope there.

### 12.1 Wave 0 — Skeleton

1. Delete the monolith tree; create the blank scaffold.
2. `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties`,
   `gradle/libs.versions.toml`, `lombok.config`.
3. `commons`, `plugin`, `mod` build files per §5.
4. `plugin.yml`; mod bundle configuration.
5. `BeeSwarmSimulatorPlugin`, `BeeSwarmConfigModule`, and a stub
   `BeeSwarmSimulatorModule` implementing the three abstract methods.
6. `simulator-core` `createConfigProvider` seam per §8.
7. Infrastructure per §5.1.
8. `AGENTS.md`.
9. `configs/` skeleton: base keys only — `core.realm`,
   `simulator.permission`, `simulator.whitelist`, `simulator.resourcePack`,
   `simulator.database.mongo`, plus the wada configs registered by
   `WadaConfigModule`.
10. Smoke test: boot with one Wada field zone and one hive zone, to surface
    Wada version skew before Wave 1 builds on it.

### 12.2 Wave 1 — Core loop

The actual game: collect pollen, make honey.

1. **commons foundations** — `util/*` (`V3`, `NumberFormatter`, `Humanizer`,
   `TimeUtil`, `BeeUtil`, `probability`, `range`), `BssChannel`.
2. **stat** — `StatName`, `StatMap`, `CalculationUtil` (the math core),
   `StatConfig`.
3. **player** — `BeeSwarmPlayer`, document, factory, service, initializer.
4. **field** — `FlowerBlock` with regrowth and state, `FieldService` (expands
   each `CylinderBB` into `FlowerBlock`s, colours via `ProbabilityMap`), sprouts.
5. **bee** — `controller/bee/*` lifted verbatim, `ServerBeeEntityController`,
   `BeeService`, `BeeList`, and the two handlers Wave 1 can support:
   `ServerBeeHiveHandler` and `ServerBeeGatherHandler`.
   `ServerBeeAbilityHandler` and `ServerBeeAttackHandler` are deferred —
   see §12.4.
6. **user/PollenManager** — the single funnel for all pollen.
7. **hive** — `HiveManager` (Wada `Zone`), `PollenConversionService`, hive slots.
8. Payload bridge and client echo.
9. Tests for all core math (see §15).

**Deliberate deviation — `StatName` registry.** The monolith builds stat names
dynamically from YAML strings (`"%s_POLLEN".formatted(flowerColor)`,
`"%s_FIELD_CAPACITY"`), which is why its `I18N.java` can never be exhaustive.
Wave 1 replaces this with a programmatic registry: `StatName.pollen(Color)`
returns an interned name, and every name referenced by config is validated once
during `registerBeans()`. Behaviour is identical; YAML typos fail at startup
instead of silently resolving to no stat.

**Spike required before Wave 1 completes — bee tick rate.** The monolith runs
`ServerBeeEntityController` at `@Scheduled(fixedRate = 25)`, i.e. **40 Hz,
sub-tick**, while the client independently re-simulates the identical
`move(playerId, i, bee, 0.5F)` call. Bukkit's scheduler cannot run faster than
one tick (50 ms). Porting the server to tick granularity while the client
retains a 40 Hz timestep will visibly desync every bee. The spike must
determine the client's actual timestep and fix both sides on one value. If the
client cannot be pinned, the fix may reach into `simulator-core`'s mod layer.

### 12.3 Config migration

`ConfigurationService` deep-merges every provider resource into one tree, then
binds each `ConfigSupplier` by looking up its prefix as a **path inside that
merged tree**, not as a filename. The monolith's Spring
`@ConfigurationProperties` layout does not survive this.

Concretely, in `alien-simulator` `simulator.incubator.autoGrower` lives in
`alien/incubator.yml`, and `alien/ore.yml` simultaneously holds
`simulator.ore`, `wada.tycoonPlate` and `wada.zone`.

Wave 1 therefore includes a config migration: the monolith's ~40 YAML files
re-keyed from `beeswarm.*` to `simulator.beeswarm.*` and reshaped into the
merged-tree layout. `${ENV_VAR}` placeholders and per-file `profiles:` blocks
are preserved. Some values are not mechanical, because stat names are dynamic.

### 12.4 Deferred bee handlers

`ServerBeeAbilityHandler` and `ServerBeeAttackHandler` are not ported in Wave 1:
the former imports `hive.bee.ability.AbilityService` and the latter imports
`entity.mob.enemy.EnemyMob`. Neither subsystem exists yet. The chain grows as
handlers become available, with no change to `BeeEntityController`; see §13.5.

---

## 13. Data flow

### 13.1 Boot

```
environment ─► ObjectMapperModule      registerSubtypes for all game/document types
            ─► BeeSwarmConfigModule    ClasspathConfigProvider("configs")
                                       → deep-merge all YAML into ONE tree
                                       → resolve ${ENV} placeholders
                                       → apply PROFILE overrides
                                       → jakarta-validate every ConfigSupplier
            ─► MongoModule             build mapper, connect, install IPlayerDataService
            ─► WadaModule(this, true)
            ─► BeeSwarmSimulatorModule platform's ~40 services + ours
```

`SimulatorPlugin.PROFILE` comes from the `PROFILE` environment variable and is
applied as a config profile in `BaseConfigModule.init()`.

### 13.2 Player lifecycle

join → `SimulatorPlayerInitializer` → factory builds `BeeSwarmPlayer` from
`BeeSwarmPlayerDocument` via `IPlayerDataService` → settings applied → resource
pack pushed → realm transfer → gameplay listeners armed.

On quit: dirty objects flushed asynchronously on the injected virtual-thread
`executor`, then `destroy()`.

### 13.3 Persistence

Two-tier, as in `alien-simulator`:

- **Player document** — hot state on `BeeSwarmPlayerDocument`.
- **Per-object documents** — world-placed entities (`BeeDocument`,
  `EggDocument`), written via
  `c7xDatabase.upsert(collection, id, {$set: doc})` off the main thread.

The monolith's 12 `@Reading`/`@WritingConverter` pairs are replaced by Jackson
`NamedType` subtypes registered on `ObjectMapperModule`.

### 13.4 The core loop, per tick

```
ServerBeeEntityController.tick(playerId)
  └─ BeeEntityController.move(id, i, bee, timestep)      ← lifted verbatim
       └─ handlers.sort(comparingInt(BeeHandler::getPriority))   ← ascending
       └─ for handler in handlers                       ← Hive/Ability, Attack, Gather
            if handler.handle(...) returns non-null → break
       └─ interpolate + setPosition                      ← client re-runs the identical call

Hive   → returns null unless the bee is converting → chain falls through
      → PollenConversionService.convert(user, bee)
      → honey × HONEY_PER_POLLEN → addHoney / setPollen(−)
Gather → FieldService.getFlowerBlock(loc)
      → PollenManager.collectPollen(…)                   ← single funnel
      → CalculationUtil.calculate(…)
```

**Handler priorities are inverted relative to intuition.** The monolith assigns
`Integer.MAX_VALUE` to `Gather`, `MAX_VALUE - 2` to both `Hive` and `Ability`,
and `MAX_VALUE - 1` to `Attack`; the chain sorts **ascending**, so the real
evaluation order is `Hive`/`Ability` (tied, first) → `Attack` → `Gather`
(last). The intuitive reading "gather before anything else" is wrong. Because
`BeeEntityController` uses `List.sort`, which is stable, the `Hive`/`Ability`
tie resolves by registration order.

This ordering is preserved verbatim in the port rather than "corrected", because
the client mod independently runs the identical chain and any reordering would
desynchronise it.

`PollenManager.collectPollen` is the only path that creates pollen, including
the instant-conversion chain ordered `GOO` → `INSTANT_CONVERSION` →
`INSTANT_<COLOR>_CONVERSION` → ad-hoc instant stats → `GOO_CONVERSION`. Keeping
it a single funnel is what makes the economy auditable and is preserved exactly.

### 13.5 Handler chain coverage by wave

`BeeEntityController` builds its handler list from whatever is registered, so
the chain grows across waves without any changes to the controller itself.

| Wave | Chain (in evaluation order) | Deferred because |
|---|---|---|
| 1 | `Hive`, `Gather` | — |
| 2 | `Hive`, `Ability`, `Attack`, `Gather` | `Ability` needs `hive.bee.ability.AbilityService` and the 19 abilities; `Attack` needs `entity.mob.enemy.EnemyMob` |
| 3 | `Hive`, `Ability`, `Attack`, `Gather` (full) | — |

Wave 1's chain of `Hive`, `Gather` already satisfies the wave gate: a bee
converts at the hive when the player is inside the `hiveconvert` zone, and
otherwise falls through to gathering.

---

## 14. Failure handling

| Failure | Behaviour |
|---|---|
| Invalid config / failed jakarta validation | **Fail fast at boot.** Inherited from `ConfigurationService.reload()`. Never boot into a half-configured server. |
| Unknown stat name in YAML | **Fail fast at boot.** The new `StatName` registry validates every referenced name during `registerBeans()`, turning what the monolith silently treats as "no stat" into a startup crash. |
| Mongo unreachable | **Fail fast.** `MongoModule` receives a 10 s timeout, as in `alien-simulator`; on timeout the server refuses to open realms. A beekeeping game that silently loses player data is worse than one that does not start. |
| Bee handler returns `null` | No-op; the chain continues. This is the existing `BeeHandler` contract, not an error. |
| Exception inside a scheduled tick | **Caught, logged, and the tick continues.** Bukkit's `runTaskTimer` permanently cancels a repeating task the first time it throws, so an unguarded exception in the bee loop would silently kill pollen collection for the remaining life of the server. Every ported scheduled task routes through one `SafeScheduler` wrapper. |

---

## 15. Testing

JUnit 5 + Mockito on the `plugin` module, matching `alien-simulator`'s
dependency set: `junit-jupiter:5.11.4`, `mockito-core:5.14.2`,
`junit-platform-launcher:1.11.4`, plus `gg.cristalix:diamondpaper:1.4.16` so
Bukkit types are available at test runtime for mocking the player hierarchy.
`test { useJUnitPlatform() }`.

- **Mandatory unit tests for the core math of every ported subsystem** —
  `CalculationUtil`, `PollenConversionService`, `StatMap`, `FlowerBlock`
  regrowth, probability and range utilities.
- **`BeeEntityController`'s handler chain receives a thorough suite.** It is pure
  logic, platform-free, and its priority semantics are subtle; it is the best
  test target in the port.
- **One integration test per wave gate**, in addition to the unit tests.
- **Compile gate.** No wave advances while `:plugin:compileJava` fails.

The monolith has no tests, so the specification of behaviour is the design
document itself; see §16.

---

## 16. Multi-agent execution model

The rule that makes parallelism safe: **the spine is single-owner, the leaves
are parallel.**

**Spine — never edited by parallel agents, always written by the coordinator:**
`BeeSwarmSimulatorModule` / `GameServices`, `BeeSwarmConfigModule`,
`BssChannel`, `plugin.yml`, every `build.gradle.kts`, and the `configs/` tree.

**Leaves — one agent per subsystem, disjoint package trees, genuinely
independent.** Within a wave, `field`, `bee`, `hive` and `stat` do not read one
another's internals, only the config DTOs and `GameServices`. Between waves
there is a hard barrier.

After each batch: one compile-gate run, then a review pass. Each subsystem lands
as a single commit, so a bad port is one `git revert`.

**Agent briefs are subsystem briefs, not the monolith.** Each brief states the
monolith's observable behaviour, the relevant rows of §10, and the acceptance
test. Without this, agents reverse-engineer intent from Spring-wired code and
invent semantics — the dominant failure mode for a port with no upstream tests.

---

## 17. Risks

| # | Risk | Severity | Handling |
|---|---|---|---|
| 1 | Bee desync from 40 Hz → 20 Hz tick conversion | High | Spike in Wave 1 (§12.2). May reach into `simulator-core`'s mod layer. |
| 2 | `item` is 54/62 rewritten | High | Wave 2, isolated, with its own plan. |
| 3 | Config re-keying across ~40 files, with non-mechanical dynamic stat names | Medium | Wave 1 task, scripted and reviewed. |
| 4 | NMS packet interception for tool digging (`listener/tool/*`) | Medium | Probe early in Wave 2. The monolith hooks raw arm-animation packets via Sprukkit; DiamondPaper/CoreAPI may offer no equivalent. |
| 5 | Wada version skew — structures, blocks, zones | Medium | Wave 0 smoke test with one field and one hive zone. |
| 6 | 63 042 LOC with zero upstream tests | Medium | Subsystem briefs (§16) so behaviour is written down before an agent starts. |

---

## 18. Out of scope

- `event-commons` / `event-mod` / `event-plugin` (decision 8); the monolith has
  no separate event server.
- Any i18n layer, localisation files, or i18n codegen (decision 5).
- Changes to `simulator-core` beyond the §8 provider seam.
- Spring, Guice, or any DI container (none exist in the target platform).
- `beeswarm-service`, `beeswarm-queue`, `discord`, and `challenge/ant` —
  candidates for permanent drop, see §12.
- The discarded port on `master` and in `archive/first-attempt-wip`.
