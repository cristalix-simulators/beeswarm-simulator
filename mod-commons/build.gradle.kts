java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

// Client code shared by `mod` and `event-mod`. Both bundle `commons` and the simulator mod
// themselves, so they are only compiled against here.
dependencies {
    compileOnly(project(":commons"))
    compileOnly(rootProject.libs.simulator.mod)
}
