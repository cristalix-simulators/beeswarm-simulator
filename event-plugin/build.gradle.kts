plugins {
    id("com.gradleup.shadow") version "9.2.2"
}

ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "event-server/plugins/app-plugin.jar")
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
    implementation(rootProject.libs.simulator.event.plugin) {
        exclude(group = "ru.cristalix.core", module = "custom-blocks")
    }
    testImplementation(rootProject.libs.junit.jupiter)
    testRuntimeOnly(rootProject.libs.junit.platform.launcher)
    testRuntimeOnly(rootProject.libs.diamondpaper)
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

    processResources {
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
