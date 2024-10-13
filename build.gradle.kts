plugins {
    java
    id("org.hidetake.ssh") version "2.11.2"
}

apply {
    from("${project.rootDir}/configsSsh.gradle")
}

allprojects {
    group = "dev.matswuuu.beeswarm"
    version = "0.0.1"
    project.ext {
        set("dev-path", "/home/matswuuu/beeswarm/dev")
        set("test-path", "/home/matswuuu/beeswarm/test")
    }
}

subprojects {
    apply {
        plugin("java")
        plugin("org.hidetake.ssh")
        from("${project.rootDir}/subProjectsSsh.gradle")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = project.findProperty("CRI_REPO_USER").toString()
                password = project.findProperty("CRI_REPO_PASSWORD").toString()
            }
        }
        maven {
            url = uri("https://gitlab.com/api/v4/groups/89873061/-/packages/maven")
            name = "GitLab"
            credentials {
                username = "Deploy-Token"
                password = project.findProperty("SPRUKKIT_GITLAB_DEPLOY_TOKEN").toString()
            }
            authentication {
                create("basic", BasicAuthentication::class)
            }
        }
    }

    dependencies {
        compileOnly("org.projectlombok:lombok:+")
        annotationProcessor("org.projectlombok:lombok:+")
    }
}