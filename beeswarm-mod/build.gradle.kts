//import com.google.gson.Gson
//import com.google.gson.GsonBuilder
//import com.google.gson.JsonArray
//import com.google.gson.JsonObject
//import org.apache.commons.io.FileUtils
//import org.apache.commons.io.IOUtils
//import java.io.FileOutputStream
//import java.nio.charset.StandardCharsets
//
//plugins {
//    alias(libs.plugins.cristalix.bundler)
//    id("io.freefair.lombok") version "8.12"
//    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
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
//apply {
//    plugin("io.freefair.lombok")
//    plugin("gg.cristalix.bundler")
//    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
//}
//
//project.ext {
//    set("local-outPath", "${get("local-path")}/server/mods")
//    set("dev-outPath", "${get("dev-path")}/server/mods")
//    set("test-outPath", "${get("test-path")}/server/mods")
//    set("prod-outPath", "${get("prod-path")}/server/mods")
//    set("no-wipe-outPath", "${get("no-wipe-path")}/server/mods")
//    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
//}
//
//dependencies {
//    implementation(project(":beeswarm-constants"))
//    implementation(libs.sprukkit.mod)
//    implementation(libs.sprukkit.mod.addons)
//
//    implementation("ru.cristalix:enginex:4.10.4")
//}
//
//
//val exclude = mutableSetOf(
//    "resources/textures/blocks",
//    "resources/textures/hiveslot",
//    "resources/model/lawnmower",
//    "resources/model/amulet",
//    "resources/model/spike",
//    "resources/model/item/tool/clippers/clippers.png",
//    "resources/model/item/tool/rake/rake.png",
//    "resources/model/item/tool/scissors/scissors.json",
//    "resources/model/item/tool/vacuum/vacuum.png"
//)
//
//fun generateResourcesConfig() {
//    val assetsDir = File(projectDir.parent, "resources")
//    if (!assetsDir.exists()) return
//
//    val files = FileUtils.listFiles(assetsDir, arrayOf("png", "ogg"), true)
//    val storagePath = "https://storage.c7x.dev/matswuuu/beeswarm/v$version"
//    val gson = GsonBuilder().setPrettyPrinting().create()
//    val outJson = JsonArray()
//
//    files.forEach { file ->
//        val isExcluded = exclude.any { pattern -> file.path.contains(pattern) }
//        if (isExcluded) return@forEach
//
//        val relativePath = file.toPath().toAbsolutePath().toString()
//            .substringAfterLast("resources")
//            .replace("\\", "/")
//
//        val clazz = when {
//            file.name.endsWith(".ogg") -> "dev.matswuuu.sprukkit.mod.data.resource.sound.SoundResource"
//            else -> "dev.matswuuu.sprukkit.mod.data.resource.texture.TextureResource"
//        }
//
//        val obj = JsonObject().apply {
//            addProperty("class", clazz)
//            addProperty("location", file.name.removeSuffix(".png").removeSuffix(".ogg"))
//            addProperty("url", "$storagePath$relativePath")
//        }
//
//        outJson.add(obj)
//    }
//
//    val outputFile = File(projectDir, "src/main/codegen/resources.json")
//    outputFile.parentFile.mkdirs()
//
//    FileOutputStream(outputFile).use { outputStream ->
//        IOUtils.write(gson.toJson(outJson), outputStream, StandardCharsets.UTF_8)
//    }
//}
//
//
//tasks {
//    bundle {
//        modName = "BeeSwarm"
//        mainClass = "dev.matswuuu.beeswarm.mod.BeeSwarmMod"
//        author = "matswuuu"
//        asyncModLoad = true
////        obfuscate = true
//        modVersion = version.toString()
//    }
//
//    build {
//        generateResourcesConfig()
//        bundle.get()
//    }
//
//    jar {
//        dependsOn(":beeswarm-constants:jar")
//
//        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
//        from(configurations.getByName("runtimeClasspath").map {
//            if (it.isDirectory) it else zipTree(it)
//        })
//    }
//
//    compileJava {
//        options.compilerArgs.add("-Xlint:unchecked")
//        options.compilerArgs.add("-Xlint:deprecation")
//    }
//}
