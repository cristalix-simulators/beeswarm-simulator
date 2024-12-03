pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()

        maven {
            url = uri("https://repo.c7x.dev/repository/maven-releases/")
            credentials {
                username = System.getenv("CRI_REPO_USER")
                password = System.getenv("CRI_REPO_PASSWORD")
            }
        }
    }
}

rootProject.name = "beeswarm"
include("beeswarm-plugin")
include("beeswarm-mod")
include("beeswarm-service")
include("beeswarm-queue")

include("beeswarm-core-packet")
include("beeswarm-constants")

include("beeswarm-resourcepack-bundler")
include("storage-link-helper")
include("beeswarm-launcher")
