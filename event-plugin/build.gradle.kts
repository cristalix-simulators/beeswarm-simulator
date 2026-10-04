plugins {
    id("com.gradleup.shadow") version "9.2.2"
}

ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "event-server/plugins/Simulator-plugin.jar")
    set("dockerName", "event-server")
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    implementation(project(":plugin"))
    implementation(project(":event-commons"))
    implementation("dev.matswuuu.simulator:event-plugin:1.0.0-SNAPSHOT") {
        exclude(group = "ru.cristalix.core", module = "custom-blocks")
    }
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
    // diamondpaper (Bukkit API) is provided-scope transitively; tests need it at runtime, because
    // RespawnableEntityDefinition's `mob` default initialises AlienMobType, whose enum constants hold
    // constructor references to the NMS mobs. Runtime-only: no test source references NMS.
    testRuntimeOnly("gg.cristalix:diamondpaper:1.5.4")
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

    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        dependsOn(":plugin:jar")
        archiveClassifier.set("thin")
    }

    test {
        useJUnitPlatform()
    }
}
