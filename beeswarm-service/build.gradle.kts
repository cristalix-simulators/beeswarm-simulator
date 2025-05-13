//import dev.matswuuu.sprukkit.extension.SprukkitExtension
//
//plugins {
//    alias(libs.plugins.spring.boot)
//    alias(libs.plugins.spring.dependency.management)
//}
//
//ext {
//    set("project-path", "/service")
//    set("dev-outPath", "${get("dev-path")}/${get("project-path")}")
//    set("test-outPath", "${get("test-path")}/${get("project-path")}")
//    set("prod-outPath", "${get("prod-path")}/${get("project-path")}")
//    set("no-wipe-outPath", "${get("no-wipe-path")}/${get("project-path")}")
//    set("fileName", "${rootProject.name}-service-${version}.jar")
//}
//
//sprukkitManagement {
//    type = SprukkitExtension.Type.SERVICE
//}
//
//dependencies {
//    implementation(project(":beeswarm-core-packet"))
//    implementation(libs.sprukkit.service)
//    compileOnly(libs.annotations)
//    compileOnly(libs.jgrapht)
//    compileOnly(libs.spring.kafka)
//    compileOnly(libs.loki)
//
//    compileOnly("io.netty:netty-all:4.2.0.Final")
//    compileOnly("it.unimi.dsi:fastutil:8.5.15")
//    compileOnly("com.google.guava:guava:33.4.8-jre")
//}
//
//tasks {
//    bootJar {
//        enabled = false
//    }
//
//    compileJava {
//        options.encoding = "UTF-8"
//        options.compilerArgs.add("--enable-preview")
//    }
//
//    jar {
//        dependsOn(":beeswarm-core-packet:jar")
//
//        from(configurations.getByName("runtimeClasspath").map {
//            if (it.isDirectory) it else zipTree(it)
//        })
//        manifest {
//            attributes["Manifest-Version"] = "1.0"
//            attributes["Class-Path"] = "./libs/microservice.jar"
//        }
//
//        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
//        archiveFileName = "${rootProject.name}-service-${version}.jar"
//    }
//}