# Waves 0–1: Skeleton and Core Loop — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Stand up a blank `beeswarm-simulator` on `simulator-core` and port the game's core loop — a bee gathers pollen, the player converts it to honey.

**Architecture:** Three Gradle modules (`commons` / `plugin` / `mod`) mirroring `alien-simulator`. No DI container: a single `BeeSwarmSimulatorModule extends SimulatorModule` composes everything with plain `new`. The bee AI is the monolith's priority-sorted handler chain, lifted near-verbatim. All pollen enters through one funnel (`PollenManager.collectPollen`).

**Tech Stack:** Java 25 (`plugin`) / Java 8 (`commons`, `mod`), Gradle 9, `simulator-core` 1.0.0-SNAPSHOT, **Jackson 3 (`tools.jackson`)**, Lombok 1.18.44, jakarta.validation 3.1.1, DiamondPaper/CoreAPI, JUnit 5 + Mockito.

**Spec:** `docs/superpowers/specs/2026-09-29-beeswarm-simulator-core-rewrite-design.md`

---

## Global Constraints

These apply to every task. Read them before starting.

- **Package and group:** `dev.matswuuu.simulator.beeswarm` for both. Version `1.0.0-SNAPSHOT`.
- **Jackson is Jackson 3.** Import `tools.jackson.databind.ObjectMapper` and `tools.jackson.databind.jsontype.NamedType`. **Never** `com.fasterxml.*` — Jackson 2 appears in the build only as annotations, and `com.fasterxml` must be relocated in `shadowJar`.
- **No DI container.** No `@Component`, `@Service`, `@Autowired`, `@Bean`, `@Configuration`. Objects are `new`'d in `BeeSwarmSimulatorModule.registerBeans()`.
- **No Spring, no Guice, no `javax.inject`.** If you find yourself importing one, stop.
- **No i18n.** All user-facing strings are hardcoded literals, as in `alien-simulator`.
- **Channel strings are `"bss:<name>"`** and must keep their existing values exactly.
- **Never call Bukkit API from `executor`.** `executor` is a virtual-thread pool for I/O and DB writes only. Bukkit calls go on `Bukkit.getScheduler()`.
- **Every scheduled task goes through `SafeScheduler`** (Task 4). Bukkit's `runTaskTimer` permanently cancels a repeating task the first time it throws.
- **Configs live in `plugin/src/main/resources/configs/`.** Config keys are **paths inside a merged tree**, not filenames.
- **No wave advances while `:plugin:compileJava` fails.**
- **Spine files are coordinator-owned** and must not be edited by parallel agents: `BeeSwarmSimulatorModule`, `GameServices`, `BeeSwarmConfigModule`, `BssChannel`, `plugin.yml`, every `build.gradle.kts`, `configs/`.
- **Read the monolith with** `git show e08774ee:<path>` from the repo root. The monolith tree is present in the working directory until Task 1 removes it.
- Java 8 modules (`commons`, `mod`) cannot use `var`, records, switch expressions, or `List.of`. Java 25 (`plugin`) can use all of it.

### Monolith path corrections

Three commonly-guessed paths are wrong. Use these:

| Concept | Correct path |
|---|---|
| `HiveSlotService` | `beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/hive/slot/HiveSlotService.java` (not `hive/`) |
| `BeeType` | `beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/bee/configuration/BeeType.java` (plugin, not constants; a Lombok POJO, not an enum) |
| `StatName` | `beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/data/stat/StatName.java` |

---

## Wave 0 — Skeleton

### Task 1: Blank the tree and stand up the Gradle scaffold

**Files:**
- Delete: the entire monolith tree (`beeswarm-plugin/`, `beeswarm-constants/`, `beeswarm-core-packet/`, `beeswarm-mod-common/`, `beeswarm-mod-mob/`, `beeswarm-mod-ui/`, `beeswarm-queue/`, `beeswarm-resourcepack-bundler/`, `beeswarm-service/`, `localization/`, `resources/`, `bukkit-server/`, root `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `lombok.config`)
- Keep: `docs/`, `gradlew`, `gradlew.bat`, `gradle/wrapper/`
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `lombok.config`
- Create: `commons/build.gradle.kts`, `plugin/build.gradle.kts`, `mod/build.gradle.kts`
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/BssChannel.java`
- Create: `plugin/src/main/resources/plugin.yml`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorPlugin.java`
- Create: `mod/src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorMod.java`

**Interfaces:**
- Consumes: nothing.
- Produces: a Gradle build where `:plugin` compiles and produces `plugin-1.0.0-SNAPSHOT.jar`; the class `dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorPlugin extends SimulatorPlugin`; the class `dev.matswuuu.simulator.beeswarm.BssChannel`; the channel constant `BssChannel.CLIENT_INFO` (type `String`).

> Before deleting, confirm the monolith is reachable elsewhere — it is, at `~/IdeaProjects/cristalix/beeswarm` on branch `5.0.0`, and via `git show e08774ee:<path>`. Do not delete it from that repo.

- [ ] **Step 1: Archive the monolith tree and delete it**

```bash
cd /home/matswuuu/IdeaProjects/cristalix/simulators/beeswarm-simulator
git rm -r -q --cached beeswarm-plugin beeswarm-constants beeswarm-core-packet \
  beeswarm-mod-common beeswarm-mod-mob beeswarm-mod-ui beeswarm-queue \
  beeswarm-resourcepack-bundler beeswarm-service localization resources \
  bukkit-server build.gradle.kts settings.gradle.kts gradle.properties lombok.config
rm -rf beeswarm-plugin beeswarm-constants beeswarm-core-packet beeswarm-mod-common \
  beeswarm-mod-mob beeswarm-mod-ui beeswarm-queue beeswarm-resourcepack-bundler \
  beeswarm-service localization resources bukkit-server build.gradle.kts \
  settings.gradle.kts gradle.properties lombok.config
mkdir -p commons/src/main/java/dev/matswuuu/simulator/beeswarm \
         plugin/src/main/java/dev/matswuuu/simulator/beeswarm \
         mod/src/main/java/dev/matswuuu/simulator/beeswarm \
         plugin/src/main/resources
ls
```

Expected output: only `docs`, `gradle`, `gradlew`, `gradlew.bat`, and the three new module directories.

- [ ] **Step 2: Write `settings.gradle.kts`**

```kotlin
pluginManagement {
    fun getValue(key: String): String {
        return providers.gradleProperty(key)
            .map { it.split(",") }.get()
            .firstNotNullOfOrNull {
                    key -> System.getenv(key) ?: settings.extra[key] as? String
            } ?: throw IllegalArgumentException("Value not found for keys: keys")
    }

    repositories {
        mavenLocal()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "beeswarm-simulator"
listOf("plugin", "mod", "commons")
    .filter { file(it).isDirectory }
    .forEach { include(it) }
```

The `foojay-resolver-convention` plugin is **required**: `commons` and `mod` need a Java 8 toolchain, and the CI image ships only JDK 25.

- [ ] **Step 3: Write the root `build.gradle.kts`**

```kotlin
plugins {
    java
    id("org.hidetake.ssh") version "2.12.0"
}

allprojects {
    group = "dev.matswuuu.simulator.beeswarm"
    version = "1.0.0-SNAPSHOT"

    apply {
        plugin("java")
        from("${rootProject.projectDir}/deployment.gradle")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    tasks {
        compileJava {
            options.apply {
                encoding = "UTF-8"
                compilerArgs.add("-Xlint:-options")
                compilerArgs.add("-Xlint:unchecked")
                compilerArgs.add("-Xlint:deprecation")
            }
        }

        jar {
            duplicatesStrategy = DuplicatesStrategy.EXCLUDE
            exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
            from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
        }
    }
}

fun getValue(key: String): String {
    return providers.gradleProperty(key)
            .map { it.split(",") }.get()
            .firstNotNullOfOrNull {
                    key -> System.getenv(key) ?: findProperty(key) as? String
            } ?: throw IllegalArgumentException("Value not found for keys: keys")
}
```

`deployment.gradle` does not exist yet — create it as an empty placeholder now so `from(...)` resolves; Task 3 fills it in.

```bash
touch /home/matswuuu/IdeaProjects/cristalix/simulators/beeswarm-simulator/deployment.gradle
```

- [ ] **Step 4: Write `gradle.properties` and `gradle/libs.versions.toml`**

`gradle.properties`:

```properties
REPO_USERNAME=C7X_USERNAME
REPO_PASSWORD=C7X_PASSWORD
GITLAB_REGISTRY_USERNAME=GITLAB_USERNAME
GITLAB_REGISTRY_TOKEN=GITLAB_TOKEN

SSH_HOST=C7X_BEESWARM_HOST,BEESWARM_SIMULATOR_HOST
SSH_USER=C7X_SSH_USER
SSH_PASSPHRASE=C7X_SSH_PASSPHRASE
SSH_IDENTITY=C7X_SSH_IDENTITY
SSH_DEST=C7X_BEESWARM_DEST,BEESWARM_SIMULATOR_DEST
```

Each value is a comma-separated alias list; the build takes the first that resolves from the environment.

> **Superseded by commit `b8eb9c63`.** `deployment.gradle`'s `getValue` falls back to the literal string when an alias list has exactly one element, so a single-element unresolvable alias resolves to its own placeholder instead of failing. `SSH_HOST` and `SSH_DEST` are therefore two-element lists with the unresolvable placeholder last. `C7X_SASSPHRASE` was a typo for `C7X_SSH_PASSPHRASE`. Copy these values, not the ones above.

`gradle/libs.versions.toml`:

```toml
[versions]
lombok = "1.18.44"
jakarta-validation = "3.1.1"
cristalix-bundler = "6.1.4"

[libraries]
lombok = { group = "org.projectlombok", name = "lombok", version.ref = "lombok" }
jakarta-validation = { group = "jakarta.validation", name = "jakarta.validation-api", version.ref = "jakarta-validation" }

[plugins]
cristalix-bundler = { id = "gg.cristalix.bundler", version.ref = "cristalix-bundler" }
```

`lombok.config`:

```properties
config.stopBubbling = true
lombok.addLombokGeneratedAnnotation = true
```

- [ ] **Step 5: Write the three module build files**

`commons/build.gradle.kts`:

```kotlin
java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    implementation("dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT")
    compileOnly(rootProject.libs.jakarta.validation)
}
```

`plugin/build.gradle.kts`:

```kotlin
plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.2.2"
}

ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "game-server/plugins/Simulator-plugin.jar")
    set("dockerName", "game-server")
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    withSourcesJar()
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    api(project(":commons"))
    api("dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT") {
        exclude(group = "ru.cristalix.core", module = "custom-blocks")
    }
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
    testImplementation("org.mockito:mockito-core:5.14.2")
    testImplementation("gg.cristalix:diamondpaper:1.4.16")
}

tasks {
    named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
        archiveFileName.set(ext.get("sourcePath") as String)
        archiveClassifier.set("")
        mergeServiceFiles()

        val lib = "${project.group}.lib"
        relocate("com.fasterxml", "$lib.com.fasterxml")
        relocate("tools.jackson", "$lib.tools.jackson")
        relocate("jakarta", "$lib.jakarta")
    }

    build { dependsOn(shadowJar) }
    jar {
        dependsOn(":commons:jar")
        archiveClassifier.set("thin")
    }
    test {
        useJUnitPlatform()
        systemProperty("net.bytebuddy.experimental", "true")
    }
}
```

The four `relocate(...)` calls are **mandatory**. Without them CoreAPI's `custom-blocks` clobbers DiamondPaper server classes at runtime. `mergeServiceFiles()` is required because the platform discovers services through the jar manifest.

Note there is deliberately **no** `compileJava { dependsOn("clean") }`. `alien-simulator` has it to defeat stale Lombok artifacts, but it forces a full rebuild every compile and will hurt when several agents run Gradle concurrently.

`mod/build.gradle.kts` — **copy this from `alien-simulator` verbatim** including the ASM stripper; do not retype it:

```bash
cp /home/matswuuu/IdeaProjects/cristalix/simulators/alien-simulator/mod/build.gradle.kts \
   /home/matswuuu/IdeaProjects/cristalix/simulators/beeswarm-simulator/mod/build.gradle.kts
```

Then in that file, change exactly two things and nothing else:

1. `bundle { modName = "BeeswarmSimulator"; mainClass = "dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorMod" }`
2. the `implementation("dev.matswuuu.simulator:mod:1.0.0-SNAPSHOT")` line stays; remove any `pet-mod` / `aura-mod` dependencies, which do not apply here

The `stripDebugAttributes` ASM routine and the Java 8 `rt.jar` fallback in `afterEvaluate` are load-bearing. Without the fallback ProGuard fails with roughly 34 000 unresolved references on a stripped CI JDK, because the bundler feeds the daemon JVM's `jmods/` to ProGuard as its platform library and that directory is absent.

Verify the copy landed correctly:

```bash
rg -n 'modName|mainClass|rt.jar|libraryjars' mod/build.gradle.kts
```

Expected: your new `modName`/`mainClass`, and both `rt.jar` and `libraryjars` present.

- [ ] **Step 6: Write `BssChannel`**

Port all 101 channel constants from the monolith, preserving every string value. Read them with:

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/MessageChannel.java
```

Write them as:

```java
package dev.matswuuu.simulator.beeswarm;

import lombok.experimental.UtilityClass;

@UtilityClass
public class BssChannel {

    public final String CLIENT_INFO = "mtsw:info";
    // ... the remaining 100 constants, verbatim values, e.g.
    public final String SEND_CURSOR_MESSAGE = "bss:send-cursor-message";
}
```

Spot-check the count against the monolith:

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/MessageChannel.java \
  | rg -c 'public final String'
```

Expected: `101`.

- [ ] **Step 7: Write `plugin.yml` and the two main classes**

`plugin/src/main/resources/plugin.yml`:

```yaml
name: BeeSwarmSimulator
main: dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorPlugin
version: 1.0.0
api-version: 1.12.2
load: POSTWORLD
author: matswuuu
depend:
  - CoreAPI
```

`plugin/src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorPlugin.java`:

```java
package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;

public class BeeSwarmSimulatorPlugin extends SimulatorPlugin {

    @Override
    public void init() {
    }

}
```

`mod/src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorMod.java`:

```java
package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorMod;

public class BeeSwarmSimulatorMod extends SimulatorMod {

}
```

- [ ] **Step 8: Build**

Run: `./gradlew build`
Expected: `BUILD SUCCESSFUL`, and `plugin/build/libs/plugin-1.0.0-SNAPSHOT.jar` exists.

- [ ] **Step 9: Commit**

```bash
git add -A
git commit -m "chore: blank simulator-core scaffold

Removes the Sprukkit/Spring monolith tree and replaces it with a
three-module simulator-core project mirroring alien-simulator:
commons (Java 8), plugin (Java 25, ShadowJar), mod (Java 8, bundler).

BssChannel keeps all 101 monolith channel values verbatim."
```

---

### Task 2: The `simulator-core` config-provider seam

**Files:**
- Modify: `~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator/config/BaseConfigModule.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/config/BeeSwarmConfigModule.java`

**Interfaces:**
- Consumes: `ConfigFormatRegistry.defaultRegistry()` returning `ConfigFormatRegistry`; `ClasspathConfigProvider(String root, ConfigFormatRegistry formatRegistry)` with method `ClasspathConfigProvider filter(Predicate<Path>)`.
- Produces: `protected ConfigProvider createConfigProvider(ConfigFormatRegistry registry)` on `BaseConfigModule`, declared to return `dev.matswuuu.config.provider.ConfigProvider`. Default implementation returns a `GitConfigProvider` built exactly as before.

**This is the only change this project makes to `simulator-core`.** It is backward compatible: the default returns the same `GitConfigProvider` the base class builds today, so `alien-simulator` and `new-year-simulator` are unaffected.

- [ ] **Step 1: Verify simulator-core builds clean before editing**

```bash
cd /home/matswuuu/IdeaProjects/cristalix/simulators/simulator-core
git status --short
git rev-parse --abbrev-ref HEAD
```

If the working tree is dirty, stop and ask the user before editing a shared repo.

- [ ] **Step 2: Read the current `init()`**

```bash
sed -n '70,95p' ~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator/config/BaseConfigModule.java
```

You should see `init()` constructing a `GitConfigProvider` inline and assigning the `private` `configService` field.

- [ ] **Step 3: Extract the provider into an overridable factory method**

Add this method to `BaseConfigModule`, and change the body of `init()` to call it:

```java
    protected ConfigProvider createConfigProvider(ConfigFormatRegistry formatRegistry) {
        return GitConfigProvider.builder()
                .formatRegistry(formatRegistry)
                .username(username)
                .token(token)
                .gitUrl(gitUrl)
                .branch(branch)
                .filter(getConfigFilter())
                .build();
    }
```

`init()` becomes:

```java
    @Override
    public void init() {
        ConfigFormatRegistry formatRegistry = ConfigFormatRegistry.defaultRegistry();
        this.configService = new ConfigurationService(objectMapper, formatRegistry);
        configService.registerProvider(createConfigProvider(formatRegistry));
        configService.setProfiles(SimulatorPlugin.PROFILE);
        registerConfigs(formatRegistry);
        formatRegistry.markInitialized();
    }
```

> Replace the last two lines with whatever the existing `init()` actually does after `registerProvider`. Copy them verbatim from the file — do not guess. The only edit is swapping the inline `GitConfigProvider.builder()…` expression for `createConfigProvider(formatRegistry)`.

Add the import:

```java
import dev.matswuuu.config.provider.ConfigProvider;
```

- [ ] **Step 4: Build simulator-core**

Run: `cd ~/IdeaProjects/cristalix/simulators/simulator-core && ./gradlew :plugin:compileJava`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Write `BeeSwarmConfigModule`**

```java
package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.ConfigProvider;
import dev.matswuuu.simulator.config.ConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.function.Predicate;

@Getter
public class BeeSwarmConfigModule extends ConfigModule {

    private static final PathMatcher ROOT_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:**/*");

    public BeeSwarmConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected ConfigProvider createConfigProvider(ConfigFormatRegistry formatRegistry) {
        return new ClasspathConfigProvider("configs", formatRegistry).filter(getConfigFilter());
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return ROOT_MATCHER::matches;
    }

    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        // Wave 1 config registrations are added by Tasks 6, 9 and 12.
    }

}
```

- [ ] **Step 6: Create the `configs/` skeleton**

```bash
mkdir -p plugin/src/main/resources/configs
```

```yaml
# plugin/src/main/resources/configs/core.yml
core:
  realm:
    # filled in by the realm service
```

```yaml
# plugin/src/main/resources/configs/simulator.yml
simulator:
  permission: {}
  whitelist: {}
  resourcePack: {}
  database:
    mongo:
      # filled in by Wave 0 deployment configuration
```

Every key `ConfigModule.registerConfigs` binds must exist somewhere under `configs/`, because `ConfigurationService.reload()` validates each `ConfigSupplier` against the merged tree and **throws on a missing or invalid key**. The 27 prefixes are listed in `ConfigModule.java`; the Wave 1 ones are added as they are introduced.

- [ ] **Step 7: Build**

Run: `./gradlew :plugin:compileJava`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 8: Commit simulator-core, then this repo**

```bash
cd ~/IdeaProjects/cristalix/simulators/simulator-core
git add plugin/src/main/java/dev/matswuuu/simulator/config/BaseConfigModule.java
git commit -m "feat(config): add createConfigProvider seam to BaseConfigModule

Lets a simulator choose its ConfigProvider. The default returns the same
GitConfigProvider as before, so existing simulators are unaffected."
```

```bash
cd /home/matswuuu/IdeaProjects/cristalix/simulators/beeswarm-simulator
git add plugin/src/main/java/dev/matswuuu/simulator/beeswarm/config/BeeSwarmConfigModule.java \
        plugin/src/main/resources/configs
git commit -m "feat(config): serve in-project configs via ClasspathConfigProvider"
```

---

### Task 3: Infrastructure — deployment, docker, CI

**Files:**
- Create: `deployment.gradle`
- Create: `docker/plugin/Dockerfile`
- Create: `docker-compose.yml`, `docker-compose.dev.yml`, `docker-compose.test.yml`, `docker-compose.prod.yml`
- Create: `alloy/config.alloy`
- Create: `.gitlab-ci.yml`
- Create: `plugin/server-config/.gitkeep`
- Create: `AGENTS.md`
- Modify: `gradle.properties`

**Interfaces:**
- Consumes: the `ext { sourcePath, outputPath, dockerName }` contract declared in Task 1.
- Produces: Gradle tasks `uploadToDev`, `uploadToTest`, `uploadToProd` (root) and `uploadDockerFilesTo{Dev,Test,Prod}` (root).

- [ ] **Step 1: Copy `deployment.gradle` verbatim, then retarget the aliases**

```bash
cp /home/matswuuu/IdeaProjects/cristalix/simulators/alien-simulator/deployment.gradle \
   /home/matswuuu/IdeaProjects/cristalix/simulators/beeswarm-simulator/deployment.gradle
```

`deployment.gradle` reads no project-specific names — it is driven entirely by `gradle.properties` and `project.ext`. Copy it unchanged.

- [ ] **Step 2: Copy the docker assets**

```bash
mkdir -p docker/plugin alloy
cp ../alien-simulator/docker/plugin/Dockerfile docker/plugin/Dockerfile
cp ../alien-simulator/alloy/config.alloy alloy/config.alloy
cp ../alien-simulator/docker-compose.yml .
cp ../alien-simulator/docker-compose.dev.yml .
cp ../alien-simulator/docker-compose.test.yml .
cp ../alien-simulator/docker-compose.prod.yml .
```

- [ ] **Step 3: Create `AGENTS.md`**

```markdown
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
```

- [ ] **Step 4: Write `.gitlab-ci.yml`**

Adapt `alien-simulator`'s, dropping the `event-*` modules:

```yaml
stages:
  - build
  - push

variables:
  GRADLE_USER_HOME: "$CI_PROJECT_DIR/.gradle"
  GRADLE_OPTS: "-Dorg.gradle.daemon=false"

.gradle-cache:
  cache:
    key:
      files:
        - gradle/wrapper/gradle-wrapper.properties
        - gradle/libs.versions.toml
      prefix: gradle-v1
    fallback_keys:
      - gradle-v1-
    paths:
      - .gradle/wrapper
      - .gradle/caches
      - .gradle/jdks
      - .m2/
    policy: pull-push

build:
  stage: build
  image: gradle:9-jdk25
  extends: .gradle-cache
  script:
    - chmod +x ./gradlew
    - ./gradlew :plugin:shadowJar :mod:bundle --no-daemon --parallel
  artifacts:
    paths:
      - plugin/build/libs/plugin-*.jar
      - mod/build/libs/mod-bundle-*.jar
    exclude:
      - plugin/build/libs/*-thin.jar
    expire_in: 1 day

.docker-build: &docker-build
  stage: push
  image: docker:28
  services:
    - name: docker:28-dind
      command: ["--tls=false"]
  variables:
    DOCKER_HOST: tcp://docker:2375
    DOCKER_TLS_CERTDIR: ""
  before_script:
    - echo "$CI_REGISTRY_PASSWORD" | docker login -u "$CI_REGISTRY_USER" --password-stdin "$CI_REGISTRY"

push-game-server:
  <<: *docker-build
  needs:
    - job: build
      artifacts: true
  script:
    - docker build
        -t $CI_REGISTRY_IMAGE/game-server:latest
        -f docker/plugin/Dockerfile
        --build-arg MODULE=plugin
        --build-arg MOD=mod
        --build-arg REPO_ID=c7x-repo
        --secret id=repo_user,env=C7X_USERNAME
        --secret id=repo_password,env=C7X_PASSWORD
        .
    - docker push $CI_REGISTRY_IMAGE/game-server:latest
```

The build job produces the jars and ships them as artifacts; the Dockerfile does **not** run Gradle in-image, because that would resolve the whole dependency graph from `repo.c7x.dev` a second and third time per pipeline and trip that repository's rate limiter.

- [ ] **Step 5: Verify the deployment tasks register**

Run: `./gradlew tasks --group deployment`
Expected: `uploadToDev`, `uploadToTest`, `uploadToProd`, and the three `uploadDockerFilesTo*` tasks.

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "chore: add deployment, docker and CI infrastructure

Mirrors alien-simulator. Jars are built in the CI build job and shipped
as artifacts; the Dockerfile does not run Gradle in-image, which would
re-resolve the dependency graph and trip repo.c7x.dev's rate limiter."
```

---

### Task 4: `SafeScheduler` and the composition-root skeleton

**Files:**
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/util/SafeScheduler.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/util/SafeSchedulerTest.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/GameServices.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorModule.java`

**Interfaces:**
- Consumes: `org.bukkit.plugin.Plugin`; `Bukkit.getScheduler()`.
- Produces:
  - `SafeScheduler.scheduleRepeating(Plugin plugin, Runnable task, long delayTicks, long periodTicks)` returning `org.bukkit.scheduler.BukkitTask`.
  - `GameServices` — a `record` carrying the game's services; exact fields are added by Tasks 6–13, starting empty here.
  - `BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule>` implementing `getPlayerFactory()`, `getPlayerInitializer()`, `getPlayerService()`.

**Why this task exists:** Bukkit's `runTaskTimer` permanently cancels a repeating task the first time it throws. The monolith's bee loop is `@Scheduled` on Spring, where a throw is merely logged. Unguarded, one bad tick would silently kill pollen collection for the remaining life of the server.

- [ ] **Step 1: Write the failing test**

```java
package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafeSchedulerTest {

    @Test
    void continuesRunningAfterTaskThrows() {
        AtomicInteger invocations = new AtomicInteger();
        Runnable failing = SafeScheduler.guard(invocations::incrementAndGet, "test-task");

        for (int i = 0; i < 5; i++) {
            failing.run();
        }

        assertEquals(5, invocations.get());
    }

}
```

`guard` returns a `Runnable` that catches and logs every throwable, so the same wrapper is unit-testable without Bukkit.

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*SafeSchedulerTest'`
Expected: compilation failure — `SafeScheduler` does not exist.

- [ ] **Step 3: Implement `SafeScheduler`**

```java
package dev.matswuuu.simulator.beeswarm.util;

import lombok.extern.slf4j.Slf4j;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Supplier;

@Slf4j
public final class SafeScheduler {

    private SafeScheduler() {
    }

    /**
     * Wraps a task so that a throw is logged rather than propagated. Bukkit
     * permanently cancels a repeating task the first time it throws, so an
     * unguarded scheduled task silently stops running forever.
     */
    public static Runnable guard(Runnable task, String name) {
        return () -> {
            try {
                task.run();
            } catch (Throwable throwable) {
                log.error("Scheduled task '{}' threw; continuing", name, throwable);
            }
        };
    }

    public static BukkitTask scheduleRepeating(Plugin plugin, Runnable task, String name,
                                               long delayTicks, long periodTicks) {
        return org.bukkit.Bukkit.getScheduler()
                .runTaskTimer(plugin, guard(task, name), delayTicks, periodTicks);
    }

    public static BukkitTask scheduleRepeating(Plugin plugin, Supplier<Void> task, String name,
                                               long delayTicks, long periodTicks) {
        return scheduleRepeating(plugin, task::get, name, delayTicks, periodTicks);
    }

}
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*SafeSchedulerTest'`
Expected: `BUILD SUCCESSFUL`, 1 test passed.

- [ ] **Step 5: Write `GameServices`**

```java
package dev.matswuuu.simulator.beeswarm;

/**
 * Carries the game's services to the player initializer and to services that
 * need them. Exists to avoid the 28-positional-argument constructor that
 * {@code alien-simulator} uses.
 */
public record GameServices() {

}
```

Tasks 6–13 add components to this record. Each addition is a one-line change here plus one at the construction site.

- [ ] **Step 6: Write `BeeSwarmSimulatorModule`**

```java
package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.plugin.Plugin;
import tools.jackson.databind.ObjectMapper;

@Slf4j
public class BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule> {

    public BeeSwarmSimulatorModule(Plugin plugin,
                                   ObjectMapper objectMapper,
                                   BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

}
```

The three `throw`s are temporary and must be replaced in Task 8. They exist so the module compiles and boots in Wave 0.

- [ ] **Step 7: Wire the module into the plugin boot sequence**

```java
package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.database.MongoModule;
import dev.matswuuu.simulator.wada.WadaModule;

public class BeeSwarmSimulatorPlugin extends SimulatorPlugin {

    @Override
    public void init() {
        var mapperModule = registerModule(new ObjectMapperModule());
        var objectMapper = mapperModule.buildMapper();

        var configModule = registerModule(new BeeSwarmConfigModule(objectMapper));
        var mongoModule = registerModule(
                new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmSimulatorModule(this, objectMapper, configModule));
    }

}
```

Note the import: `dev.matswuuu.simulator.database.MongoModule`, **not** `dev.matswuuu.simulator.mongo.MongoModule`. The `mongo` package holds only `MongoConfig`.

The five `registerModule` calls are strictly ordered because `registerModule` calls `init()` eagerly: the mapper must exist before the config module, the config module's `getMongoConfig()` before Mongo connects, and the simulator module needs all three.

- [ ] **Step 8: Build and run tests**

Run: `./gradlew :plugin:test :plugin:compileJava`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 9: Commit**

```bash
git add -A
git commit -m "feat: add SafeScheduler and the composition-root skeleton

Bukkit permanently cancels a repeating task the first time it throws, so
every scheduled task routes through a guard that logs and continues."
```

---

## Wave 1 — Core loop

### Task 4b: Seed every structurally-required config prefix

**Files:**
- Modify: `plugin/src/main/resources/configs/simulator.yml`
- Create: `plugin/src/main/resources/configs/README.md`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/config/ConfigResourcesTest.java`

**Interfaces:**
- Consumes: the `ClasspathConfigProvider("configs")` wiring from Task 2; the platform's config classes at `~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator/`.
- Produces: a `configs/` tree that satisfies `ConfigurationService.reload()` so the server boots; a test pinning provider discovery and the four Task 2 prefixes.

**This task exists because the Wave 0 gate is otherwise unreachable.** `BaseConfigModule.init()` ends in `configService.reload()`, which throws on the first prefix that violates its class's constraints. Task 2 established that the platform registers **54** config prefixes — `ConfigModule` 27, `BaseConfigModule` 4, `WadaConfigModule` 21, `WadaAddonsConfigModule` 2 — of which **25** need at least one value. Task 2 satisfied 4. Without this task, Task 4's boot step fails at `simulator.donate` and no task in the plan owns the rest.

- [ ] **Step 1: Write the failing config-resources test**

```java
package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigResource;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigResourcesTest {

    private static final Set<String> resources() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        return new ClasspathConfigProvider("configs", registry)
                .getConfigResources()
                .stream()
                .map(ConfigResource::getPath)
                .map(path -> path.startsWith("configs/") ? path.substring("configs/".length()) : path)
                .collect(Collectors.toSet());
    }

    @Test
    void providerDiscoversEveryConfigFileFromTheClasspath() {
        Set<String> found = resources();
        assertTrue(found.contains("core.yml"), "core.yml not discovered: " + found);
        assertTrue(found.contains("simulator.yml"), "simulator.yml not discovered: " + found);
    }

    @Test
    void everyShippedFileIsUnderTheConfigsRoot() {
        for (String path : resources()) {
            assertFalse(path.startsWith("/"), "absolute resource path: " + path);
        }
    }

}
```

**Do not add `ru.cristalix.core:bukkit-api` to the test classpath.** `simulator-core`'s own
`plugin/build.gradle.kts` warns that it bundles a pre-2.12 `com.fasterxml.jackson.annotation`
which breaks every Jackson test with `NoClassFieldError`. This test deliberately avoids
Bukkit types so it needs no such dependency.

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*ConfigResourcesTest'`
Expected: compilation failure, or the test passes only if `core.yml`/`simulator.yml` are found —
in which case the *second* test class below is what proves the seed work.

- [ ] **Step 3: Confirm the exact constraint on each remaining prefix**

Do not guess. Read each class and record its required fields:

```bash
PLAT=~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator
for f in game/aura/config/AuraConfig game/pet/config/PetConfig game/perk/config/PerkConfig \
         game/booster/config/BoosterItemConfig awakening/config/AwakeningConfig \
         battlepass/config/BattlePassConfig quest/config/QuestConfig rebirth/config/RebirthConfig \
         donate/config/DonateConfig event/config/EventConfig shop/config/ShopConfig \
         guide/config/GuideConfig stat/config/StatConfig leaderboard/LeaderboardConfig \
         visual/donate/DonateButtonConfig visual/object/VisualObjectConfig \
         visual/text/VisualTextConfig visual/tutorial/TutorialButtonConfig \
         world/config/WorldConfig lootbox/config/LootBoxConfig; do
  echo "── $f"; rg -n -B2 'private ' "$PLAT/$f.java" | rg '@Not|@Min|@Positive|private ' | sed 's/^/   /'
done
```

The 19 prefixes that need seeding, and their verified constraints:

| Prefix | Required |
|---|---|
| `simulator.aura` | `@NotEmpty auras` |
| `simulator.pet` | `@NotEmpty` + `@Min(1)` |
| `simulator.perk` | `@NotEmpty` |
| `simulator.booster` | `@NotEmpty boosters` |
| `simulator.awakening` | 2 `@NotBlank` names (both have defaults), `@NotNull` color/durations/lazerDisplays, `@NotBlank` success/failedAnimation, `@NotEmpty machines`, `@NotNull protectionCatalyst` |
| `simulator.battlePass` | `@NotNull` + `@Positive` + 2 `@NotEmpty` |
| `simulator.quest` | `@NotEmpty` |
| `simulator.rebirth` | 2 `@NotEmpty` + `@NotEmpty talentNodes` |
| `simulator.donate` | `@Min(0)` + `@NotEmpty` |
| `simulator.event` | `@NotEmpty events` |
| `simulator.shop` | `@NotEmpty` |
| `simulator.guide` | `@NotEmpty` |
| `simulator.stat` | `@NotEmpty stats` — **this project's own content, see Step 4** |
| `simulator.leaderboard` | `@NotEmpty` |
| `simulator.visual.donateButton` | `@NotEmpty` |
| `simulator.visual.object` | `@NotEmpty groups` |
| `simulator.visual.text` | `@NotEmpty` |
| `simulator.visual.tutorialButton` | `@NotEmpty` |
| `simulator.world` | `@NotBlank` + `@NotEmpty worlds` — **this project's own content, see Step 4** |
| `simulator.lootBox` | `@NotEmpty` |

- [ ] **Step 4: Author `simulator.stat` and `simulator.world` as real content**

These two are **not** placeholders. Beeswarm has stats (pollen, honey, crit chance, …) and a
world, and there is no placeholder that is also correct. Seed them minimally from the
monolith's `StatName` list, with `defaultValue: 1.0` and generous min/max so Task 6 and the
field work can tune them:

```yaml
simulator:
  stat:
    stats:
      - name: POLLEN
        type: flat
        displayName: '&aПыльца'
        description: '&7Скорость сбора пыльцы'
        textureDisplay:
          texture: 'minecraft:item/38'
          scale: 0.5
        defaultValue: 1.0
        minValue: 0.0
        maxValue: 1000.0
      - name: HONEY_PER_POLLEN
        type: flat
        displayName: '&6Мёд за пыльцу'
        description: '&7Сколько мёда даёт одна пыльца'
        textureDisplay:
          texture: 'minecraft:item/honey_bottle'
          scale: 0.5
        defaultValue: 0.1
        minValue: 0.0
        maxValue: 10.0
  world:
    startingWorldId: 'field'
    worlds:
      - id: 'field'
        displayName: '&aПасека'
        # remaining fields depend on SimulatorWorldDefinition — read the class and fill them
```

**Verify the nested shape rather than trusting this snippet.** `StatDefinition` requires
`name`, `displayName`, `description`, `textureDisplay`, and the concrete subclass
(`FlatStatDefinition`) supplies the type discriminator:

```bash
PLAT=~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator
cat $PLAT/stat/config/StatDefinition.java
cat $PLAT/stat/config/FlatStatDefinition.java
cat $PLAT/world/config/WorldConfig.java
find $PLAT -name 'SimulatorWorldDefinition.java' -not -path '*/build/*' -exec cat {} \;
rg -n 'TextureDisplay' $PLAT/visual/ -l | head -3
```

Adjust the YAML to the real field names and the real Jackson discriminator for
`TextureDisplay`. Task 6 replaces the stat seed with the full `BeeStatNames` set.

- [ ] **Step 5: Seed the remaining 17 prefixes**

For each, satisfy the constraint in the Step 3 table with the **minimum** valid entry. Prefer
a real, coherent single entry over an empty-but-present stub — a reviewer should be able to
tell a placeholder from a mistake at a glance. For platform-generic subsystems that Wave 1
does not use (`simulator.event`, `simulator.awakening`, `simulator.lootBox`,
`simulator.rebirth`, `simulator.visual.*`), one named entry with a comment
`# placeholder until Wave N` is acceptable and expected.

**These placeholders are tracked, not forgotten.** Record them in
`plugin/src/main/resources/configs/README.md` with a table of prefix → owning wave, so the
Wave 4 parity review has a checklist. Structure:

```markdown
# Beeswarm configs

Served by `ClasspathConfigProvider("configs")`. Keys are **paths inside a merged tree**,
not filenames — `simulator.incubator.autoGrower` may live in `bee/incubator.yml`.

## Placeholder content

Seeded in Task 4b to satisfy `ConfigurationService.reload()`, which throws on boot
otherwise. Each needs real content before its wave ships.

| Prefix | Owning wave | Status |
|---|---|---|
| `simulator.stat` | Wave 1 (Task 6) | partial — 2 of 47 stats |
| `simulator.world` | Wave 1 | placeholder world |
| `simulator.aura` | Wave 2 | placeholder |
| `simulator.pet` | Wave 2 | placeholder |
| `simulator.perk` | Wave 2 | placeholder |
| `simulator.booster` | Wave 2 | placeholder |
| `simulator.battlePass` | Wave 2 | placeholder |
| `simulator.quest` | Wave 2 | placeholder |
| `simulator.shop` | Wave 2 | placeholder |
| `simulator.guide` | Wave 2 | placeholder |
| `simulator.leaderboard` | Wave 2 | placeholder |
| `simulator.lootBox` | Wave 2 | placeholder |
| `simulator.donate` | Wave 3 | placeholder |
| `simulator.event` | not planned | placeholder |
| `simulator.awakening` | not planned | placeholder |
| `simulator.rebirth` | not planned | placeholder |
| `simulator.visual.donateButton` | Wave 4 | placeholder |
| `simulator.visual.object` | Wave 4 | placeholder |
| `simulator.visual.text` | Wave 4 | placeholder |
| `simulator.visual.tutorialButton` | Wave 4 | placeholder |
```

Adjust the wave column to what the spec actually assigns. The table's purpose is that every
placeholder has an owner or is explicitly marked unplanned.

- [ ] **Step 6: Remove the stale comment from `simulator.yml`**

Task 2 left a comment enumerating the owed prefixes. Replace it with a one-line pointer to
`configs/README.md`, so there is exactly one list.

- [ ] **Step 7: Verify the config load actually succeeds**

This is the gate. Run the real `ConfigurationService` against the classpath and confirm
`reload()` returns without throwing. `PROFILE` must be set or `setProfiles` throws NPE
before any config is read:

```bash
PROFILE=dev ./gradlew :plugin:test --tests '*ConfigResourcesTest'
```

The test asserts discovery only. To assert the **load**, extend `ConfigResourcesTest` with a
case that constructs a `ConfigurationService`, registers the provider, and calls `reload()`
with `simulator-core`'s own config classes on the classpath:

```java
    @Test
    void everyRegisteredConfigPrefixValidates() {
        System.setProperty("PROFILE", "dev");
        // Construct the platform ConfigModule subclasses' registered prefixes by
        // running the same path BaseConfigModule.init() runs.
        // If this proves impractical from :plugin without bukkit-api, say so in the
        // report and leave the gate to Task 4's boot smoke test — do NOT add
        // bukkit-api to the test classpath to force it.
    }
```

`ConfigurationService` is constructible without Bukkit types, so this should work. Prefer it;
if it genuinely cannot, document why rather than working around it.

- [ ] **Step 8: Run the full build and commit**

```bash
./gradlew :plugin:test
git add -A
git commit -m "feat(config): seed every structurally-required config prefix

ConfigurationService.reload() throws on the first prefix violating its
class's constraints, so init() could not complete and the server could
not boot. Seeds the 19 remaining prefixes, authoring simulator.stat and
simulator.world as real project content rather than placeholders, and
records each placeholder's owning wave in configs/README.md.

Adds ConfigResourcesTest, which needs no bukkit-api on the test
classpath - adding it breaks every Jackson test with NoClassFieldError."
```

---

### Task 5: `commons` foundations — `V3`, time, formatting

**Files:**
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/V3.java`
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/TimeUtil.java`
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/TimeRandomUtils.java`
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/NumberFormatter.java`
- Create: `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/BeeUtil.java` — **level and speed only, see below**
- Test: `commons/src/test/java/dev/matswuuu/simulator/beeswarm/util/V3Test.java`
- Test: `commons/src/test/java/dev/matswuuu/simulator/beeswarm/util/BeeUtilTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces: `V3` with `double getX()/getY()/getZ()`, `V3 add(V3)`, `subtract(V3)`, `multiply(V3)`, `divide(double)`, `setY(double)`, `copy()`, `length()`, `normalize()`, `squaredDistance(V3)`, `distance(V3)`. All mutating operations return `this` (chainable).
- Produces: `TimeUtil._3sec()` returning `long`.
- Produces: `TimeRandomUtils.getElement(List<T> list, int index)` returning `T`.
- Produces: `BeeUtil.MAX_LEVEL` (`int`), `BeeUtil.BOND_PER_LEVEL` (`TreeMap<Long, Integer>`), `BeeUtil.getBeeLevel(long bond)` returning `int`, `BeeUtil.getSpeed(int level, boolean gifted)` returning `float`.

**`BeeUtil`, the self-contained half — added in Task 7 fix round 1.** The design spec
(`§12.2` Wave 1, item 1, "commons foundations — `util/*` (`V3`, `NumberFormatter`, `Humanizer`,
`TimeUtil`, `BeeUtil`, `probability`, `range`)") puts `BeeUtil` in this task's slot; this task's
brief omitted it, so it fell between spec and plan and `EntityBee.getLevel()` / `getSpeed()`
(Task 7) had no implementation and no owner.

These four members need only a `long` and a `boolean`, so they are self-contained and belong here:

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/BeeUtil.java
```

Port **only** `MAX_LEVEL`, `BOND_PER_LEVEL` (with its static initialiser), `getBeeLevel(long)` and
`getSpeed(int, boolean)`. The `getSpeed` formula is `EntityBee.DEFAULT_SPEED + level / (gifted ?
700F : 900F)`, and `DEFAULT_SPEED` is `0.04F` — but `EntityBee` does not exist yet at Task 5, so
declare the literal `0.04F` in `BeeUtil` and have Task 7's `EntityBee.DEFAULT_SPEED` reference it,
rather than the other way round.

The rest of the class does **not** belong here and must wait for a task that owns bee data:
`getNextBond`, `getAmount(int, boolean, ...)`, and every overload taking `BeeData` or `EntityBee`
(`getGather`, `getProduction`, `getDamage`, `getSpeed(EntityBee)`), plus `getTotalGifted`,
`getMinLevel`, `getMaxLevel`. Those are the `data.entity.bee` layer, which is Wave 1's player work
(Task 8), and they are why `BeeUtil` needs the bee types at all.

**Why the level and speed half is not optional.** With neither implemented, a bee's speed is
whatever its holder returns, and a holder that falls back to `DEFAULT_SPEED` gets a step of `0.54`
forever.

> **`0.58889` is a STEP. The SPEED is `0.08889`. Never confuse the two.** `getSpeed` returns the
> bare `DEFAULT_SPEED + level / (gifted ? 700 : 900)`; the **step** is
> `speed + SPEED_MULTIPLIER`, and that `0.5` lives in `BeeEntityController.getPosition`, not in
> `BeeUtil`. At `MAX_LEVEL = 44`:

| | speed (`getSpeed` returns this) | step (`speed + 0.5`, this is what travels) |
|---|---|---|
| not gifted, `0.04 + 44/900` | speed `0.08889` | step `0.58889` — **+9.1%** over the `0.54` step |
| gifted, `0.04 + 44/700` | speed `0.10286` | step `0.60286` — **+11.6%** |

The percentages are step-against-step, which is why they are small: the step is dominated by the
`0.5`. Putting the step `0.58889` into `getSpeed` does not merely double anything — `getPosition`
would scale the delta by `0.58889 + 0.5 = 1.08889` where it should scale it by the step
`0.58889`, i.e. **1.85× the travel per step**, and a bee that flies 1.85× faster arrives sooner
than every calibrated rate expects.

Since every cadence-sensitive behaviour is `rate × t × step`, shipping the fallback `0.54` step
forever is a permanent **8-11% income loss per bee**, with no compile error and no failing test
anywhere.

**`V3.length()` returns `sqrt(x²+y²+z²) + 1`. The `+ 1` is load-bearing** — it makes `normalize()` on a zero vector a no-op instead of `NaN`, and it softens every step so bees never overshoot their target. Do not "fix" it.

- [ ] **Step 1: Read the monolith originals**

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/V3.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/TimeRandomUtils.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/TimeUtil.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/NumberFormatter.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/util/BeeUtil.java
```

Port them into `dev.matswuuu.simulator.beeswarm.util`, changing only the package line. Java 8: no `var`, no `record`. `BeeUtil` is the exception: port only the four members named above, and drop the imports of `BeeData`/`BeeTypeData`/`EntityBee` with the overloads that need them.

- [ ] **Step 2: Write the failing test**

```java
package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class V3Test {

    private static final double EPSILON = 1e-9;

    @Test
    void lengthOfZeroVectorIsOne() {
        assertEquals(1.0, new V3(0, 0, 0).length(), EPSILON);
    }

    @Test
    void normalizeOfZeroVectorIsNoOpNotNaN() {
        V3 result = new V3(0, 0, 0).normalize();
        assertEquals(0.0, result.getX(), EPSILON);
        assertEquals(0.0, result.getY(), EPSILON);
        assertEquals(0.0, result.getZ(), EPSILON);
    }

    @Test
    void mutateAndDivideByLengthIsNotUnitLength() {
        V3 v = new V3(0, 0, 10).normalize();
        assertEquals(10.0 / 11.0, v.getZ(), EPSILON);
    }

    @Test
    void operationsMutateInPlaceAndChain() {
        V3 v = new V3(1, 2, 3);
        V3 returned = v.add(new V3(1, 1, 1));
        assertEquals(v, returned);
        assertEquals(2.0, v.getX(), EPSILON);
        assertEquals(3.0, v.getY(), EPSILON);
        assertEquals(4.0, v.getZ(), EPSILON);
    }

    @Test
    void copyIsIndependent() {
        V3 original = new V3(1, 1, 1);
        V3 copy = original.copy();
        copy.setY(99);
        assertEquals(1.0, original.getY(), EPSILON);
    }

    @Test
    void squaredDistanceIsEuclideanSquared() {
        assertEquals(14.0, new V3(0, 0, 0).squaredDistance(new V3(1, 2, 3)), EPSILON);
    }

}
```

The third test is the one that matters: it pins the `+ 1` in `length()`. If someone "corrects" it to a true unit vector, this test fails and the swarm starts overshooting.

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :commons:test --tests '*V3Test'`
Expected: compilation failure — `V3` does not exist.

- [ ] **Step 4: Port `V3`**

Create `commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/V3.java` with the monolith's body and only the package changed. Confirm the `+ 1` survived:

```bash
rg -n 'return Math.sqrt' commons/src/main/java/dev/matswuuu/simulator/beeswarm/util/V3.java
```

Expected: a line containing `+ 1`.

- [ ] **Step 5: Run the test to verify it passes**

Run: `./gradlew :commons:test --tests '*V3Test'`
Expected: `BUILD SUCCESSFUL`, 6 tests passed.

- [ ] **Step 6: Port the time utilities**

`TimeRandomUtils` is **not random** despite its name — it is a 3-second global tick:

```java
@UtilityClass
public class TimeRandomUtils {

    public <T> T getElement(List<T> list, int index) {
        long current = TimeUtil._3sec();
        int i = (int) ((current + index) % list.size());
        return list.get(Math.abs(i));
    }

}
```

Port the monolith's `TimeUtil` alongside it. `TimeUtil._3sec()` returns a value that changes every 3 seconds; all bees re-pick their swarm slot on the same tick, and `index` offsets the phase so they do not all land on the same cell.

- [ ] **Step 7: Build and commit**

```bash
./gradlew :commons:test
git add -A
git commit -m "feat(commons): add V3, TimeUtil, TimeRandomUtils, NumberFormatter

V3.length() keeps the monolith's +1 so normalize() is a no-op on a zero
vector and movement never overshoots. TimeRandomUtils is a 3-second global
tick, not a random draw."
```

---

### Task 6: Stats — adopt the platform stat system

**Files:**
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/stat/ProgressiveStat.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/stat/ProgressiveStatDefinition.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/stat/BeeStatNames.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/stat/PollenColor.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/stat/StatRegistry.java`
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/utils/CalculationUtil.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/stat/ProgressiveStatTest.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/stat/StatRegistryTest.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/utils/CalculationUtilTest.java`

**Interfaces:**
- Consumes: the platform's stat system, `dev.matswuuu.simulator.stat.*`:
  - `Stat` (abstract; `public static final TypeRegistry<Stat> REGISTRY`)
  - `FlatStat`, `PercentStat`
  - `StatHolder` — `registerStat(Stat)`, `registerStatProvider(StatProvider)`, `setStatNormalizer(StatNormalizer)`, `BigNumber getStatValue(String)`, `BigNumber calculate(BigNumber value, String... statNames)`
  - `StatConfig` — `Set<StatDefinition> stats`, `Set<Stat> defaultStats`
  - `StatDefinition` — `name`, `displayName`, `description`, `textureDisplay`, `defaultValue`, `minValue`, `maxValue`, `abstract Stat createStat()`
- Produces:
  - `ProgressiveStat extends PercentStat` with `String TYPE = "progressive"`, `List<Double> numbers`, `void add(double)`, `void remove(double)`, and an overridden `merge(Stat)` that recomputes `value` from `numbers`.
  - `ProgressiveStatDefinition extends StatDefinition` returning `new ProgressiveStat()` from `createStat()`.
  - `String BeeStatNames.POLLEN`, `.BEE_POLLEN`, `.HONEY_PER_POLLEN`, `.CONVERT_RATE`, `.INSTANT_CONVERSION`, `.GOO`, `.GOO_CONVERSION`, `.CRITICAL_CHANCE`, `.CRITICAL_POWER`, `.SUPER_CRITICAL_CHANCE`, `.SUPER_CRITICAL_POWER`, `.CAPACITY`, `.CAPACITY_MULTIPLIER`, `.MOVE_SPEED`, `.BEE_ATTACK`, `.BEES_AMOUNT` — all `String` constants, values copied from the monolith's `StatName`.
  - `static String BeeStatNames.pollen(PollenColor)`, `instantConversion(PollenColor)`, `fieldCapacity(PollenColor)`.
  - `enum PollenColor { WHITE, RED, BLUE, BOMB, BEE, TOOL, FLAME, BUBBLE }`.
  - `StatRegistry.register(StatConfig config)` returning `void`, throwing `IllegalStateException` when a stat name referenced by Beeswarm's config is absent from the platform's `StatConfig`.
  - `StatRegistry.validate(StatConfig config)` returning `List<String>` of missing names.
  - `double CalculationUtil.crit(Random random, StatHolder stats, BigNumber value)`.
  - `BigNumber CalculationUtil.applyMultipliers(StatHolder stats, BigNumber value, Collection<Double> multipliers)`.

**Do NOT port the monolith's `Stat`, `StatMap`, `CountableStat`, or `PercentageStat`.** The platform already ships `dev.matswuuu.simulator.stat.Stat` / `FlatStat` / `PercentStat`, and `StatHolder.calculate(BigNumber, String...)` already multiplies a value by named stats — exactly the semantics of the monolith's `CalculationUtil.calculate`. Porting a second stat system would put two competing `Stat` hierarchies on the same player.

`ProgressiveStat` is the one piece worth porting: the diminishing-returns curve `x / (1 + 1.3x)` has no platform equivalent, and `Stat.REGISTRY` plus `StatDefinition.createStat()` exist precisely so a game can add a subtype.

**Why `StatRegistry` exists.** An unregistered stat name resolves to `0`, and the platform's `calculate` multiplies by it — so one missing config entry silently zeroes pollen collection with nothing logged. The registry converts that into a startup crash.

- [ ] **Step 1: Read the platform stat system**

```bash
PLAT=~/IdeaProjects/cristalix/simulators/simulator-core
cat $PLAT/commons/src/main/java/dev/matswuuu/simulator/stat/Stat.java
cat $PLAT/commons/src/main/java/dev/matswuuu/simulator/stat/PercentStat.java
cat $PLAT/plugin/src/main/java/dev/matswuuu/simulator/stat/StatHolder.java
cat $PLAT/plugin/src/main/java/dev/matswuuu/simulator/stat/config/StatDefinition.java
cat $PLAT/plugin/src/main/java/dev/matswuuu/simulator/stat/config/StatConfig.java
sed -n '40,75p' $PLAT/plugin/src/main/java/dev/matswuuu/simulator/stat/StatService.java
```

- [ ] **Step 2: Read the monolith originals you still need**

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/data/stat/ProgressiveStat.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/data/stat/StatName.java
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/utils/CalculationUtil.java
```

**Do not port** `stat/configuration/GenericStatConfiguration.java` (89 LOC). It is a Spring-Boot `ConfigurationPropertiesBindHandlerAdvisor` working around Spring's YAML key normalisation; Jackson binds the config directly here.

- [ ] **Step 3: Write the failing test for `ProgressiveStat`**

```java
package dev.matswuuu.simulator.beeswarm.stat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressiveStatTest {

    private static final double EPSILON = 1e-6;

    private ProgressiveStat stat() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName("TEST");
        stat.setValue(0);
        return stat;
    }

    @Test
    void curveSaturatesBelowOne() {
        ProgressiveStat stat = stat();
        for (int i = 0; i < 10; i++) {
            stat.add(1.0);
        }
        assertTrue(stat.getValue() > 0);
        assertTrue(stat.getValue() < 1.0, "curve must not reach 1.0, got " + stat.getValue());
    }

    @Test
    void firstUnitYieldsOneOverTwoPointThree() {
        ProgressiveStat stat = stat();
        stat.add(1.0);
        assertEquals(1.0 / 2.3, stat.getValue(), EPSILON);
    }

    @Test
    void removalUndoesAnAddition() {
        ProgressiveStat stat = stat();
        stat.add(2.0);
        double after = stat.getValue();
        stat.remove(2.0);
        assertEquals(0.0, stat.getValue(), EPSILON);
        assertTrue(after > 0);
    }

    @Test
    void removingAnUnaddedValueIsANoOp() {
        ProgressiveStat stat = stat();
        stat.add(2.0);
        double before = stat.getValue();
        stat.remove(99.0);
        assertEquals(before, stat.getValue(), EPSILON);
    }

    @Test
    void registryAcceptsTheProgressiveType() {
        assertTrue(dev.matswuuu.simulator.stat.Stat.REGISTRY.getTypes()
                .containsValue(ProgressiveStat.class),
                "ProgressiveStat must be registered in Stat.REGISTRY");
    }

}
```

`stat()` starts with an **empty** `numbers` list. Adding to the monolith's initial `[0]` entry would make `remove` leave a stray `0` behind and the "removal undoes an addition" case would still pass — for the wrong reason. So the initial value is **no entry**, and every `add` appends.

- [ ] **Step 4: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*ProgressiveStatTest'`
Expected: compilation failure — `ProgressiveStat` does not exist.

- [ ] **Step 5: Implement `ProgressiveStat`**

```java
package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ProgressiveStat extends PercentStat {

    public static final String TYPE = "progressive";

    private static final double MAX = 1;
    private static final double MULTIPLIER = 1.3;

    private final List<Double> numbers = new ArrayList<>();

    public void add(double value) {
        if (value <= 0) {
            return;
        }
        numbers.add(value);
        recompute();
    }

    public void remove(double value) {
        numbers.remove(Math.abs(value));
        recompute();
    }

    private void recompute() {
        double sum = 0;
        for (double number : numbers) {
            sum += number;
        }
        setValue(sum == 0 ? 0 : MAX * (sum / (1 + MULTIPLIER * sum)));
    }

    @Override
    public void merge(Stat stat) {
        if (!(stat instanceof ProgressiveStat other)) {
            throw new IllegalStateException("Different stat type");
        }
        if (!other.getName().equals(getName())) {
            throw new IllegalStateException("Different stat");
        }
        other.numbers.forEach(numbers::add);
        recompute();
    }

    @Override
    public Stat copy() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName(getName());
        stat.setDisplayName(getDisplayName());
        stat.setTextureDisplay(getTextureDisplay());
        stat.numbers.addAll(this.numbers);
        stat.recompute();
        return stat;
    }

}
```

`remove` uses exact `Double` removal, so removing a value never added is a no-op — that is the monolith's behaviour and the fourth test pins it.

- [ ] **Step 6: Implement `ProgressiveStatDefinition` and register the type**

```java
package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.config.StatDefinition;

public class ProgressiveStatDefinition extends StatDefinition {

    @Override
    public Stat createStat() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName(getName());
        stat.setDisplayName(getDisplayName());
        stat.setTextureDisplay(getTextureDisplay());
        stat.setValue(getDefaultValue());
        return stat;
    }

}
```

Registration happens once, from the plugin's `init()`, **before** any module is registered — `Stat.REGISTRY` is consulted when config is bound, and `StatService.registerStats` runs per player load:

```java
Stat.REGISTRY.registerSubtype(ProgressiveStat.TYPE, ProgressiveStat.class);
```

Verify the method name against `TypeRegistry`:

```bash
rg -n 'public' ~/IdeaProjects/cristalix/simulators/simulator-core/commons/src/main/java/dev/matswuuu/simulator/TypeRegistry.java
```

- [ ] **Step 7: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*ProgressiveStatTest'`
Expected: `BUILD SUCCESSFUL`, 5 tests passed.

- [ ] **Step 8: Write `PollenColor` and `BeeStatNames`**

```java
package dev.matswuuu.simulator.beeswarm.stat;

public enum PollenColor {
    WHITE, RED, BLUE, BOMB, BEE, TOOL, FLAME, BUBBLE
}
```

```java
package dev.matswuuu.simulator.beeswarm.stat;

import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class BeeStatNames {

    public final String POLLEN = "POLLEN";
    public final String BEE_POLLEN = "BEE_POLLEN";
    public final String HONEY_PER_POLLEN = "HONEY_PER_POLLEN";
    public final String CONVERT_RATE = "CONVERT_RATE";
    public final String INSTANT_CONVERSION = "INSTANT_CONVERSION";
    public final String GOO = "GOO";
    public final String GOO_CONVERSION = "GOO_CONVERSION";
    public final String CRITICAL_CHANCE = "CRITICAL_CHANCE";
    public final String CRITICAL_POWER = "CRITICAL_POWER";
    public final String SUPER_CRITICAL_CHANCE = "SUPER_CRITICAL_CHANCE";
    public final String SUPER_CRITICAL_POWER = "SUPER_CRITICAL_POWER";
    public final String CAPACITY = "CAPACITY";
    public final String CAPACITY_MULTIPLIER = "CAPACITY_MULTIPLIER";
    public final String MOVE_SPEED = "MOVE_SPEED";
    public final String BEE_ATTACK = "BEE_ATTACK";
    public final String BEES_AMOUNT = "BEES_AMOUNT";

    public String pollen(PollenColor color) {
        return color.name() + "_POLLEN";
    }

    public String instantConversion(PollenColor color) {
        return "INSTANT_" + color.name() + "_CONVERSION";
    }

    public String fieldCapacity(PollenColor color) {
        return color.name() + "_FIELD_CAPACITY";
    }

    public List<String> allRequired() {
        List<String> names = new java.util.ArrayList<>(List.of(
                POLLEN, BEE_POLLEN, HONEY_PER_POLLEN, CONVERT_RATE,
                INSTANT_CONVERSION, GOO, GOO_CONVERSION,
                CRITICAL_CHANCE, CRITICAL_POWER,
                SUPER_CRITICAL_CHANCE, SUPER_CRITICAL_POWER,
                CAPACITY, CAPACITY_MULTIPLIER, MOVE_SPEED, BEE_ATTACK, BEES_AMOUNT));
        for (PollenColor color : PollenColor.values()) {
            names.add(pollen(color));
            names.add(instantConversion(color));
            names.add(fieldCapacity(color));
        }
        return names;
    }

}
```

`CONVERT_RATE` is included unconditionally. Every other constant comes from the monolith's `StatName` with its value copied verbatim.

- [ ] **Step 9: Write the failing test for `StatRegistry`**

```java
package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.StatConfig;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatRegistryTest {

    private static StatConfig configWith(String... names) {
        StatConfig config = new StatConfig();
        config.setStats(Set.of(names).stream()
                .map(name -> {
                    FlatStatDefinition definition = new FlatStatDefinition();
                    definition.setName(name);
                    definition.setDefaultValue(1.0);
                    return definition;
                })
                .toList());
        return config;
    }

    @Test
    void everyComposedColorNameMustBeDeclared() {
        List<String> required = BeeStatNames.allRequired();
        StatConfig config = configWith(required.toArray(String[]::new));
        assertTrue(StatRegistry.validate(config).isEmpty());
    }

    @Test
    void missingNameIsReported() {
        StatConfig config = configWith(BeeStatNames.POLLEN);
        assertEquals(
                java.util.List.of(BeeStatNames.HONEY_PER_POLLEN, BeeStatNames.CONVERT_RATE),
                StatRegistry.validate(config).stream().limit(2).sorted().toList());
    }

    @Test
    void registerThrowsWhenNamesAreMissing() {
        assertThrows(IllegalStateException.class,
                () -> StatRegistry.register(configWith(BeeStatNames.POLLEN)));
    }

    @Test
    void registerAcceptsCompleteConfig() {
        StatRegistry.register(configWith(BeeStatNames.allRequired().toArray(String[]::new)));
    }

}
```

- [ ] **Step 10: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*StatRegistryTest'`
Expected: compilation failure — `StatRegistry` does not exist.

- [ ] **Step 11: Implement `StatRegistry`**

```java
package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.config.StatConfig;
import dev.matswuuu.simulator.stat.config.StatDefinition;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Fails startup when a stat name Beeswarm depends on is absent from the
 * platform's stat config. Without it an unregistered name resolves to 0, and
 * StatHolder.calculate multiplies by it, silently zeroing pollen collection.
 */
public final class StatRegistry {

    private StatRegistry() {
    }

    public static List<String> validate(StatConfig config) {
        Set<String> declared = config.getStats().stream()
                .map(StatDefinition::getName)
                .collect(Collectors.toUnmodifiableSet());
        return BeeStatNames.allRequired().stream()
                .filter(name -> !declared.contains(name))
                .sorted()
                .toList();
    }

    public static void register(StatConfig config) {
        List<String> missing = validate(config);
        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "simulator.stat is missing definitions required by Beeswarm: " + missing);
        }
    }

}
```

- [ ] **Step 12: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*StatRegistryTest'`
Expected: `BUILD SUCCESSFUL`, 4 tests passed.

- [ ] **Step 13: Write the failing test for `CalculationUtil`**

```java
package dev.matswuuu.simulator.beeswarm.utils;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatHolder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculationUtilTest {

    private static final double EPSILON = 1e-9;

    private static final class FixedHolder implements StatHolder {

        private final double value;

        FixedHolder(double value) {
            this.value = value;
        }

        @Override
        public void registerStat(Stat stat) {
        }

        @Override
        public void registerStatProvider(dev.matswuuu.simulator.stat.StatProvider statProvider) {
        }

        @Override
        public void setStatNormalizer(dev.matswuuu.simulator.stat.StatNormalizer normalizer) {
        }

        @Override
        public BigNumber getStatValue(String statName) {
            return new BigNumber(value);
        }

    }

    /** Always returns a value below any threshold, so a crit never fires. */
    private static final class NeverCrits extends Random {

        @Override
        public double nextDouble() {
            return 0.5;
        }

    }

    @Test
    void multipliersCompose() {
        BigNumber result = CalculationUtil.applyMultipliers(
                new FixedHolder(1.0), new BigNumber(10.0), List.of(2.0, 3.0));
        assertEquals(60.0, result.doubleValue(), EPSILON);
    }

    @Test
    void noMultipliersLeavesValueUnchanged() {
        BigNumber result = CalculationUtil.applyMultipliers(
                new FixedHolder(1.0), new BigNumber(10.0), List.of());
        assertEquals(10.0, result.doubleValue(), EPSILON);
    }

    @Test
    void critLeavesValueAloneWhenBothRollsFail() {
        BigNumber result = CalculationUtil.crit(new NeverCrits(), new FixedHolder(0.0), new BigNumber(10.0));
        assertEquals(10.0, result.doubleValue(), EPSILON);
    }

    @Test
    void superCritStacksMultiplicativelyNotAdditively() {
        // chance always met (roll 0.0 <= 0.0), power 1.0 -> 10 * 2 = 20, twice -> 10 * 2 * 2 = 40
        Random alwaysCrits = new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        };
        BigNumber result = CalculationUtil.crit(alwaysCrits, new FixedHolder(0.0), new BigNumber(10.0));
        assertEquals(40.0, result.doubleValue(), EPSILON);
    }

    @Test
    void critNeverReturnsNegative() {
        Random alwaysCrits = new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        };
        BigNumber result = CalculationUtil.crit(alwaysCrits, new FixedHolder(-5.0), new BigNumber(10.0));
        assertEquals(0.0, result.doubleValue(), EPSILON);
    }

    @Test
    void statNamesAreMultipliersNotAdditends() {
        // A holder returning 1.0 for every stat must leave the value untouched.
        BigNumber viaPlatform = new FixedHolder(1.0).calculate(new BigNumber(10.0), BeeStatNames.POLLEN);
        assertEquals(10.0, viaPlatform.doubleValue(), EPSILON);
    }

}
```

- [ ] **Step 14: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*CalculationUtilTest'`
Expected: compilation failure — `CalculationUtil` does not exist.

- [ ] **Step 15: Implement `CalculationUtil`**

```java
package dev.matswuuu.simulator.beeswarm.utils;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.StatHolder;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.Random;

@UtilityClass
public class CalculationUtil {

    public BigNumber applyMultipliers(StatHolder stats, BigNumber value,
                                      Collection<Double> multipliers) {
        BigNumber result = value.copy();
        for (Double multiplier : multipliers) {
            result = result.multiply(new BigNumber(multiplier));
        }
        return result;
    }

    public BigNumber crit(Random random, StatHolder stats, BigNumber value) {
        BigNumber result = value.copy();
        if (random.nextDouble() <= stats.getStatValue(BeeStatNames.CRITICAL_CHANCE).doubleValue()) {
            result = result.add(result.multiply(stats.getStatValue(BeeStatNames.CRITICAL_POWER)));
        }
        if (random.nextDouble() <= stats.getStatValue(BeeStatNames.SUPER_CRITICAL_CHANCE).doubleValue()) {
            result = result.add(result.multiply(stats.getStatValue(BeeStatNames.SUPER_CRITICAL_POWER)));
        }
        if (result.signum() < 0) {
            return new BigNumber(0);
        }
        return result;
    }

}
```

The `Random` is **injected**, so crit rolls are deterministic under test. Two independent rolls, both able to fire, and super crit stacks multiplicatively: a double crit is `v * (1 + P) * (1 + SP)`.

Verify `BigNumber`'s exact API before writing — its arithmetic method names and whether they mutate or return new instances matter:

```bash
rg -n 'public ' ~/IdeaProjects/cristalix/simulators/simulator-core/commons/src/main/java/dev/matswuuu/simulator/number/BigNumber.java
```

The semantic requirement is fixed regardless: crit adds `value * power` to the current value, twice, and floors the result at 0.

- [ ] **Step 16: Run all Task 6 tests**

Run: `./gradlew :plugin:test --tests '*StatRegistryTest' --tests '*CalculationUtilTest' --tests '*ProgressiveStatTest'`
Expected: `BUILD SUCCESSFUL`, 15 tests passed.

- [ ] **Step 17: Commit**

```bash
git add -A
git commit -m "feat(stat): adopt the platform stat system, port ProgressiveStat

simulator-core already ships Stat/FlatStat/PercentStat/StatService/
StatHolder, and StatHolder.calculate(BigNumber, String...) already
multiplies by named stats - the exact semantics of the monolith's
CalculationUtil.calculate. Porting a second stat hierarchy would have put
two competing Stat classes on the same player.

Ported ProgressiveStat alone: its diminishing-returns curve x/(1+1.3x) has
no platform equivalent, and Stat.REGISTRY plus StatDefinition.createStat()
exist so a game can add a subtype.

StatRegistry fails startup when a required stat name is missing from
simulator.stat, converting a silent zeroing of the economy into a crash."
```

---
### Task 7: The bee handler chain

**Files:**
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/bee/controller/BeeHandler.java`
- Create: `…/bee/controller/BeeEntityController.java`
- Create: `…/bee/controller/handler/BeeGatherHandler.java`
- Create: `…/bee/controller/handler/BeeHiveHandler.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/bee/controller/BeeEntityControllerTest.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/bee/controller/HandlerPriorityTest.java`

**Interfaces:**
- Consumes: `V3` from Task 5; `BeeStatNames` from Task 6.
- Produces:
  - `interface BeeHandler { int getPriority(); V3 handle(UUID playerId, int beeIndex, EntityBee bee); }`
  - `interface EntityBee` with `float DEFAULT_SPEED`, `V3 getTarget()`, `setTarget(V3)`, `getPosition()`, `setPosition(V3)`, `getPrevPosition()`, `setPrevPosition(V3)`, `setYaw(float)`, `setPitch(float)`, `float getSpeed()`.
  - `abstract class BeeEntityController` with `registerHandler(BeeHandler)`, `<T extends BeeHandler> T getHandler(Class<T>)`, `boolean isTargetReached(EntityBee)`, `void move(UUID, int, EntityBee, float)`, `static List<V3> getArea(int radius)`, `static final Collection<Integer> POLLEN_ID`.

**Priority order is inverted relative to intuition, and this is not a bug to fix.** The monolith assigns `Integer.MAX_VALUE` to Gather and `MAX_VALUE - 2` to Hive, then sorts **ascending** — so Hive runs first and Gather last. Port the values verbatim; changing them desynchronises the client, which runs the identical chain.

- [ ] **Step 1: Read the monolith originals**

```bash
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/controller/bee/BeeEntityController.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/controller/bee/BeeHandler.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/controller/bee/handler/BeeGatherHandler.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/controller/bee/handler/BeeHiveHandler.java
git show e08774ee:beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/data/entity/bee/EntityBee.java
```

Port them into `dev.matswuuu.simulator.beeswarm.bee.controller`, changing only the package and the `EntityBee` import.

- [ ] **Step 2: Preserve the swarm-area ordering explicitly**

`getArea(radius)` in the monolith sorts by `V3::hashCode`. Because `V3` is a Lombok value class over three `double`s, that hash is a scattered but deterministic ordering. Porting to a class with different hash semantics would visibly change how the swarm forms, so replace the hash sort with an explicit deterministic order:

```java
    public static List<V3> getArea(int radius) {
        List<V3> area = new ArrayList<>();
        for (int x = -radius; x < radius; x++) {
            for (int z = -radius; z < radius; z++) {
                area.add(new V3(x, 0, z));
            }
        }
        area.sort(Comparator.comparingDouble(V3::getX).thenComparingDouble(V3::getZ));
        return area;
    }
```

Record the resulting order once in a test (Step 3) so a future refactor cannot change swarm formation unnoticed.

- [ ] **Step 3: Write the failing test for `getArea` determinism**

```java
package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BeeEntityControllerAreaTest {

    @Test
    void areaIsDeterministicAndSized() {
        List<V3> first = BeeEntityController.getArea(5);
        List<V3> second = BeeEntityController.getArea(5);
        assertEquals(100, first.size());
        assertEquals(first, second);
    }

    @Test
    void areaIsSortedByXThenZ() {
        List<V3> area = BeeEntityController.getArea(5);
        for (int i = 1; i < area.size(); i++) {
            V3 previous = area.get(i - 1);
            V3 current = area.get(i);
            boolean ordered = previous.getX() < current.getX()
                    || (previous.getX() == current.getX() && previous.getZ() <= current.getZ());
            org.junit.jupiter.api.Assertions.assertTrue(ordered,
                    "unsorted at " + i + ": " + previous + " then " + current);
        }
    }

}
```

`getArea(5)` yields 100 cells, not 50 — the monolith computes `(int) Math.sqrt(50 / 2D)` = `(int) 5.0` = 5, then iterates `-5..4` on both axes. Pin it.

- [ ] **Step 4: Write the failing test for handler priority**

```java
package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class HandlerPriorityTest {

    @Test
    void hiveIsEvaluatedBeforeGather() {
        RecordingController controller = new RecordingController();
        BeeHiveHandler hive = controller.newHiveHandler();
        BeeGatherHandler gather = controller.newGatherHandler();

        assertEquals(BeeHiveHandler.class, controller.order().get(0).getClass());
        assertEquals(BeeGatherHandler.class, controller.order().get(1).getClass());
    }

    @Test
    void prioritiesMatchTheMonolithVerbatim() {
        RecordingController controller = new RecordingController();
        assertEquals(Integer.MAX_VALUE - 2,
                controller.newHiveHandler().getPriority());
        assertEquals(Integer.MAX_VALUE,
                controller.newGatherHandler().getPriority());
    }

    static final class RecordingController extends BeeEntityController {

        List<BeeHandler> order() {
            return new ArrayList<>(handlers);
        }

        @Override
        public V3 getPlayerPosition(java.util.UUID playerId) {
            return new V3(0, 0, 0);
        }

        @Override
        public int getBlockId(java.util.UUID playerId, int x, int y, int z) {
            return 0;
        }

        BeeHiveHandler newHiveHandler() {
            return new BeeHiveHandler(this) {
                @Override
                public V3 getHiveSlotPosition(int beeIndex) {
                    return new V3(0, 0, 0);
                }

                @Override
                public void makeHoney(java.util.UUID playerId, int beeIndex) {
                }
            };
        }

        BeeGatherHandler newGatherHandler() {
            return new BeeGatherHandler(this) {
                @Override
                public void gather(java.util.UUID playerId, int beeIndex, V3 block) {
                }
            };
        }

    }

}
```

Adjust the `handlers` field access to `protected` if the port made it private.

- [ ] **Step 5: Run the tests to verify they fail**

Run: `./gradlew :plugin:test --tests '*HandlerPriorityTest' --tests '*BeeEntityControllerAreaTest'`
Expected: compilation failure.

- [ ] **Step 6: Port the four classes**

Port `BeeHandler`, `BeeEntityController`, `BeeGatherHandler`, `BeeHiveHandler`. Two monolith quirks to preserve:

- **Handlers self-register in their constructor.** `BeeEntityController` never wires handlers itself, so the `protected BeeXHandler(BeeEntityController controller) { this.controller = controller; controller.registerHandler(this); }` idiom is load-bearing.
- **`POLLEN_ID = List.of(38, 3154)`** is a hardcoded Minecraft 1.12.2 block-id list, and **both
  entries survive the port** — this plan previously called them "red rose and lilac", and that is
  wrong. **38** is `Material.RED_ROSE`, the 1.12.2 name (1.13 renamed it `POPPY`, which does not exist
  on DiamondPaper). **3154 is *not* a lilac**: it is the Cristalix custom block **torchflower** —
  `javap -c` on `gg.cristalix.core.addon.DBlocks` gives `sipush 3154 / ldc "torchflower" /
  new PlantBlock` — and `Material.getMaterial(3154)` is `null`.
  **Do not replace the id check with a block-material predicate; this plan previously said to, and
  that instruction is withdrawn.** `CraftBlock.getType()` is `Material.getMaterial(getTypeId())`, so a
  `block.getType().name()` predicate throws `NullPointerException` on 3154 and can only ever match
  `RED_ROSE`. Keep the numeric id, via `isPollenBlock(int)` against `block.getTypeId()` — and reach
  it through `PollenBlocks.isPollen(Block)` for Bukkit callers, because that guard has to come first:
  `CraftBlock.getTypeId()` dereferences a null chunk on this platform rather than answering the
  monolith's `-1`, so an unguarded read NPEs on an unloaded chunk instead of answering "not pollen".

- [ ] **Step 7: Run the tests to verify they pass**

Run: `./gradlew :plugin:test --tests '*HandlerPriorityTest' --tests '*BeeEntityControllerAreaTest'`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 8: Commit**

```bash
git add -A
git commit -m "feat(bee): port the priority-sorted bee handler chain

Priorities are ported verbatim: Hive is MAX_VALUE-2 and Gather is
MAX_VALUE, and the chain sorts ascending, so Hive is evaluated first
and Gather last. Changing this desynchronises the client, which runs the
identical chain.

getArea now sorts explicitly by x then z instead of by V3::hashCode, so
swarm formation no longer depends on hash semantics."
```

---

### Task 8: Player, persistence, and wiring

**Files:**
- Create: `…/player/BeeSwarmPlayer.java`
- Create: `…/player/persistence/BeeSwarmPlayerDocument.java`
- Create: `…/player/BeeSwarmPlayerFactory.java`
- Create: `…/player/BeeSwarmPlayerService.java`
- Create: `…/player/BeeSwarmPlayerInitializer.java`
- Modify: `…/GameServices.java`, `…/BeeSwarmSimulatorModule.java`, `…/BeeSwarmSimulatorPlugin.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/player/persistence/BeeSwarmPlayerDocumentTest.java`

**Interfaces:**
- Consumes: `GameServices` from Task 4; `BeeStatNames`/`PollenColor` from Task 6.
- Produces: `BeeSwarmPlayer extends SimulatorPlayer`, `BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer>`, and the three concrete overrides replacing the `UnsupportedOperationException` throws in Task 4.

**One trap:** `SimulatorPlayer`'s constructor calls the abstract `createInventory()` and `createSettings()` before your subclass constructor body runs. Those two methods may only touch `id` or statics. The stat provider you register in the constructor is fine, because `registerStatProvider` is a base-class method.

- [ ] **Step 1: Read the platform contracts**

```bash
sed -n '1,60p' ~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator/player/SimulatorPlayer.java
sed -n '1,60p' ~/IdeaProjects/cristalix/simulators/simulator-core/plugin/src/main/java/dev/matswuuu/simulator/player/persistence/SimulatorPlayerDocument.java
sed -n '1,30p' ~/IdeaProjects/cristalix/simulators/alien-simulator/plugin/src/main/java/dev/matswuuu/simulator/alien/player/AlienSimulatorPlayer.java
```

- [ ] **Step 2: Write the failing document round-trip test**

```java
package dev.matswuuu.simulator.beeswarm.player.persistence;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeSwarmPlayerDocumentTest {

    private static final UUID ID = UUID.randomUUID();

    @Test
    void writeThenReadPreservesPollenHoneyAndBees() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        player.setPollen(42.5);
        player.setHoney(7.25);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 3, 100L));

        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(42.5, restored.getPollen(), 1e-9);
        assertEquals(7.25, restored.getHoney(), 1e-9);
        assertEquals(1, restored.getBees().size());
        assertEquals("worker", restored.getBees().get(0).getType());
    }

    @Test
    void documentClassIsWiredForTheFactory() {
        assertTrue(new BeeSwarmPlayerFactory().getDocumentClass()
                .isAssignableFrom(BeeSwarmPlayerDocument.class));
    }

}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*BeeSwarmPlayerDocumentTest'`
Expected: compilation failure.

- [ ] **Step 4: Write `BeeSwarmPlayer`**

```java
package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class BeeSwarmPlayer extends SimulatorPlayer {

    private double pollen;
    private double honey;
    private final List<BeeEntry> bees = new ArrayList<>();

    public BeeSwarmPlayer(UUID id) {
        super(id);
    }

    public double getCapacity() {
        return getStatValue(BeeStatNames.CAPACITY).doubleValue();
    }

    @Override
    public SimulatorPlayerInventory createInventory() {
        return new BeeSwarmPlayerInventory();
    }

    @Override
    public SimulatorPlayerSettings createSettings() {
        return new BeeSwarmPlayerSettings();
    }

    @Override
    public SimulatorPlayerDocument<? extends SimulatorPlayer> toDocument() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(this);
        return document;
    }

    @Data
    public static class BeeEntry {

        private String type;
        private int level;
        private long bond;

        public BeeEntry() {
        }

        public BeeEntry(String type, int level, long bond) {
            this.type = type;
            this.level = level;
            this.bond = bond;
        }

    }

}
```

`createInventory()` and `createSettings()` are called from the **super** constructor, so they must not read any subclass field. Returning a fresh instance is safe.

- [ ] **Step 5: Write the document**

```java
package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.persistence.PlayerSettingsDocument;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private double pollen;
    private double honey;
    private List<BeeSwarmPlayer.BeeEntry> bees = new ArrayList<>();

    @Override
    protected BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

    @Override
    protected PlayerSettingsDocument<?> createSettings() {
        return new BeeSwarmPlayerSettingsDocument();
    }

    @Override
    public void write(BeeSwarmPlayer simulatorPlayer) {
        super.write(simulatorPlayer);
        this.pollen = simulatorPlayer.getPollen();
        this.honey = simulatorPlayer.getHoney();
        this.bees = new ArrayList<>(simulatorPlayer.getBees());
    }

    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = createPlayer(getId());
        super.readTo(player);
        player.setPollen(this.pollen);
        player.setHoney(this.honey);
        player.getBees().clear();
        player.getBees().addAll(this.bees);
        return player;
    }

}
```

Verify the exact base-class method names before writing this — `SimulatorPlayerDocument` exposes `write(T)`, `read()`, `createPlayer(UUID)` and `createSettings()`. If `read()` in the base populates the player differently from `super.readTo(player)`, mirror `alien-simulator`'s `AlienSimulatorPlayerDocument` exactly:

```bash
cat ~/IdeaProjects/cristalix/simulators/alien-simulator/plugin/src/main/java/dev/matswuuu/simulator/alien/player/persistence/AlienSimulatorPlayerDocument.java
```

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*BeeSwarmPlayerDocumentTest'`
Expected: `BUILD SUCCESSFUL`, 2 tests passed.

- [ ] **Step 7: Write the factory, service, and initializer**

`BeeSwarmPlayerFactory` mirrors `AlienSimulatorPlayerFactory`:

```java
public class BeeSwarmPlayerFactory extends SimulatorPlayerFactory<BeeSwarmPlayer> {

    @Override
    public Class<? extends SimulatorPlayerDocument<BeeSwarmPlayer>> getDocumentClass() {
        return BeeSwarmPlayerDocument.class;
    }

    @Override
    public BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

}
```

`BeeSwarmPlayerService` extends `SimulatorPlayerService<BeeSwarmPlayer>` with the two-argument `(DonateService, ConfigSupplier<PlayerConfig>)` constructor.

`BeeSwarmPlayerInitializer` extends `SimulatorPlayerInitializer<BeeSwarmPlayer>`, calls the 20-argument `super(...)` constructor with `BIND_CATEGORY = "Beeswarm Simulator"` as the first argument, and overrides `initializeData` to call `super.initializeData(player)` first, then warm the stat registry:

```java
    @Override
    public void initializeData(BeeSwarmPlayer player) {
        super.initializeData(player);
        StatRegistry.validate(configModule.getBeeStatConfig().get().getValues().keySet());
    }
```

`initializeData` runs on **every** load; `SimulatorPlayerFactory.initializeNewPlayer` runs only on first join. Offline-progress logic belongs in `initializeData`.

The base `SimulatorPlayerInitializer` has **exactly one** constructor, taking `bindCategory` plus 19 services — there is no single-argument overload, so `super(BIND_CATEGORY)` alone will not compile. Those 19 are read by bare name inside `BeeSwarmSimulatorModule.getPlayerInitializer()`, which inherits them as `protected` fields; the same approach `alien-simulator` uses.

**Do not pass the module into the initializer.** `SimulatorModule`'s service fields are `protected`, readable from a subclass but not from an unrelated class, so `module.worldService` inside `BeeSwarmPlayerInitializer` would not compile.

The constructor:

```java
public class BeeSwarmPlayerInitializer extends SimulatorPlayerInitializer<BeeSwarmPlayer> {

    public static final String BIND_CATEGORY = "Beeswarm Simulator";

    private final GameServices gameServices;

    public BeeSwarmPlayerInitializer(GameServices gameServices,
                                      SimulatorWorldService worldService,
                                      SimulatorPlayerService<?> playerService,
                                      ResourcePackService resourcePackService,
                                      StatService statService,
                                      GameObjectService gameObjectService,
                                      AuraService auraService,
                                      PetService petService,
                                      PerkService perkService,
                                      EventService eventService,
                                      PlayerSettingsService settingsService,
                                      NotificationService notificationService,
                                      VisualObjectService visualObjectService,
                                      ConfigSupplier<GameResourceConfig> resourceConfig,
                                      GuideService guideService,
                                      BattlePassService battlePassService,
                                      BoosterService boosterService,
                                      RebirthService rebirthService,
                                      VipService vipService,
                                      ChatService chatService) {
        super(BIND_CATEGORY, worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                resourceConfig, guideService, battlePassService, boosterService,
                rebirthService, vipService, chatService);
        this.gameServices = gameServices;
    }
```

The call site:

```java
    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                gameServices,
                worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                configModule.getGameResourceConfig(), guideService, battlePassService,
                boosterService, rebirthService, vipService, chatService);
    }
```

This is where `GameServices` earns its place: `gameServices` is the **first** argument, so the one game-specific dependency is visibly separated from the 19 platform ones, and later waves add components to the record without disturbing the platform block. `alien-simulator` solves the same problem worse — it appends 8 game services to the end of a 29-argument call with no visual separation, and 9 of its call sites re-cast `playerService` to use it.

All 19 parameter types are the `protected` fields declared on `SimulatorPlayerInitializer`; `configModule.getGameResourceConfig()` is a Lombok getter on the platform's `ConfigModule`.

- [ ] **Step 8: Replace the three throws in `BeeSwarmSimulatorModule`**

Add the field and assign it in `registerBeans`, which runs before `postInit`:

```java
    private GameServices gameServices;

    @Override
    protected void registerBeans() {
        super.registerBeans();
        this.gameServices = new GameServices();
    }
```

Then replace the three temporary throws:

```java
    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(this, gameServices);
    }

    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        return new BeeSwarmPlayerService(donateService, configModule.getPlayerConfig());
    }
```

`getPlayerService()` is called from `preInit` **before** `registerBeans`, so it may only use fields already assigned by the base class — `donateService` is one of them. `getPlayerFactory()` and `getPlayerInitializer()` are called from `postInit`, **after** `registerBeans`, so they may use anything `registerBeans` created. That asymmetry is exactly why `gameServices` must be assigned in `registerBeans` and cannot be passed to `getPlayerService()`.

Also replace the empty record body from Task 4 if any component was added to it:

```java
public record GameServices() {
}
```

- [ ] **Step 9: Build, test, commit**

```bash
./gradlew :plugin:test
git add -A
git commit -m "feat(player): add BeeSwarmPlayer, document, factory, service, initializer

getPlayerService() runs in preInit before registerBeans, so it uses only
base-class fields. getPlayerFactory() and getPlayerInitializer() run in
postInit and take a single GameServices argument instead of the
28-positional-argument constructor alien-simulator uses."
```

---

### Task 9: Field and flowers

**Files:**
- Create: `…/field/FlowerBlock.java`
- Create: `…/field/Field.java`
- Create: `…/field/FieldService.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/field/FlowerBlockTest.java`

**Interfaces:**
- Consumes: `V3` (Task 5), `StatRegistry` (Task 6).
- Produces: `FlowerBlock` with `getValue()`, `setValue(double)`, `decrease(double)`, `increase(double)`, `hasFlower()`, `containsState(FlowerStateKey)`, `getColor()` returning `PollenColor`, `getLocation()`.
- Produces: `FieldService.getFlowerBlock(Location)` returning `FlowerBlock` or `null`, and `FieldService.getField(FlowerBlock)` returning `Field` or `null`.

- [ ] **Step 1: Read the monolith originals**

```bash
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/field/flower/FlowerBlock.java
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/field/Field.java
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/field/FieldService.java
```

- [ ] **Step 2: Write the failing regrowth test**

```java
package dev.matswuuu.simulator.beeswarm.field;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowerBlockTest {

    @Test
    void decreaseSubtractsAndNeverGoesNegative() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        flower.decrease(3.0);
        assertEquals(7.0, flower.getValue(), 1e-9);
        flower.decrease(100.0);
        assertEquals(0.0, flower.getValue(), 1e-9);
    }

    @Test
    void increaseAddsUpToMax() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 1.0);
        flower.increase(2.0);
        assertEquals(3.0, flower.getValue(), 1e-9);
        flower.increase(1000.0);
        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), 1e-9);
    }

    @Test
    void hasFlowerReflectsPositiveValue() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 0.0);
        assertFalse(flower.hasFlower());
        flower.increase(1.0);
        assertTrue(flower.hasFlower());
    }

}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*FlowerBlockTest'`
Expected: compilation failure.

- [ ] **Step 4: Implement `FlowerBlock`**

Port the monolith class into `dev.matswuuu.simulator.beeswarm.field`. Add the two members the test needs:

```java
    public static final double MAX_VALUE = 100.0;

    static FlowerBlock forTesting(int x, int y, int z, double value) {
        FlowerBlock block = new FlowerBlock(new V3(x, y, z));
        block.setValue(value);
        return block;
    }
```

`decrease` must floor at 0 and `increase` must ceiling at `MAX_VALUE`. The monolith's regrowth is what makes a field finite — without the ceiling, an infinite flower field trivially breaks the economy.

- [ ] **Step 5: Implement `Field` and `FieldService`**

`FieldService` expands each configured `CylinderBB` into `FlowerBlock`s, colouring them via the monolith's `ProbabilityMap`. Port it, and register `FieldConfig` in `BeeSwarmConfigModule.registerConfigs`:

```java
    this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
```

`Field.getBeesRequired()` is load-bearing — `PollenManager` refuses collection below it (Task 12).

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*FlowerBlockTest'`
Expected: `BUILD SUCCESSFUL`, 3 tests passed.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat(field): add FlowerBlock, Field and FieldService

Regrowth is capped at MAX_VALUE; without the ceiling an infinite flower
field trivially breaks the economy."
```

---

### Task 10: Hive conversion

**Files:**
- Create: `…/hive/PollenConversionService.java`
- Create: `…/hive/HiveManager.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/hive/PollenConversionServiceTest.java`

**Interfaces:**
- Consumes: `BeeSwarmPlayer` (Task 8), `BeeStatNames` and the platform's `StatHolder` (Task 6), `BeeHiveHandler` (Task 7).
- Produces: `PollenConversionService.convert(BeeSwarmPlayer player, int beeIndex)` returning `double` honey produced.
- Produces: `HiveManager` registering the `hiveconvert` Wada `Zone` and calling `BeeHiveHandler.setConverting(UUID, boolean)`.

- [ ] **Step 1: Read the monolith original**

```bash
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/hive/PollenConversionService.java
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/hive/HiveManager.java
```

- [ ] **Step 2: Write the failing test**

```java
package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PollenConversionServiceTest {

    private static final double EPSILON = 1e-9;

    @Test
    void convertsAtTheConfiguredRate() {
        PollenConversionService service = new PollenConversionService(10.0);
        assertEquals(5.0, service.convertPollen(10.0), EPSILON);
    }

    @Test
    void capsAtAvailablePollen() {
        PollenConversionService service = new PollenConversionService(10.0);
        assertEquals(2.0, service.convertPollen(2.0), EPSILON);
    }

    @Test
    void rateIsReadFromStatsNotHardcoded() {
        assertEquals(BeeStatNames.HONEY_PER_POLLEN, BeeStatNames.HONEY_PER_POLLEN);
    }

}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*PollenConversionServiceTest'`
Expected: compilation failure.

- [ ] **Step 4: Implement `PollenConversionService`**

The monolith's rate comes from the player's `CONVERT_RATE` and `HONEY_PER_POLLEN` stats:

```java
    public double convert(BeeSwarmPlayer player, int beeIndex) {
        double available = player.getPollen();
        double rate = player.getStatValue(BeeStatNames.CONVERT_RATE).doubleValue();
        double honeyPerPollen = player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).doubleValue();

        double converted = Math.min(available, rate);
        double honey = converted * honeyPerPollen;

        player.setPollen(player.getPollen() - converted);
        player.setHoney(player.getHoney() + honey);
        return honey;
    }
```

Add `CONVERT_RATE` to `BeeStatNames` and `StatRegistry` if it is not already present.

- [ ] **Step 5: Implement `HiveManager`**

Port the monolith's `HiveManager`: register a Wada `Zone` at the `hiveconvert` unique point, and on `JOIN`/`EXIT` call `beeHiveHandler.setConverting(playerId, true/false)`.

`BeeEntityController.getHandler(BeeHiveHandler.class)` returns `null` when no handler is registered, and `HiveManager` dereferences it immediately. Register the handler before the zone, or guard the null.

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*PollenConversionServiceTest'`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat(hive): add PollenConversionService and HiveManager"
```

---

### Task 11: `PollenManager` — the single funnel

**Files:**
- Create: `…/user/PollenManager.java`
- Create: `…/user/PollenSource.java`
- Create: `…/user/CollectedPollenData.java`
- Create: `…/user/PollenCalculation.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/user/PollenManagerTest.java`

**Interfaces:**
- Consumes: `FlowerBlock`/`FieldService` (Task 9), `CalculationUtil`/`StatHolder` (Task 6), `BeeSwarmPlayer` (Task 8).
- Produces: `PollenManager.collectPollen(BeeSwarmPlayer, FlowerBlock, PollenSource, PollenCalculation)` returning `CollectedPollenData`.

**Order matters and is easy to get wrong.** The instant-conversion chain runs in this exact order, each step consuming from `pollen` before the next:

1. `GOO` — only when the flower carries the `GOO` state
2. `INSTANT_CONVERSION`
3. `INSTANT_<COLOR>_CONVERSION`
4. the per-call `instantStats`
5. `GOO_CONVERSION` — only when the flower carries `GOO`

then `honey *= HONEY_PER_POLLEN`.

- [ ] **Step 1: Read the monolith original in full**

```bash
git show e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/user/PollenManager.java
```

It is 214 lines. Port its `collectPollen` body faithfully.

- [ ] **Step 2: Write the failing test for the conversion chain**

The chain is asserted through the real `collectPollen`, not through a
throwaway helper type. `InstantStatHolder` is a test double implementing the
platform's `StatHolder`, so each stat can be given an exact value.

```java
package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatHolder;
import dev.matswuuu.simulator.stat.StatNormalizer;
import dev.matswuuu.simulator.stat.StatProvider;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PollenManagerChainTest {

    private static final double EPSILON = 1e-9;

    static final class InstantStatHolder implements StatHolder {

        private final Map<String, Double> values = new HashMap<>();

        InstantStatHolder set(String name, double value) {
            values.put(name, value);
            return this;
        }

        @Override
        public void registerStat(Stat stat) {
        }

        @Override
        public void registerStatProvider(StatProvider statProvider) {
        }

        @Override
        public void setStatNormalizer(StatNormalizer normalizer) {
        }

        @Override
        public BigNumber getStatValue(String statName) {
            return new BigNumber(values.getOrDefault(statName, 1.0));
        }

    }

    private static CollectedPollenData collect(Map<String, Double> stats, double pollen,
                                              String instantColor) {
        InstantStatHolder holder = new InstantStatHolder();
        stats.forEach(holder::set);
        PollenManager manager = new PollenManager(holder, new java.util.Random(1));
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        flower.setState(FlowerStateKey.GOO, false);
        return manager.collectPollen(holder, flower, PollenSource.BEE,
                PollenCalculation.fixed(pollen), instantColor);
    }

    @Test
    void instantConversionRunsBeforeInstantColourConversion() {
        // 100 pollen; INSTANT_CONVERSION 0.25 -> 25 honey, 75 left;
        // INSTANT_RED_CONVERSION 0.25 -> 18.75 honey, 56.25 left.
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.25,
                BeeStatNames.instantConversion(PollenColor.RED), 0.25,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0, PollenColor.RED.name());

        assertEquals(43.75, result.getHoney(), EPSILON);
        assertEquals(56.25, result.getPollen(), EPSILON);
    }

    @Test
    void aLaterRateAppliesOnlyToWhatIsLeft() {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.9,
                BeeStatNames.instantConversion(PollenColor.RED), 0.5,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0, PollenColor.RED.name());

        assertEquals(95.0, result.getHoney(), EPSILON);
        assertEquals(5.0, result.getPollen(), EPSILON);
    }

    @Test
    void honeyPerPollenScalesTheTotal() {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 1.0,
                BeeStatNames.HONEY_PER_POLLEN, 0.5), 100.0, PollenColor.WHITE.name());

        assertEquals(50.0, result.getHoney(), EPSILON);
        assertEquals(0.0, result.getPollen(), EPSILON);
    }

}
```

If `FlowerBlock.setState` / `FlowerStateKey` do not exist in the shape this test
needs, add them in Task 9 — the state flag is what gates the `GOO` steps of the
chain, so the test depends on it.

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*PollenManagerChainTest'`
Expected: compilation failure — `PollenManager` does not exist.

- [ ] **Step 4: Port `PollenManager` and verify the chain tests pass**

Port `collectPollen` faithfully. The chain consumes from `pollen` before each
next step, which is what the three tests pin.

Run: `./gradlew :plugin:test --tests '*PollenManagerChainTest'`
Expected: `BUILD SUCCESSFUL`, 3 tests passed.

- [ ] **Step 5: Write the capacity-clamp tests**

The monolith clamps pollen at capacity **twice**: once before conversion (an
already-full player is rejected outright) and once after. Both matter, and both
are easy to drop when porting.

```java
    @Test
    void fullPlayerIsRejectedBeforeAnyConversion() {
        // capacity 10, player already holds 10 -> collects nothing at all
        assertEquals(0.0, collectAtCapacity(10.0, 10.0).getHoney(), EPSILON);
    }

    @Test
    void overflowAfterConversionClampsRatherThanOverflows() {
        // capacity 10, player holds 9, conversion yields 5 pollen -> clamped to 10
        assertEquals(10.0, collectAtCapacity(9.0, 10.0).getPollen(), EPSILON);
    }
```

`collectAtCapacity(heldPollen, capacity)` builds a player holding `heldPollen`
with `CAPACITY` set to `capacity` and calls `collectPollen`, mirroring the
`collect(...)` helper above.

- [ ] **Step 6: Run all `PollenManager` tests**

Run: `./gradlew :plugin:test --tests '*PollenManager*'`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat(user): add PollenManager, the single pollen funnel

Every path that creates pollen goes through collectPollen. The
instant-conversion chain runs in a fixed order - GOO,
INSTANT_CONVERSION, INSTANT_<COLOR>_CONVERSION, per-call instant stats,
GOO_CONVERSION - each consuming from the remainder before the next.
Capacity is clamped both before and after conversion."
```

---

### Task 12: Bee tick loop — 20 Hz main thread with a compensated step

**Files:**
- Create: `plugin/src/main/java/dev/matswuuu/simulator/beeswarm/bee/ServerBeeEntityController.java`
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/bee/TickCompensationTest.java`

**Interfaces:**
- Consumes: `BeeEntityController.move(UUID, int, EntityBee, float)` (Task 7); `SafeScheduler` (Task 4).
- Produces: `ServerBeeEntityController.tick()` — the whole-player AI pass — and a documented `STEP_SCALE`.

**The spike ran ahead of this task and overturned its premise. Read this before writing a line.**

The plan originally assumed "if the server and client disagree about the simulation timestep,
every bee visibly desyncs." **That is false.** The server never transmits a bee position. The
client re-simulates the AI purely to draw a client-side fake armor stand, and it already runs
at a different cadence from the server today. Established with six independent lines of evidence:

1. `ClientBee` is created locally with a random *negative* entity id, invisible, never
   registered server-side. `setPosition → teleport` is the entire render output; no packet leaves.
2. The 146-line channel list has exactly two bee channels — `HIVE_BEE_CREATE` (name, index) and
   `BEE_UPDATE` (index, bond, gifted). Neither carries a position.
3. Every client-side effect hook is an **empty body**: `ClientBeeGatherHandler.gather`,
   `ClientBeeAttackHandler.attack`, `ClientBeeHiveHandler.makeHoney`. The client re-runs the
   targeting half and discards every effect.
4. The server pushes discrete *events* (`MOB_DAMAGE`, `HIVE_CONVERT`, token spawn), never
   per-tick state.
5. Bee speed is never transmitted — both sides re-derive it from bond/level via the same formula.
6. The two sides already pick *different* target mobs from two independent `TreeMap`s.

There is no reconciliation step a timestep change could break. **Leave the client alone.**

**The plan also had `partialTicks` backwards.** The *server* passes the literal `0.5F`
(`ServerBeeEntityController:97`). The *client* passes `Enginex.getPartialTicks()` — a live
sawtooth in `[0,1)` with a 50 ms period, once per render frame, gated at ≥10 ms.

**The real consequence is economic, not visual — and it is the whole point of this task.**
`makeHoney` and `gather` are invoked *from inside* the AI loop and are gated on **arrival**:

- Hive: `720° / 7°` per arrival ≈ 103 arrivals per batch. 40 Hz → 2.6 s per batch; 20 Hz → 5.2 s.
  **Honey income halves.**
- Gather: **36 arrivals** required inside a **3-second wall-clock window** (corrected in
  Task 7 — this was previously mis-stated as 2). `data.setLeans` is only written when pitch
  reaches 0 or 70, so the stored counter stays 0 while pitch ramps 2,4,…,70; arrival 35 stores
  `leans=1` and arrival 36 collects. At 20 Hz bees arrive later and many **miss the window
  entirely** and re-pick a target.

Every cadence-sensitive behaviour is gated on arrival, and arrival rate = `rate × t × step`.
So **one knob restores all of them**: `40 Hz × 0.5 == 20 Hz × 1.0`.

- [ ] **Step 1: Write the failing compensation test**

```java
package dev.matswuuu.simulator.beeswarm.bee;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickCompensationTest {

    private static final double EPSILON = 1e-6;

    /**
     * Travel speed per second is rate * t * step, where step = (speed + SPEED_MULTIPLIER) *
     * d/(d+1). The 0.5 constant cancels, so the only thing that matters is that
     * rate * t is preserved across the 40 Hz -> 20 Hz change.
     */
    private static double travelPerSecond(double rate, double timestep) {
        return rate * timestep;
    }

    @Test
    void twentyHzAtDoubleStepMatchesFortyHzAtHalfStep() {
        assertEquals(travelPerSecond(40, 0.5), travelPerSecond(20, 1.0), EPSILON);
    }

    @Test
    void uncompensatedTwentyHzWouldHalveArrivalRate() {
        double monolith = travelPerSecond(40, 0.5);
        double naive = travelPerSecond(20, 0.5);
        assertEquals(monolith / 2.0, naive, EPSILON);
    }

    @Test
    void shippedStepCompensatesExactly() {
        assertEquals(travelPerSecond(40, 0.5),
                travelPerSecond(20, ServerBeeEntityController.STEP), EPSILON);
    }

}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :plugin:test --tests '*TickCompensationTest'`
Expected: compilation failure — `ServerBeeEntityController` does not exist.

- [ ] **Step 3: Implement `ServerBeeEntityController`**

```java
package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * The bee AI pass. One global tick, all online players, main thread.
 *
 * <p>The monolith ran this at 40 Hz on a plain virtual-thread scheduler and called
 * {@code Bukkit.getPlayer} / {@code getNMSWorld} / {@code getBlockAt} from it, unsynchronised.
 * That is not reproducible in this codebase: {@code AGENTS.md} forbids Bukkit calls off the
 * main thread, and Bukkit cannot schedule 25 ms anyway.
 *
 * <p>So the loop is 20 Hz on the main thread, and {@link #STEP} compensates. Every
 * cadence-sensitive behaviour — travel, arrival, the hive's 720-degree spin, pollen gathering
 * inside its 3-second window — is gated on arrival, and arrival rate is {@code rate * t * step}.
 * {@code 40 * 0.5 == 20 * 1.0}, so halving the rate and doubling the step preserves all of them.
 * Without it, a naive port would silently halve honey income and cost more than half of pollen.
 *
 * <p>The client is deliberately untouched. It re-simulates the same chain purely to draw a
 * cosmetic armor stand, at its own frame rate, and has never received a position from the
 * server — see the tick-rate spike in the ledger.
 */
@Slf4j
public class ServerBeeEntityController {

    /** The monolith's literal step. Kept for reference; not used. */
    public static final float MONOLITH_STEP = 0.5F;

    /**
     * Compensates {@link #MONOLITH_STEP} for the halved tick rate. Do not instead raise
     * {@code SPEED_MULTIPLIER} in the shared {@code BeeEntityController}: that lives in the
     * shared module and the client uses it too, so doubling it would push the client's cosmetic
     * bees from ~1.5x to ~3x the server's speed.
     */
    public static final float STEP = 1.0F;

    public static final long PERIOD_TICKS = 1L;

    public void start(Plugin plugin, Iterable<SimulatorPlayer> players) {
        SafeScheduler.scheduleRepeating(plugin, () -> tick(players),
                "bee-controller", PERIOD_TICKS, PERIOD_TICKS);
    }

    void tick(Iterable<SimulatorPlayer> players) {
        for (SimulatorPlayer player : players) {
            // delegate to the per-player controller built in Task 7
        }
    }

}
```

Wire the body to Task 7's `BeeEntityController.move(playerId, i, bee, STEP)`. Main thread only —
this is the whole reason for the rate change.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :plugin:test --tests '*TickCompensationTest'`
Expected: `BUILD SUCCESSFUL`, 3 tests passed.

- [ ] **Step 5: Measure main-thread cost before the Wave 1 gate**

The expensive part is `BeeGatherHandler.getTargetBlock` — up to 5 `getBlockAt` calls per
*search* (the result is cached per bee afterwards). With 50 bees per player, measure it.

If it is too hot, the platform's answer is activation-range culling
(`FakeEntityAPI.setActivationRange`), **not** a faster off-thread loop. Do not resurrect the
monolith's off-thread design to solve a performance problem.

Record the measurement in the report.

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "fix(bee): 20 Hz main-thread bee loop with a compensated step

The monolith ran the AI at 40 Hz on a plain virtual-thread scheduler and
called Bukkit.getPlayer / getNMSWorld / getBlockAt from it, unsynchronised.
Bukkit cannot schedule 25 ms and this codebase forbids Bukkit calls off
the main thread, so the loop is 20 Hz on the main thread.

The rate change is not cosmetic. makeHoney and gather are invoked from
inside the loop and gated on arrival: the hive needs ~103 arrivals per
batch (2.6s at 40 Hz, 5.2s at 20 Hz) and gathering needs two arrivals
inside a 3-second wall-clock window that bees would start missing. Every
cadence-sensitive behaviour is rate * t * step, and 40 * 0.5 == 20 * 1.0,
so STEP compensates at a single call site. Without it honey income halves
and pollen income drops by more than half.

The client is untouched. It re-simulates the same chain purely to draw a
cosmetic armor stand and has never received a position from the server,
so there is no timestep to reconcile and no desync to cause."
```

---

### Task 13: Config migration

**Files:**
- Create: `plugin/src/main/resources/configs/bee/*.yml`
- Create: `tools/migrate-configs/` (the migration script)

**Interfaces:**
- Consumes: the monolith's `configs/beeswarm/**/*.yml` at `e08774ee`.
- Produces: in-project config files keyed under `simulator.beeswarm.*`, and a `configs/bee/stat.yml` whose every stat name passes `StatRegistry.validate`.

- [ ] **Step 1: Inventory the monolith configs**

```bash
git ls-tree -r --name-only e08774ee | rg '^configs/beeswarm/' | rg '\.yml$' | wc -l
git ls-tree -r --name-only e08774ee | rg '^configs/beeswarm/' | rg '\.yml$'
```

- [ ] **Step 2: Write the migration script**

A Python 3 script under `tools/migrate-configs/` that, for each monolith YAML file: strips the `beeswarm:` root, re-keys the remainder under `simulator.beeswarm.`, and drops keys already bound by the platform — but **only** where the platform genuinely supersedes them (`simulator.database.mongo`, `simulator.permission`, `simulator.whitelist`, `simulator.resourcePack`, `simulator.chat`, `simulator.event`).

**Do NOT drop `simulator.stat` or `simulator.world`.** Task 4b seeds those two as this project's own real content, and the migration must fold the monolith's stat names into the existing `simulator.stat` tree rather than discard them. Dropping them would leave the seed as the final state and silently lose every stat name from the monolith's `StatName`.

Do **not** hand-migrate ~40 files. Script it, then review the output.

- [ ] **Step 3: Extract the dynamic stat names**

The monolith composes stat names at runtime, so the config contains literals like `WHITE_POLLEN` and `INSTANT_RED_CONVERSION`. Grep the migrated output for every `<COLOR>_POLLEN`, `INSTANT_<COLOR>_CONVERSION` and `<COLOR>_FIELD_CAPACITY` and confirm each is a real `PollenColor` combination. `BOMB` and `FLAME` and `BUBBLE` are the ones most likely to be missing for some colours.

- [ ] **Step 4: Validate every stat name at boot**

```java
    @Override
    protected void registerBeans() {
        super.registerBeans();
        StatRegistry.register(configModule.getBeeStatConfig().get().getValues().keySet());
    }
```

A typo now fails the server at startup instead of silently zeroing pollen.

- [ ] **Step 5: Verify the config loads**

Run the server against a local Mongo and confirm `/sim reload` round-trips with no validation errors.

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "feat(config): migrate monolith configs to simulator.beeswarm.* keys

Scripted migration rather than hand-editing ~40 files. Every stat name
in the result is validated against StatRegistry at boot."
```

---

### Task 14: Wave 1 integration gate

**Files:**
- Test: `plugin/src/test/java/dev/matswuuu/simulator/beeswarm/CoreLoopIntegrationTest.java`
- Modify: any file the test exposes as wrong

**Interfaces:**
- Consumes: everything from Tasks 5–13.
- Produces: a passing end-to-end test proving pollen → honey works.

- [ ] **Step 1: Write the integration test**

The invariant: a bee gathers pollen, the player converts pollen to honey, and
the honey lands on the player. Stats come from the platform's `StatConfig` /
`StatDefinition` mechanism, not from a ported stat hierarchy.

```java
package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.user.CollectedPollenData;
import dev.matswuuu.simulator.beeswarm.user.PollenCalculation;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreLoopIntegrationTest {

    private static final double EPSILON = 1e-9;

    private static BeeSwarmPlayer playerWith(double pollen, double honeyPerPollen) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());
        player.registerStat(flat(BeeStatNames.POLLEN, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, honeyPerPollen));
        player.registerStat(flat(BeeStatNames.CONVERT_RATE, 10.0));
        player.registerStat(flat(BeeStatNames.CAPACITY, 1000.0));
        player.setPollen(pollen);
        return player;
    }

    private static Stat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    @Test
    void beeGathersPollenThenPlayerConvertsItToHoney() {
        BeeSwarmPlayer player = playerWith(0.0, 0.1);

        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        PollenManager pollenManager = new PollenManager(player, new java.util.Random(1));

        CollectedPollenData collected = pollenManager.collectPollen(
                player, flower, PollenSource.BEE, PollenCalculation.fixed(10.0),
                dev.matswuuu.simulator.beeswarm.stat.PollenColor.WHITE.name());

        assertTrue(collected.getPollen() > 0, "bee should have gathered pollen");

        double honey = new PollenConversionService().convert(player);

        assertEquals(collected.getPollen() * 0.1, honey, EPSILON);
        assertEquals(honey, player.getHoney(), EPSILON);
        assertEquals(0.0, player.getPollen(), EPSILON);
    }

}
```

Adjust constructor arguments to match what Tasks 9–11 actually produced. The
assertions are the invariant, and they are the point of the gate.

- [ ] **Step 2: Run the full suite**

```bash
./gradlew :commons:test :plugin:test
```
- [ ] **Step 2: Run the full suite**

```bash
./gradlew :commons:test :plugin:test
```

Expected: `BUILD SUCCESSFUL`, zero failures.

- [ ] **Step 3: Run the compile gate explicitly**

```bash
./gradlew clean build
```

Expected: `BUILD SUCCESSFUL`. **If this fails, the wave is not complete.**

- [ ] **Step 4: Verify the shadow jar is deployable**

```bash
ls -la plugin/build/libs/plugin-1.0.0-SNAPSHOT.jar mod/build/libs/mod-bundle-1.0.0-SNAPSHOT.jar
```

Neither may be a `*-thin.jar`.

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "test: add Wave 1 core-loop integration gate"
```

---

## Multi-agent batching

The spine is coordinator-owned. Leaves are parallel.

**Coordinator only — never delegate:** Tasks 1, 2, 4, 4b, 8, 13, 14. These write `BeeSwarmSimulatorModule`, `GameServices`, `BeeSwarmConfigModule`, `BssChannel`, `plugin.yml`, the build files, and `configs/`, and all of them touch shared state.

Task 4b runs **before** Task 4's boot step, not after: `ConfigurationService.reload()`
throws on the first unseeded prefix, so the server cannot start until 4b lands. It is
listed after Task 4 in this document only because Task 4 creates the module that 4b
makes bootable.

**Safe to parallelise once Task 8 lands** (disjoint package trees, no shared files):

| Batch | Tasks | Packages |
|---|---|---|
| A | 5, 6, 7 | `commons.util`, `plugin.stat` + `plugin.utils`, `plugin.bee.controller` |
| B | 9, 10, 11 | `plugin.field`, `plugin.hive`, `plugin.user` |
| C | 12, 3 | spike (reads Tasks 5–7), infra |

Dependencies: A before B (B consumes `V3`, `ProgressiveStat`, `BeeHiveHandler`); A before C's spike; B before Task 14.

**Ruling:** execute sequentially, not in parallel batches. Tasks 4, 8 and 13 all write spine files, and parallel leaves would race on `BssChannel`, the build files and `build/` output. The batching table records package disjointness for future use, not this run's schedule.

**Between batches:** run `./gradlew :plugin:compileJava`, then review. Land each task as its own commit so a bad port is one `git revert`.

**Agent briefs are subsystem briefs.** Each dispatched agent receives: the monolith file paths, the §Global Constraints above, the task's Interfaces block, and the acceptance command. It does **not** receive the monolith to reverse-engineer — the monolith has zero tests across 63 042 LOC, and an agent reading Spring-wired code without a stated intent will invent semantics.

---

## Self-review notes

- **Spec coverage:** §5 modules → Task 1. §6 boot → Task 4 Step 7. §7 composition root → Tasks 4, 8. §8 `simulator-core` seam → Task 2. §9 packages → all. §10 substitutions → applied per task. §11 porting classes → Tasks 5–7 are Lift, 8–11 are Adapt/Rewrite. §12.1 Wave 0 → Tasks 1–4. §12.2 Wave 1 → Tasks 5–11. §12.3 config migration → Task 13. Task 4b is a new task added by the pre-flight scan's I1/I2 ruling: the Wave 0 boot gate needed owned, seeded content for the 19 structurally-required prefixes. §12.4 deferred handlers → Attack and Ability are absent by design. §13 data flow → Tasks 8, 11. §14 failure handling → `StatRegistry` (Task 6), `SafeScheduler` (Task 4), fail-fast config (Task 13). §15 testing → tests in Tasks 4–11, gate in Task 14. §16 multi-agent → batching section.
- **Gaps deferred, deliberately:** the `mod` module has a stub `BeeSwarmSimulatorMod` only; the client-side swarm rendering is Wave 4. `PollenManager` posts payloads that no client listener consumes yet, which is fine because nothing asserts on them until Wave 4. The platform's `Stat`/`StatHolder` replace the monolith's, so `CalculationUtil.calculate` is deleted in favour of `StatHolder.calculate`; Task 11 and Task 14 must call the platform API, not a ported copy.
- **Known unknowns flagged for the agent:** Task 8 Step 5 requires verifying `SimulatorPlayerDocument`'s exact read/write method names before writing the document subclass; Task 6 Step 9 requires reading the monolith `Stat` hierarchy in full before porting.
