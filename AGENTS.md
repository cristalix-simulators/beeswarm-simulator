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
  `@Service`, `@Autowired` or `@Bean` anywhere.
- **Jackson 3.** Import `tools.jackson.databind.*`, never `com.fasterxml.*`.
- **No i18n layer.** User-facing strings are hardcoded literals.
- **Configs** live in `plugin/src/main/resources/configs/` and are loaded by
  `ClasspathConfigProvider`. Keys are paths inside a merged tree, not filenames.
- **Channel strings** are `"bss:<name>"` and must not be renamed.
- **Never** call the Bukkit API from the injected `executor`; it is a
  virtual-thread pool for I/O and database writes only.
- **Every scheduled task** goes through `SafeScheduler`, because Bukkit
  permanently cancels a repeating task that throws.

## Test

JUnit 5 + Mockito on the `plugin` module.

```sh
./gradlew :plugin:test
```
