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
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}/plugins")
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
    implementation("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.8")

    compileOnly(libs.jgrapht)
    compileOnly("org.springframework.kafka:spring-kafka")
    compileOnly("com.github.loki4j:loki-logback-appender:1.6.0")

    compileOnly(libs.wada)
    implementation("ru.cristalix.core:unsafe:1.4.9")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
    implementation("ru.cristalix.core:common:1.1.10")
    implementation("ru.cristalix.core:public:1.5.7")
    implementation("ru.cristalix.core:brigadier:1.4.9")

    compileOnly("ru.cristalix.core:unsafe:1.4.9")
    compileOnly("ru.cristalix.core:custom-blocks:1.4.8")
    compileOnly("ru.cristalix.core:common:1.1.10")
    compileOnly("ru.cristalix.core:public:1.5.7")
    compileOnly("ru.cristalix.core:brigadier:1.4.9")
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