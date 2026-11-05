plugins {
    id("com.gradleup.shadow") version "9.2.2"
    id("dev.matswuuu.deployment")
}

ext {
    set("dockerName", "event-server")
}

deployment {
    artifact = tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar").flatMap { it.archiveFile }
    remotePath = "event-server/plugins/app-plugin.jar"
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
        archiveFileName.set("${project.name}-${project.version}.jar")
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
