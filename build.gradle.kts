plugins {
    kotlin("jvm") version "2.2.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("com.google.code.gson:gson:2.10.1") // Проверьте актуальную версию
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}