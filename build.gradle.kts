plugins {
    java
    id("io.github.goooler.shadow") version "8.1.8"
}

group = "cn.xiuxius.mc"
version = "1.0.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
    maven("https://repo.purpurmc.org/snapshots")
}

dependencies {
    compileOnly("org.purpurmc.purpur:purpur-api:1.21.4-R0.1-SNAPSHOT")
    implementation("org.java-websocket:Java-WebSocket:1.5.7")
    implementation("com.google.code.gson:gson:2.11.0")
}

tasks.shadowJar {
    archiveClassifier.set("")
    relocate("org.java_websocket", "cn.xiuxius.mc.wsmessage.libs.websocket")
    relocate("com.google.gson", "cn.xiuxius.mc.wsmessage.libs.gson")
    minimize()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
