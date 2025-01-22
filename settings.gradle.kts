pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()

        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = providers.gradleProperty("C7X_USERNAME").get()
                password = providers.gradleProperty("C7X_PASSWORD").get()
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
