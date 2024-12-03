import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

sprukkitManagement {
    type = ManagementExtension.Type.PLUGIN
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
    implementation(libs.sprukkit)
    implementation(libs.wada)


    implementation("commons-logging:commons-logging:1.2")
    implementation("org.apache.logging.log4j:log4j-core:2.24.2")
    implementation("org.apache.logging.log4j:log4j-1.2-api:2.11.0")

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