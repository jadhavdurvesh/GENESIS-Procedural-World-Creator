plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.genesis"
version = "0.1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

javafx {
    version = "21.0.2"
    modules = listOf("javafx.controls", "javafx.graphics")
}

val nativeLibPath: String = System.getenv("GENESIS_CORE_LIB")
    ?: file("../genesis-core/target/release").absolutePath

application {
    mainClass.set("com.genesis.App")
    applicationDefaultJvmArgs = listOf("-Djna.library.path=$nativeLibPath")
}

dependencies {
    implementation("net.java.dev.jna:jna:5.14.0")
    implementation("net.java.dev.jna:jna-platform:5.14.0")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("jna.library.path", nativeLibPath)
    systemProperty("java.library.path", nativeLibPath)
}

tasks.named<JavaExec>("run") {
    systemProperty("jna.library.path", nativeLibPath)
    systemProperty("java.library.path", nativeLibPath)
}
