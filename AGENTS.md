# AGENTS.md — beeswarm-simulator

Minecraft Cristalix server simulator (beeswarm theme). Multi-module Gradle
project on the `dev.matswuuu.simulator` platform.

## Agent Behavior

- Always communicate in English. Never respond in Chinese or any other
  language unless explicitly requested.
- Write all code comments, commit messages, documentation, plans, and TODOs in
  English.
- Preserve the existing language of the repository.

## Modules

| Module | Java | Build tool | Entrypoint | Build output |
|--------|------|------------|------------|--------------|
| `commons` | 8 | plain library | — | `commons-<version>.jar` |
| `plugin` | 25 | ShadowJar | `BeeSwarmSimulatorPlugin` | `plugin-<version>.jar` |
| `mod` | 8 | Cristalix Bundler | `BeeSwarmSimulatorMod` | `mod-bundle-<version>.jar` |

The deploy name is separate: each deployable module's `ext.outputPath` in its
`build.gradle.kts` places it as `game-server/plugins/Simulator-plugin.jar`
and `game-server/mods/Simulator-mod.jar`. `deployment.gradle` and the Dockerfile
use `sourcePath` for the local artifact and `outputPath` for the remote destination.

## Build

```sh
./gradlew :plugin:build    # server plugin
./gradlew :mod:bundle      # client mod
./gradlew build            # everything
```

## Architecture

- **No DI framework.** The composition root is `BeeSwarmSimulatorModule`, wired
  by hand with `new` plus constructor arguments — there is no container to ask.
  No `@Inject`, `@Singleton`, `@Component`, `@Service`, `@Autowired` or `@Bean`
  anywhere. *(`BeeSwarmSimulatorModule` extends simulator-core's
  `SimulatorModule<BeeSwarmConfigModule>`, which wires the platform-generic half
  in `preInit()`, and then `AbstractModule.init()` runs `preInit()` →
  `registerBeans()` → `postInit()` in that order. The subclass's three
  `getPlayer*` methods supply the player service (from `preInit()`), and the
  player factory and initializer (from `postInit()`). That asymmetry is
  load-bearing: `getPlayerService()` runs before `registerBeans()`, so it may
  only use fields the base class already assigned, which is why the initializer
  is handed the module itself — every game service is a field of it, and none of
  those fields exists yet at `getPlayerService()` time. `alien-simulator` solves
  the same problem worse, appending eight game services to a 27-argument call.)*
- **The composition root is the service bundle.** `BeeSwarmSimulatorModule` holds
  what the game builds; there is no separate registry, container or record. A
  service is only *reachable* if something reads it — so a service with no reader
  is a bare `new` (or a local), never a field, and the one named exception
  (`equipment`) is written down in the module's class comment. Do not add a field
  to reach a service whose reader is already a platform registry.
- **Jackson 3.** Import `tools.jackson.databind.*`, never `com.fasterxml.*`.
- **No i18n layer.** User-facing strings are hardcoded literals.
- **Configs** live in `plugin/src/main/resources/configs/` and are loaded by
  `ClasspathConfigProvider`. Keys are paths inside a merged tree, not filenames.
- **Channel strings** are `"bss:<name>"` and must not be renamed. The one
  exception is `BssChannel.CLIENT_INFO`, which is `"mtsw:info"` — frozen from
  the monolith and just as unrenameable, so do not "fix" it to a `bss:` prefix.
- **Never** call the Bukkit API from the injected `executor`; it is a
  virtual-thread pool for I/O and database writes only.
- **Every scheduled task** goes through `SafeScheduler`, because Bukkit
  permanently cancels a repeating task that throws. *(`SafeScheduler` lives in
  this repo, not in simulator-core. `guard` is the Bukkit-free, unit-tested part;
  `scheduleRepeating` needs a live server, so schedule from the main thread and
  never from the injected `executor`.)*

## Test

JUnit 5 + Mockito on the `plugin` module.

```sh
./gradlew :plugin:test
```

## Deployment

`deployment.gradle` is applied to every project from the root `build.gradle.kts`,
and it resolves its SSH settings at **configuration** time — `ext.sshHosts` is a
top-level statement, not a lazy lookup. `./gradlew tasks`, `./gradlew build` and
the CI `build` job all evaluate it. A missing SSH value therefore fails every
Gradle invocation, not just an upload.

**`SSH_HOST` and `SSH_DEST` in `gradle.properties` must stay single-element.**
`getValue` falls back to the literal string only when the alias list has exactly
one entry, so `SSH_HOST=BEESWARM_SIMULATOR_HOST` configures cleanly with nothing
in the environment. Widening either to a two-element alias list removes that
fallback and makes the build unbuildable whenever the alias is unset. This
regression shipped once and was reverted in `35afa35a`; do not reintroduce it.

The consequence is deliberate: an upload task run without those aliases set
targets the literal host name and fails to connect, which is loud. Note that
`gradle.properties` is listed in `.gitignore` but is tracked, so the values
travel with the repository even though the file is nominally ignored.

`BEESWARM_SIMULATOR_HOST` and `BEESWARM_SIMULATOR_DEST` are **not** defined in
this environment or in `~/.gradle/gradle.properties`, so
`uploadTo{Dev,Test,Prod}` and `uploadDockerFilesTo{Dev,Test,Prod}` cannot
actually connect from here. They register and list correctly; nothing has been
deployed.
