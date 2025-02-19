import org.hidetake.groovy.ssh.connection.AllowAnyHosts
import org.hidetake.groovy.ssh.core.Remote
import org.hidetake.groovy.ssh.core.RunHandler
import org.hidetake.groovy.ssh.session.SessionHandler

plugins {
    java
    alias(libs.plugins.ssh)
}

fun getValue(key: String) : String {
    var value = System.getenv(key)
    if (value == null) value = project.findProperty(key) as String
    return value
}

apply {
    from("${project.rootDir}/configsSsh.gradle")
}

allprojects {
    group = "dev.matswuuu.beeswarm"
    version = "0.0.3"

    apply {
        plugin("java")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getValue("C7X_USERNAME")
                password = getValue("C7X_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }
}

subprojects {
    ext {
        set("dev-path", "/home/matswuuu/beeswarm/dev")
        set("test-path", "/home/matswuuu/beeswarm/test")
        set("prod-path", "/home/matswuuu/beeswarm/prod")
    }

    apply {
        plugin(rootProject.libs.plugins.ssh.get().pluginId)
    }

    fun addRemote(name: String, host: String) {
        val remote = Remote(mapOf<String, Any>(
            "name" to name,
            "host" to host,
            "user" to getValue("SSH_USER"),
            "identity" to file(getValue("PRIVATE_KEY")),
            "passphrase" to getValue("SSH_PASSPHRASE"),
            "knownHosts" to AllowAnyHosts.instance
        ))

        ssh {
            remotes {
                add(remote)
            }
        }

        tasks {
            compileJava {
                options.encoding = "UTF-8"
                if (java.targetCompatibility >= JavaVersion.VERSION_21) {
                    options.compilerArgs.add("--enable-preview")
                }
            }

            register("upload-${name}") {
                dependsOn(build)
                doLast {
                    ssh.run(delegateClosureOf<RunHandler> {
                        session(remote, delegateClosureOf<SessionHandler> {
                            put(
                                hashMapOf(
                                "from" to jar.get().archiveFile.get().asFile,
                                "into" to ext.get("${name}-outPath/${project.name}.jar")
                            )
                            )
                        })
                    })
                }
            }
        }
    }

    addRemote("dev", "star.dedi.c7x.dev")
    addRemote("test", "star.dedi.c7x.dev")
    addRemote("prod", "new2b2t.dedi.c7x.dev")
}
