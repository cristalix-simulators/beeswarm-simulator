plugins {
    id("gg.cristalix.bundler") version "6.0.4"
}

apply {
    plugin("gg.cristalix.bundler")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

project.ext {
    set("into", "/home/matswuuu/beeswarm/server/mods")
    set("jar", "${buildDir}\\libs\\${rootProject.name}-mod-bundle-${version}.jar")
}

dependencies {
    implementation(project(":beeswarm-constants"))

    implementation("dev.matswuuu.sprukkit:sprukkit-mod:+")
    implementation("ru.cristalix:enginex:4.1.0-beta.1")
}

tasks {
    bundle {
        modName = "BeeSwarm"
        mainClass = "dev.matswuuu.beeswarm.BeeSwarmMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    compileJava {
        options.encoding = "UTF-8"
    }

    build {
        bundle.get()
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
