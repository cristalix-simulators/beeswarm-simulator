import dev.matswuuu.sprukkit.extension.SprukkitExtension
import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
import dev.matswuuu.sprukkit.task.UploadDependenciesTask
import dev.matswuuu.sprukkit.task.UploadJarTask

plugins {
    java
    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
}

fun getValue(key: String) : String {
    var value = System.getenv(key)
    if (value == null) value = project.findProperty(key) as String
    return value
}

tasks {
    generateI18n {
        localPath = File(rootProject.rootDir, "localization")
        constantClass = File(rootProject.rootDir, "/beeswarm-constants/src/main/java/dev/matswuuu/beeswarm/I18N.java")
    }
    stagingI18n {
        localPath = File(rootProject.rootDir, "localization")
        remotePath = "simulator/beeswarm/"
    }
}

allprojects {
    group = "dev.matswuuu.beeswarm"
    version = "3.0.0"

    apply {
        plugin("java")
        plugin("dev.matswuuu.sprukkit.sprukkit-management")
    }

    ext {
        val path = "/home/matswuuu/beeswarm"
        set("path", path)
        set("dev-path", "$path/dev")
        set("test-path", "$path/test")
        set("prod-path", "$path/prod")
        set("no-wipe-path", "$path/no-wipe")
    }

    remote {
        hosts = setOf(
            Remote("dev", "new2b2t.dedi.c7x.dev"),
            Remote("test", "new2b2t.dedi.c7x.dev"),
            Remote("prod", "new2b2t.dedi.c7x.dev"),
            Remote("no-wipe", "new2b2t.dedi.c7x.dev")
        )
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getValue("C7X_USERNAME")
                password = getValue("C7X_PASSWORD")
            }
        }
    }

    configurations.all {
        exclude(group = "org.mongodb", module = "mongodb-driver-reactivestreams")
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    tasks {
        compileJava {
            options.encoding = "UTF-8"
            options.compilerArgs.add("-Xlint:-options")
            options.compilerArgs.add("-Xlint:unchecked")
            options.compilerArgs.add("-Xlint:deprecation")
        }
    }

    afterEvaluate {
        tasks {
            withType(UploadJarTask::class.java).configureEach {
                remotePath = ext.get("${remoteName.get()}-outPath") as String
            }
            withType(UploadDependenciesTask::class.java).configureEach {
                remotePath = "${ext.get("${remoteName.get()}-path")}/${ext.get("project-path")}/libs"
                exclude = if (sprukkitManagement.type.get() == SprukkitExtension.Type.PLUGIN) {
                    setOf(
                        "log4j-slf4j2-impl", // Prefer logback
                        "snakeyaml", // Paper uses old version
                        "paper", // Avoid duplication
                    )
                } else {
                    setOf(
                        "log4j-slf4j2-impl", // Prefer logback
                    )
                }
            }
        }
    }
}
