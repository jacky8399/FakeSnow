plugins {
    `java-library`
}

group = "com.jacky8399.fakesnow"

// Shared by every version module, so it has to load on the oldest supported server (1.16, Java 8)
java.toolchain.languageVersion = JavaLanguageVersion.of(17)
tasks.compileJava {
    options.release = 8
    options.encoding = "UTF-8"
}

dependencies {
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
    compileOnlyApi("com.comphenix.protocol:ProtocolLib:4.8.0")
    compileOnlyApi("org.jetbrains:annotations:23.0.0")
}
