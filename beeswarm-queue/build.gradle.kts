import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

sprukkitManagement {
    type = ManagementExtension.Type.PLUGIN
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/queue-server/plugins")
    set("test-outPath", "${get("test-path")}/queue-server/plugins")
    set("prod-outPath", "${get("prod-path")}/queue-server/plugins")
    set("fileName", "${rootProject.name}-queue-plugin-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(project(":beeswarm-core-packet"))
    implementation(libs.sprukkit)


    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb-reactive")

    implementation("org.reflections:reflections:0.10.2")
    implementation("commons-io:commons-io:2.16.1")
    implementation("org.apache.commons:commons-lang3:3.16.0")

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
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}