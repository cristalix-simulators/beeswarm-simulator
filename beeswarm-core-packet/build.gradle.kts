java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    implementation(project(":beeswarm-constants"))
    compileOnly("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    compileOnly("ru.cristalix.core:bukkit-api:1.10.1")
}

tasks {
    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-core-packet-${version}.jar"
    }
}