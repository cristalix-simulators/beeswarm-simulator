java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    implementation("dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT")
    compileOnly(rootProject.libs.jakarta.validation)
}
