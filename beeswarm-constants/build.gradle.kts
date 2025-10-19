java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    compileOnly("com.google.code.gson:gson:2.11.0")
}

tasks {
    compileJava {
        options.compilerArgs.apply {
            add("-parameters")
        }
    }

    jar {
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-constants-${version}.jar"
    }
}