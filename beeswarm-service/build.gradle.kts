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
            attributes["Class-Path"] = "./libs/sprukkit-service-0.0.2-plain.jar"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-service-${version}.jar"
    }
}