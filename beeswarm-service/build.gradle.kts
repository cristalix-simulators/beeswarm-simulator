plugins {
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.5"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("into", "/home/matswuuu/beeswarm/service")
}

dependencies {
    implementation(project(":beeswarm-core-packet"))

    compileOnly("dev.matswuuu.sprukkit:sprukkit-service:0.0.1")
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

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-service-${version}.jar"
    }
}