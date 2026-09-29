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

| Module | Java | Build tool | Entrypoint | Output |
|--------|------|------------|------------|--------|
| `commons` | 8 | plain library | — | jar |
| `plugin` | 25 | ShadowJar | `BeeSwarmSimulatorPlugin` | `Simulator-plugin.jar` |
| `mod` | 8 | Cristalix Bundler | `BeeSwarmSimulatorMod` | `mod-bundle-<version>.jar` |

## Build

```sh
./gradlew :plugin:build    # server plugin
./gradlew :mod:bundle      # client mod
./gradlew build            # everything
```

## Architecture

- **No DI framework.** Manual wiring in `BeeSwarmSimulatorModule.registerBeans()`
  via `new` plus constructor arguments. No `@Inject`, `@Singleton`, `@Component`,
  `@Service`, `@Autowired` or `@Bean` anywhere. *(The module class and its
  `registerBeans()` hook land in Task 4; the only `*Module` in the tree today is
  `BeeSwarmConfigModule`, and `registerBeans()` is an override point supplied by
  simulator-core's `AbstractModule`.)*
- **Jackson 3.** Import `tools.jackson.databind.*`, never `com.fasterxml.*`.
- **No i18n layer.** User-facing strings are hardcoded literals.
- **Configs** live in `plugin/src/main/resources/configs/` and are loaded by
  `ClasspathConfigProvider`. Keys are paths inside a merged tree, not filenames.
- **Channel strings** are `"bss:<name>"` and must not be renamed.
- **Never** call the Bukkit API from the injected `executor`; it is a
  virtual-thread pool for I/O and database writes only.
- **Every scheduled task** goes through `SafeScheduler`, because Bukkit
  permanently cancels a repeating task that throws. *(`SafeScheduler` lands in
  Task 4; it does not exist in this repo or in simulator-core yet.)*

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
