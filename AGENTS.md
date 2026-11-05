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
| `plugin` | 25 | ShadowJar | `BeeSwarmPlugin` | `plugin-<version>.jar` |
| `mod` | 8 | Cristalix Bundler | `BeeSwarmSimulatorMod` | `mod-bundle-<version>.jar` |

The deploy name is separate: each deployable module's `deployment { }` block in its
`build.gradle.kts` names the artifact (the `bundle` or `shadowJar` output) and its
`remotePath`, `game-server/plugins/app-plugin.jar` or `game-server/mods/Simulator-mod.jar`.

## Build

```sh
./gradlew :plugin:build    # server plugin
./gradlew :mod:bundle      # client mod
./gradlew build            # everything
```

## Architecture

- **No DI framework.** The composition root is `BeeSwarmModule`, wired
  by hand with `new` plus constructor arguments — there is no container to ask.
  No `@Inject`, `@Singleton`, `@Component`, `@Service`, `@Autowired` or `@Bean`
  anywhere. *(`BeeSwarmModule` extends simulator-core's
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
- **The composition root is the service bundle.** `BeeSwarmModule` holds
  what the game builds; there is no separate registry, container or record. A
  service is only *reachable* if something reads it — so a service with no reader
  is a bare `new` (or a local), never a field, and the one named exception
  (`equipment`) is written down in the module's class comment. Do not add a field
  to reach a service whose reader is already a platform registry.
- **Jackson 3.** Import `tools.jackson.databind.*`, never `com.fasterxml.*`.
- **Channel strings** are `"bss:<name>"` and must not be renamed. The one
  exception is `BssChannel.CLIENT_INFO`, which is `"mtsw:info"` — frozen from
  the monolith and just as unrenameable, so do not "fix" it to a `bss:` prefix.
- **Channel names are at most 20 characters**, prefix included (`bss:` counts
  toward the limit). Abbreviate new names in the existing style, e.g.
  `bss:req-gl-sprout` / `bss:res-gl-sprout` for request/response pairs.
- **Never** call the Bukkit API from the injected `executor`; it is a
  virtual-thread pool for I/O and database writes only.

## Test

No tests

```sh
./gradlew :plugin:test
```

## Deployment

Uploads come from the `dev.matswuuu.deployment` plugin
(`~/IdeaProjects/cristalix/deployment-plugin`), applied to the root project and to
each deployable module. `./gradlew uploadTo{Dev,Test,Prod}` builds and uploads every
module; `:mod:uploadToDev` uploads one. `uploadDockerFilesTo{Dev,Test,Prod}` uploads
the docker-compose files.

SSH settings are read only when an upload runs, so a missing value fails that
upload and nothing else. Each `SSH_*` Gradle property names the environment
variable or Gradle property that holds the value. With exactly one alias and
nothing set, the alias itself is used, so an unset `SSH_HOST=BEESWARM_SIMULATOR_HOST`
fails to connect, loudly. Host keys are checked against `~/.ssh/known_hosts`
(override with `SSH_KNOWN_HOSTS`). Note that `gradle.properties` is listed in
`.gitignore` but is tracked, so the values travel with the repository even though
the file is nominally ignored.

`BEESWARM_SIMULATOR_HOST` and `BEESWARM_SIMULATOR_DEST` are **not** defined in
this environment or in `~/.gradle/gradle.properties`, so
`uploadTo{Dev,Test,Prod}` and `uploadDockerFilesTo{Dev,Test,Prod}` cannot
actually connect from here. They register and list correctly; nothing has been
deployed.
