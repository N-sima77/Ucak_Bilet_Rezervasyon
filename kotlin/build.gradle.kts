plugins {
    kotlin("jvm") version "2.1.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    // Alan katmanı hiçbir harici kütüphaneye bağlı değildir; yalnızca test için kotlin-test (JUnit 5).
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("ucak.MainKt")
    applicationDefaultJvmArgs = listOf("-Dfile.encoding=UTF-8")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("-Dfile.encoding=UTF-8")
}

// `./gradlew run` ile etkileşimli menüde klavye girdisi okunabilsin
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
