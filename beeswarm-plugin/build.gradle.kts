import org.hidetake.groovy.ssh.core.RunHandler
import org.hidetake.groovy.ssh.session.SessionHandler

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("local-outPath", "${get("local-path")}/server/plugins")
    set("dev-outPath", "${get("dev-path")}/server/plugins")
    set("test-outPath", "${get("test-path")}/server/plugins")
    set("prod-outPath", "${get("prod-path")}/server/plugins")
    set("no-wipe-outPath", "${get("no-wipe-path")}/server/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(project(":beeswarm-core-packet"))
    implementation(libs.sprukkit)
    implementation(libs.sprukkit.queue.api)

    compileOnly(libs.jgrapht)
    compileOnly("org.springframework.kafka:spring-kafka")
    compileOnly("com.github.loki4j:loki-logback-appender:1.6.0")

    compileOnly(libs.wada)
//    implementation("ru.cristalix.core:bukkit-api:1.6.7")
    implementation("ru.cristalix.core:unsafe:1.4.9")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
    implementation("ru.cristalix.core:common:1.1.10")
    implementation("ru.cristalix.core:public:1.5.7")
    implementation("ru.cristalix.core:brigadier:1.4.9")

    compileOnly("ru.cristalix.core:unsafe:1.4.9")
    compileOnly("ru.cristalix.core:custom-blocks:1.4.8")
    compileOnly("ru.cristalix.core:common:1.1.10")
    compileOnly("ru.cristalix.core:public:1.5.7")
    compileOnly("ru.cristalix.core:brigadier:1.4.9")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.compilerArgs.add("--enable-preview")
        options.compilerArgs.add("-Xlint:-options")
    }

    jar {
        dependsOn(":beeswarm-constants:jar")
        dependsOn(":beeswarm-core-packet:jar")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }

    val exclude = setOf(
        "log4j-slf4j2-impl", // Prefer logback
        "snakeyaml", // Paper uses older version
        "paper", // Avoid duplication
    )

    (ext["hosts"] as Map<*, *>).keys.forEach {
        val remote = ext["${it}-remote"]
        register("load-libs-${it}") {
            doLast {
                val filteredFiles = (configurations.compileClasspath.get() - configurations.runtimeClasspath.get())
                    .filterNot { file ->
                        exclude.any { excludeFile ->
                            file.name.contains(excludeFile, ignoreCase = true)
                        }
                    }

                ssh.run(delegateClosureOf<RunHandler> {
                    session(remote, delegateClosureOf<SessionHandler> {
                        execute("rm -rf ${ext.get("$it-path")}/server/libs/*")
                        put(
                            hashMapOf(
                                "from" to filteredFiles,
                                "into" to "${ext.get("$it-path")}/server/libs/"
                            )
                        )
                    })
                })
            }
        }
    }
}