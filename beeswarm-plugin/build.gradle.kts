plugins {
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.5"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("directory", "/home/matswuuu/beeswarm/plugins")
}

dependencies {
    implementation("dev.matswuuu.sprukkit:sprukkit:+")
    compileOnly("dev.matswuuu.sprukkit:sprukkit-boot-starter:+")

    implementation("ru.cristalix:wada:+")
    compileOnly("net.diamondden:diamondpaper:1.0.13")
    compileOnly("ru.cristalix.core:bukkit-api:1.3.5")

    implementation("org.jetbrains:annotations:24.0.0")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
        manifest {
            attributes["Manifest-Version"] = "1.0"
            attributes["Class-Path"] = "./libs/sprukkit-boot-starter-0.0.1-plain.jar"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName.set("${rootProject.name}-plugin-${version}.jar")
    }
}