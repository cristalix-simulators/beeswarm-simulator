plugins {
    id("java")
}

group = "dev.matswuuu.beeswarm"
version = "0.0.1"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    implementation("com.google.code.gson:gson:2.11.0")
    implementation("commons-io:commons-io:2.16.1")
    implementation("commons-codec:commons-codec:1.17.1")
}
