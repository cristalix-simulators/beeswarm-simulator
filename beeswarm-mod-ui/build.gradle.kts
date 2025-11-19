import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
    id("io.freefair.lombok") version "8.12"
    alias(libs.plugins.cristalix.bundler)
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

sprukkitManagement {
    type = SprukkitExtension.Type.MOD
}

sprukkit {
    i18n.apply {
        isDirectRegistration = true
        localizationDir = File(rootProject.projectDir, "localization")
    }
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
    plugin("io.freefair.lombok")
    plugin("gg.cristalix.bundler")
}

ext {
    set("project-path", "/server")
    set("dev-outPath", "${get("dev-path")}/${get("project-path")}/mods")
    set("test-outPath", "${get("test-path")}/${get("project-path")}/mods")
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}/mods")
    set("no-wipe-outPath", "${get("no-wipe-path")}/${get("project-path")}/mods")
    set("fileName", "${rootProject.name}-mod-ui-bundle-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-mod-common"))
    implementation("dev.matswuuu.wada:tutorial:0.0.1")
    implementation("dev.matswuuu.twindetector:mod:1.0.0")
}

tasks {
    bundle {
        modName = "BeeSwarm-ui"
        mainClass = "dev.matswuuu.beeswarm.BeeSwarmUIMod"
        author = "matswuuu"
        asyncModLoad = true
        obfuscate = true
        modVersion = version.toString()
    }

    generateResourcesConfig {
        storageUrl = "https://storage.c7x.dev/matswuuu/beeswarm/v$version/"
        assets = setOf(
            File(projectDir.parent, "resources/sound/"),
            File(projectDir.parent, "resources/textures/amulet"),
            File(projectDir.parent, "resources/textures/badge"),
            File(projectDir.parent, "resources/textures/beeicon"),
            File(projectDir.parent, "resources/textures/donate"),
            File(projectDir.parent, "resources/textures/effect"),
            File(projectDir.parent, "resources/textures/entity/enemy/"),
            File(projectDir.parent, "resources/textures/gui"),
            File(projectDir.parent, "resources/textures/hotbar"),
            File(projectDir.parent, "resources/textures/item"),
            File(projectDir.parent, "resources/textures/model"),
            File(projectDir.parent, "resources/textures/passive"),
            File(projectDir.parent, "resources/textures/world"),
            File(projectDir.parent, "resources/model/item")
        )
    }

    build {
        dependsOn(jar)
        bundle.get()
    }

    jar {
        dependsOn(generateResourcesConfig)
        dependsOn(":beeswarm-mod-common:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }
}


afterEvaluate {
    tasks.named<gg.cristalix.bundler.BundlerTask>("bundle") {
        if (!name.contains("prod")) {
            keepnames("class gg.cristalix.** { *; }")
        }

        keepclassmembernames(
            """
            class ** {
                <fields>;
            }
            """.trimIndent()
        )
        printmapping(project.layout.buildDirectory.file("mapping.txt").get().asFile)
    }
}