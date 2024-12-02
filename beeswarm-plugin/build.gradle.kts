import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    id("org.springframework.boot") version "3.3.3"
    id("io.spring.dependency-management") version "1.1.6"

    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.4"
}

sprukkitManagement {
    type = ManagementExtension.Type.PLUGIN
}

java {
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/server/plugins")
    set("test-outPath", "${get("test-path")}/server/plugins")
    set("prod-outPath", "${get("prod-path")}/server/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(project(":beeswarm-core-packet"))

    implementation("dev.matswuuu.sprukkit:sprukkit:0.0.4")
    implementation("ru.cristalix:wada:3.4.11")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
        options.compilerArgs.add("-Xlint:-options")
    }

    jar {
        dependsOn(":beeswarm-constants:jar")
        dependsOn(":beeswarm-core-packet:jar")

        configurations.compileOnly.get()


        from(
            configurations.getByName("runtimeClasspath")
                .map { if (it.isDirectory) it else zipTree(it) }
        )
        manifest {
            attributes["Manifest-Version"] = "1.0"
            attributes["Class-Path"] = configurations.compileClasspath.get().files
                    .joinToString("") { "./libs/${it.name} " }
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}