import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

sprukkitManagement {
    type = ManagementExtension.Type.SERVICE
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/service")
    set("test-outPath", "${get("test-path")}/service")
    set("prod-outPath", "${get("prod-path")}/service")
    set("fileName", "${rootProject.name}-service-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-core-packet"))
    implementation(libs.sprukkit.service)


    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-configuration-processor")

    implementation("org.reflections:reflections:0.10.2")
    implementation("commons-io:commons-io:2.16.1")
    implementation("org.apache.commons:commons-lang3:3.16.0")
    implementation("io.netty:netty-all:4.1.115.Final")
    implementation("com.google.guava:guava:33.3.1-jre")
    implementation("it.unimi.dsi:fastutil:8.5.15")

    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.1")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-properties:2.18.1")
    implementation("com.fasterxml.jackson.module:jackson-module-parameter-names:2.18.1")
    implementation("com.fasterxml.jackson.module:jackson-modules-java8:2.18.1")
    implementation("com.fasterxml.jackson.module:jackson-module-paranamer:2.18.1")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jdk8:2.18.1")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.1")

    annotationProcessor(libs.lombok)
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
        dependsOn(":beeswarm-core-packet:jar")

        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
        manifest {
            attributes["Manifest-Version"] = "1.0"
            attributes["Class-Path"] = "./libs/microservice.jar"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-service-${version}.jar"
    }
}