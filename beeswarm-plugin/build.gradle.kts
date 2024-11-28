plugins {
    id("org.springframework.boot") version "3.3.3"
    id("io.spring.dependency-management") version "1.1.6"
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

    implementation("dev.matswuuu.sprukkit:sprukkit:0.0.2")
    compileOnly("dev.matswuuu.sprukkit:sprukkit-boot-starter:0.0.2")
    compileOnly("net.diamondden:diamondpaper:1.0.13")

    implementation("ru.cristalix:wada:3.4.11")
    compileOnly("ru.cristalix.core:bukkit-api:1.4.14")

    compileOnly("org.jetbrains:annotations:24.0.0")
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

        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
        manifest {
            attributes["Manifest-Version"] = "1.0"
            attributes["Class-Path"] = "./libs/sprukkit-boot-starter-0.0.2-plain.jar"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}