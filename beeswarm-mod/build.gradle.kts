plugins {
    id("gg.cristalix.bundler") version "6.0.6"
    id("sprukkit-mod-reflector") version "0.0.2"
}

apply {
    plugin("gg.cristalix.bundler")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/server/mods")
    set("test-outPath", "${get("test-path")}/server/mods")
    set("prod-outPath", "${get("prod-path")}/server/mods")
    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))
    implementation("dev.matswuuu.sprukkit:sprukkit-mod:0.0.2")

    implementation("ru.cristalix:enginex:4.6.1")
}

tasks {
    bundle {
        modName = "BeeSwarm"
        mainClass = "dev.matswuuu.beeswarm.mod.BeeSwarmMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    generateDependentClasses {
        reflector {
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
        options.encoding = "UTF-8"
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
