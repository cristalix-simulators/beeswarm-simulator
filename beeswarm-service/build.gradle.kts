import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

ext {
    set("project-path", "/service")
    set("dev-outPath", "${get("dev-path")}/${get("project-path")}")
    set("test-outPath", "${get("test-path")}/${get("project-path")}")
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}")
    set("no-wipe-outPath", "${get("no-wipe-path")}/${get("project-path")}")
    set("fileName", "${rootProject.name}-service-${version}.jar")
}

sprukkitManagement {
    type = SprukkitExtension.Type.SERVICE
}

dependencies {
    implementation(rootProject.libs.log4j.core)
    implementation(rootProject.libs.log4j.api)
    implementation(rootProject.libs.log4j.slf4j2.impl)
    implementation(rootProject.libs.log4j.jul)
    implementation(rootProject.libs.slf4j.api)

    implementation(project(":beeswarm-core-packet"))
    implementation("ru.cristalix.core:microservice:1.11.19")
    compileOnly(libs.annotations)

//    compileOnly("io.netty:netty-all:4.2.0.Final")
//    compileOnly("it.unimi.dsi:fastutil:8.5.15")
//    compileOnly("com.google.guava:guava:33.4.8-jre")
    implementation("net.dv8tion:JDA:5.6.1")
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

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-service-${version}.jar"

        exclude("META-INF/*.SF", "META-INF/*.DSA","META-INF/*.RSA")
        from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })

        manifest {
            attributes["Manifest-Class"] = "dev.matswuuu.beeswarm.service.BeeSwarmApplication"
        }
    }
}