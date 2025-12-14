plugins {
    kotlin("jvm") version "1.9.24"
    application
}

group = "com.encoding"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.github.albfernandez:juniversalchardet:2.4.0")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("com.encoding.MainKt")
}

tasks.test {
    useJUnitPlatform()
}

// Используем Gradle toolchain для автоматической загрузки Java 17
kotlin {
    jvmToolchain(17)
}
