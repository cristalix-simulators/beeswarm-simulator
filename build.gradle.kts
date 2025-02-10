plugins {
    java
    alias(libs.plugins.sprukkit.management)
    alias(libs.plugins.ssh)
}

apply {
    from("${project.rootDir}/configsSsh.gradle")
}

allprojects {
    group = "dev.matswuuu.beeswarm"
    version = "0.0.3"
    project.ext {
        set("dev-path", "/home/matswuuu/beeswarm/dev")
        set("test-path", "/home/matswuuu/beeswarm/test")
        set("prod-path", "/home/matswuuu/beeswarm/prod")
    }

    apply {
        plugin("java")
        plugin("dev.matswuuu.sprukkit.sprukkit-management")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = System.getenv("C7X_USERNAME")
                password = System.getenv("C7X_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }
}

subprojects {
    apply {
        plugin("java")
        plugin("org.hidetake.ssh")
        from("${project.rootDir}/subProjectsSsh.gradle")
    }
}