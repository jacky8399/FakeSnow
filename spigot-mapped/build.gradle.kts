plugins {
    id("io.papermc.paperweight.userdev") version "1.7.7" apply false
}

allprojects {
    group = "com.jacky8399"
    version = "1.0"

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.dmulloy2.net/repository/public/") {
            content { includeGroup("com.comphenix.protocol") }
        }
    }

    plugins.withId("java") {
        tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }
    }
}
