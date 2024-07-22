plugins {
    id("gg.cristalix.bundler") version "6.0.0"
}

apply {
    plugin("gg.cristalix.bundler")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

project.ext {
    set("directory", "/home/matswuuu/beeswarm/mods")
}

dependencies {
    implementation("dev.matswuuu.sprukkit:sprukkit-mod:+")
    implementation("ru.cristalix:enginex:4.0.0-beta.11")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName.set("${rootProject.name}-mod-${version}.jar")
    }
}
