java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    implementation(rootProject.libs.simulator.commons)
    compileOnly(rootProject.libs.jakarta.validation)
    compileOnly(rootProject.libs.gson)
}
