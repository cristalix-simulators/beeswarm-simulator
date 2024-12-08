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
}

subprojects {
    apply {
        plugin("java")
        plugin("org.hidetake.ssh")
        from("${project.rootDir}/subProjectsSsh.gradle")
    }
}