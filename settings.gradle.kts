pluginManagement {
    fun getValue(key: String): String {
        return providers.gradleProperty(key)
            .map { it.split(",") }.get()
            .firstNotNullOfOrNull { alias ->
                // `settings.extra[alias]` THROWS MissingPropertyException when the property is
                // absent, so it cannot sit on the right of an elvis. has() first, or the operator
                // is told to look up a variable named "keys" — which is what the shadowed lambda
                // parameter below used to produce.
                System.getenv(alias)
                    ?: if (settings.extra.has(alias)) settings.extra[alias] as? String else null
            } ?: throw IllegalArgumentException(
                "Value not found for keys: ${key}. Set it as an environment variable or a " +
                    "gradle property; the alias list is read from gradle.properties."
            )
    }

    repositories {
        mavenLocal()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "beeswarm-simulator"
listOf("plugin", "mod", "mod-commons", "commons")
    .filter { file(it).isDirectory }
    .forEach { include(it) }

include("event-mod")
include("event-plugin")
include("event-commons")