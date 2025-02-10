import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.cristalix.bundler)
    id("io.freefair.lombok") version "8.12"
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.6"
}

sprukkitManagement {
    type = ManagementExtension.Type.MOD
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
    plugin("io.freefair.lombok")
    plugin("gg.cristalix.bundler")
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/server/mods")
    set("test-outPath", "${get("test-path")}/server/mods")
    set("prod-outPath", "${get("prod-path")}/server/mods")
    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(libs.sprukkit.mod)
    implementation(libs.sprukkit.mod.addons)
    annotationProcessor(libs.lombok)
}

tasks {
    bundle {
        modName = "BeeSwarm"
        mainClass = "dev.matswuuu.beeswarm.mod.BeeSwarmMod"
        author = "matswuuu"
        asyncModLoad = true
//        obfuscate = true
        modVersion = version.toString()
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(":beeswarm-constants:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}
