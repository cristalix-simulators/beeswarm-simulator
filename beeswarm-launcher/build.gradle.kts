java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("dev-outPath", "${get("dev-path")}")
    set("test-outPath", "${get("test-path")}")
    set("prod-outPath", "${get("prod-path")}")
    set("fileName", "${rootProject.name}-launcher-${version}.jar")
}

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")

    implementation("org.slf4j:slf4j-simple:2.1.0-alpha1")
    implementation("org.slf4j:log4j-over-slf4j:2.1.0-alpha1")

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
        manifest {
            attributes["Manifest-Version"] = "1.0"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}