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
    set("project-path", "server")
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
    implementation("dev.matswuuu.twindetector:server:1.0.0")
    implementation(libs.sprukkit)
    implementation(libs.sprukkit.queue.api)
    implementation("org.apache.commons:commons-math3:3.6.1")

    compileOnly("org.jetbrains:annotations:26.0.2")

    implementation("org.mongodb:mongodb-driver-reactivestreams:5.5.0")
    compileOnly("org.mongodb:mongodb-driver-core:5.5.0")

    compileOnly(libs.jgrapht)
    compileOnly(libs.spring.kafka)
    compileOnly("net.dv8tion:JDA:5.6.1")

    implementation("ru.cristalix.core:custom-blocks:1.4.8")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.compilerArgs.apply {
            add("--enable-preview")
            add("-Xlint:-options")
            add("-parameters")
        }
    }

    jar {
        dependsOn(":beeswarm-constants:jar")
        dependsOn(":beeswarm-core-packet:jar")

//        val excludeDependencies = setOf("mongodb-driver", "mongo-java-driver", "bson")
//        from(configurations.runtimeClasspath.get()
//            .filterNot { excludeDependencies.contains(it.name) }
//            .map { if (it.isDirectory) it else zipTree(it) })

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )

//        exclude("META-INF/*.RSA", "META-INF/*.SF")
//        exclude("**/org/bson/**")
//        exclude("**/com/mongodb/**")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}