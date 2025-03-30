plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/queue-server/plugins")
    set("test-outPath", "${get("test-path")}/queue-server/plugins")
    set("prod-outPath", "${get("prod-path")}/queue-server/plugins")
    set("no-wipe-outPath", "${get("no-wipe-path")}/queue-server/plugins")
    set("fileName", "${rootProject.name}-queue-plugin-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(project(":beeswarm-core-packet"))
    implementation("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.7")
    implementation(libs.sprukkit.queue.server)

    implementation(libs.wada)
//    implementation("ru.cristalix.core:unsafe:1.4.9")
//    implementation("ru.cristalix.core:public:1.5.7")
//    implementation("ru.cristalix.core:custom-blocks:1.4.8")
//    implementation("ru.cristalix.core:common:1.1.10")
//    implementation("ru.cristalix.core:brigadier:1.4.9")

    implementation("com.github.loki4j:loki-logback-appender:1.6.0")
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