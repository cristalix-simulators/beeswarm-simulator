java {
//    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

dependencies {
    compileOnly("dev.matswuuu.sprukkit:sprukkit-service:0.0.1")
    compileOnly("org.jetbrains:annotations:24.0.0")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
        options.compilerArgs.add("-Xlint:-options")
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-core-packet-${version}.jar"
    }
}