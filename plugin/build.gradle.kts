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
