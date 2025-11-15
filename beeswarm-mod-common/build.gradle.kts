import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    `java-library`
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
    id("io.freefair.lombok") version "8.12"
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

codeGen {
    isGenerateConfig = true
}

sprukkitManagement {
    type = SprukkitExtension.Type.UNKNOWN
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
    plugin("io.freefair.lombok")
}

dependencies {
    api(project(":beeswarm-constants"))
    api(libs.sprukkit.mod)
    api(libs.sprukkit.mod.addons)
    api("gg.cristalix:enginex:5.10.0-TEST-4")
}

tasks {
    jar {
        dependsOn(":beeswarm-constants:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }
}
