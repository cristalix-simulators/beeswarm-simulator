import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.cristalix.bundler)
    id("sprukkit-mod-reflector") version "0.0.2"
    id("dev.matswuuu.mod.code-generator") version "0.0.1"
}

sprukkitManagement {
    type = ManagementExtension.Type.MOD
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-management")
    plugin("gg.cristalix.bundler")
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/server/mods")
    set("test-outPath", "${get("test-path")}/server/mods")
    set("prod-outPath", "${get("prod-path")}/server/mods")
    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation(libs.sprukkit.mod)
    implementation(libs.sprukkit.mod.addons)
    annotationProcessor(libs.lombok)
}

tasks {
    bundle {
        modName = "BeeSwarm"
        mainClass = "dev.matswuuu.beeswarm.mod.BeeSwarmMod"
        author = "matswuuu"
        asyncModLoad = true
//        obfuscate = true
        modVersion = version.toString()
    }

    generateDependentClasses {
        reflector {
            packageName = "beeswarm"
            beanClasses = setOf(
                "Bean",
                "BeanPostProcessor",
                "Manager",
                "EventListener",
                "MessageListener",
                "ByteBufReader",
                "ByteBufWriter",

                "OverlayBindManager"
            )
        }
    }

    compileJava {
        dependsOn("generateDependentClasses")
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(":beeswarm-constants:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
    }
}
