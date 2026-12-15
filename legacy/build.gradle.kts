plugins {
    `java-library`
}

group = "com.jacky8399.fakesnow.legacy"

// 1.16.2 - 1.17.1, Paper 1.16 can still run on Java 8
java.toolchain.languageVersion = JavaLanguageVersion.of(17)
tasks.compileJava {
    options.release = 8
    options.encoding = "UTF-8"
}

dependencies {
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
    implementation(project(":common"))
}
