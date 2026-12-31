import dev.matswuuu.bundler.BundleTask

plugins {
    alias(libs.plugins.advanced.bundler)
    id("dev.matswuuu.deployment")
}


deployment {
    artifact = tasks.named<BundleTask>("bundle").flatMap { it.outputJar }
    remotePath = "game-server/mods/Simulator-mod.jar"
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

bundle {
    modName = "BeeswarmSimulator"
    mainClass = "dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorMod"
    author = "matswuuu"
    asyncModLoad = true
    modVersion = version.toString()

    annotateSerializedNames = false

    obfuscate = false
    shrink = true
    optimizationPasses = 10

    keepEntryPoint = true
    keepSyntheticMembers = false
    repairBrokenMembers = true
    keepFieldNames = true
    keepParameterNames = false

    adaptClassStrings = true
    allowAccessModification = true
    overloadAggressively = true

    dontWarn = listOf(
        "dev.xdark.feder.**",
        "gg.cristalix.enginex.render.util.GLUtils",
        "jakarta.**"
    )
    dontNote = listOf("jakarta.**")

    keep {
        // Inlined into a caller, BeeMotion's code would lose strictfp, and with it the guarantee
        // that the client computes the same poses as the server.
        clazz("dev.matswuuu.simulator.beeswarm.swarm.BeeMotion", allowObfuscation = true)
    }
}

dependencies {
    implementation(project(":commons"))
    implementation(project(":mod-commons"))
    implementation(rootProject.libs.simulator.mod)
    implementation(rootProject.libs.simulator.pet.mod)
    implementation(rootProject.libs.simulator.aura.mod)
    implementation(rootProject.libs.particle.system)
}

tasks {
    named<BundleTask>("bundle") {
        platformJars.from(configurations.runtimeClasspath)
    }

    check {
        dependsOn("lambdaBootstrapCheck")
    }

    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn(":commons:jar")
        dependsOn("bundle")
        bundle.get()
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
