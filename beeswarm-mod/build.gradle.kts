//import dev.matswuuu.sprukkit.extension.SprukkitExtension
//
//plugins {
//    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
//    id("io.freefair.lombok") version "8.12"
//    alias(libs.plugins.cristalix.bundler)
//}
//
//java {
//    targetCompatibility = JavaVersion.VERSION_1_8
//    sourceCompatibility = JavaVersion.VERSION_1_8
//    toolchain {
//        languageVersion = JavaLanguageVersion.of(8)
//    }
//}
//
//sprukkitManagement {
//    type = SprukkitExtension.Type.MOD
//}
//
//apply {
//    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
//    plugin("io.freefair.lombok")
//    plugin("gg.cristalix.bundler")
//}
//
//ext {
//    set("project-path", "/server")
//    set("dev-outPath", "${get("dev-path")}/${get("project-path")}/mods")
//    set("test-outPath", "${get("test-path")}/${get("project-path")}/mods")
//    set("prod-outPath", "${get("prod-path")}/${get("project-path")}/mods")
//    set("no-wipe-outPath", "${get("no-wipe-path")}/${get("project-path")}/mods")
//    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
//}
//
//dependencies {
//    implementation(project(":beeswarm-constants"))
//    implementation(libs.sprukkit.mod)
//    implementation(libs.sprukkit.mod.addons)
//
//    implementation("ru.cristalix:enginex:4.12.3")
//}
//
//tasks {
//    bundle {
//        modName = "BeeSwarm"
//        mainClass = "dev.matswuuu.beeswarm.mod.BeeSwarmMod"
//        author = "matswuuu"
//        asyncModLoad = true
//        modVersion = version.toString()
//    }
//
//    generateResourcesConfig {
//        storageUrl = "https://storage.c7x.dev/matswuuu/beeswarm/v$version/"
//        assetsDir = File(projectDir.parent, "resources")
//        exclude = setOf(
//            "resources/textures/blocks",
//            "resources/textures/hiveslot",
//            "resources/model/lawnmower",
//            "resources/model/amulet",
//            "resources/model/spike",
//            "resources/model/item/tool/clippers/clippers.png",
//            "resources/model/item/tool/rake/rake.png",
//            "resources/model/item/tool/scissors/scissors.json",
//            "resources/model/item/tool/vacuum/vacuum.png"
//        )
//    }
//
//    build {
//        dependsOn(jar)
//        bundle.get()
//    }
//
//    jar {
//        dependsOn(generateResourcesConfig)
//        dependsOn(":beeswarm-constants:jar")
//
//        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
//        from(configurations.runtimeClasspath.get().map {
//            if (it.isDirectory) it else zipTree(it)
//        })
//    }
//
//    compileJava {
//        options.compilerArgs.add("-Xlint:unchecked")
//        options.compilerArgs.add("-Xlint:deprecation")
//    }
//}
