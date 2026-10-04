import java.io.File

plugins {
    alias(libs.plugins.cristalix.bundler)
}

ext {
    set("sourcePath", "${name}-bundle-${version}.jar")
    set("outputPath", "event-server/mods/Simulator-mod.jar")
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

bundle {
    modName = "BeeSwarm"
    mainClass = "dev.matswuuu.simulator.beeswarm.BeeSwarmMod"
    author = "matswuuu"
    asyncModLoad = true
    obfuscate = true
    optimizationPasses = 10
    modVersion = version.toString()
}

dependencies {
    implementation(project(":event-commons"))
    implementation("dev.matswuuu.simulator:mod-core:1.0.0-SNAPSHOT")
    implementation("dev.matswuuu.simulator:mod:1.0.0-SNAPSHOT")
}

tasks {
    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn(":commons:jar")
        dependsOn("bundle")
        bundle.get()
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}


afterEvaluate {
    tasks.named<gg.cristalix.bundler.BundlerTask>("bundle") {
        printusage(project.layout.buildDirectory.file("usage.txt").get().asFile)
        printmapping(project.layout.buildDirectory.file("mapping.txt").get().asFile)
        printconfiguration(project.layout.buildDirectory.file("proguard-configuration.txt").get().asFile)

        // The bundler adds the daemon JVM's jmods/ as ProGuard's platform library on Java 9+,
        // but it does so unconditionally: on a stripped JDK (no jmods/, as in the CI image) the
        // path is silently skipped and ProGuard ends up with no java.* classes at all, failing
        // with ~34k unresolved references. Fall back to the Java 8 toolchain's rt.jar, which is
        // the platform this mod actually targets.
        val jmods = File(System.getProperty("java.home"), "jmods")
        if (!jmods.isDirectory) {
            val jdk8 = project.javaToolchains.launcherFor {
                languageVersion = JavaLanguageVersion.of(8)
            }.get()
            val rtJar = File(jdk8.metadata.installationPath.asFile, "jre/lib/rt.jar")
            if (!rtJar.isFile) {
                throw GradleException("Java 8 rt.jar not found at $rtJar")
            }
            libraryjars(rtJar)
        }

        // enginex is compiled against Java 9+, where FloatBuffer/IntBuffer override flip(),
        // clear() and rewind() covariantly. Against the Java 8 rt.jar those overrides do not
        // exist (the methods live on Buffer), which ProGuard reports as unresolved library
        // class members. The references are valid at runtime, so silence just that class.
        dontwarn("gg.cristalix.enginex.render.util.GLUtils")

        // Remove validation annotations from commons classes bundled into the mod.
        // The client does not need jakarta classes, and annotation attributes are the only expected usages.
        dontwarn("jakarta.**")
        dontnote("jakarta.**")
        doFirst {
            keepattributes()
            keepattributes("!AnnotationDefault,!RuntimeVisibleAnnotations,!RuntimeInvisibleAnnotations,!RuntimeVisibleParameterAnnotations,!RuntimeInvisibleParameterAnnotations,*")
        }

        // Keep field names
        keepclassmembernames(
            """
            class ** {
                <fields>;
            }
            """.trimIndent()
        )

        // Keep all lambdas (Therefore all fields will be kept too)
        // Fixes "throw null"
        keepclassmembers("""
            class * {
                synthetic <methods>;
            }
        """.trimIndent())
        keepclasseswithmembers("""
            class * {
                synthetic <methods>;
            }
        """.trimIndent())
    }
}
