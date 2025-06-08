import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

ext {
    set("project-path", "/server")
    set("dev-outPath", "${get("dev-path")}/${get("project-path")}/plugins")
    set("test-outPath", "${get("test-path")}/${get("project-path")}/plugins")
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}2/plugins")
    set("no-wipe-outPath", "${get("no-wipe-path")}/${get("project-path")}/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

sprukkitManagement {
    type = SprukkitExtension.Type.PLUGIN
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(project(":beeswarm-core-packet"))
    implementation(libs.sprukkit)
    implementation(libs.sprukkit.queue.api)

    // For overriding old mongo version in Core
    compileOnly("org.mongodb:mongodb-driver-core:5.4.0")
    compileOnly("org.mongodb:mongodb-driver-reactivestreams:5.4.0")

    compileOnly(libs.jgrapht)
    compileOnly(libs.spring.kafka)
    compileOnly("org.apache.kafka:kafka-clients:4.0.0")
    compileOnly(libs.loki)

    implementation(libs.wada)
    implementation("ru.cristalix.core:bukkit-api:1.8.3")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
    compileOnly("ru.cristalix.core:custom-blocks:1.4.8")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.compilerArgs.add("--enable-preview")
        options.compilerArgs.add("-Xlint:-options")
    }

    jar {
        dependsOn(":beeswarm-constants:jar")
        dependsOn(":beeswarm-core-packet:jar")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}