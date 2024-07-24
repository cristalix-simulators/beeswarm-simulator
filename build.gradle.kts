import org.hidetake.groovy.ssh.connection.AllowAnyHosts
import org.hidetake.groovy.ssh.core.Remote
import org.hidetake.groovy.ssh.core.RunHandler
import org.hidetake.groovy.ssh.session.SessionHandler

plugins {
    java
    id("org.hidetake.ssh") version "2.10.1"
}

allprojects {
    group = "dev.matswuuu.beeswarm"
    version = "0.0.1"
}

subprojects {
    apply {
        plugin("java")
        plugin("org.hidetake.ssh")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = System.getenv("CRI_REPO_USER")
                password = System.getenv("CRI_REPO_PASSWORD")
            }
        }
        maven {
            url = uri("https://gitlab.com/api/v4/groups/89873061/-/packages/maven")
            name = "GitLab"
            credentials {
                username = "Deploy-Token"
                password = System.getenv("SPRUKKIT_GITLAB_DEPLOY_TOKEN")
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

    afterEvaluate {
        tasks.getByName("upload").dependsOn(tasks.build)
    }

    tasks {
        val upload by registering {
            dependsOn(build)

            val remote = Remote(
                mapOf<String, Any>(
                    "host" to "mokou.dedi.c7x.dev",
                    "knownHosts" to AllowAnyHosts.instance,
                    "user" to System.getenv("SSH_USER"),
                    "passphrase" to System.getenv("SSH_PASSPHRASE"),
                    "identity" to File(System.getenv("PRIVATE_KEY"))
                )
            )

            val closure = delegateClosureOf<SessionHandler> {
                put(
                    hashMapOf(
                        "from" to
                                if (project.ext.has("jar")) project.ext.get("jar")
                                else "${buildDir}\\libs\\${jar.get().archiveFileName.get()}",
                        "into" to project.ext.get("into")
                    )
                )
            }

            doLast {
                ssh.run(delegateClosureOf<RunHandler> {
                    session(remote, closure)
                })
            }
        }
    }
}