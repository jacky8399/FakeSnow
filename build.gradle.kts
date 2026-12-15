

plugins {
    id("com.gradleup.shadow") version "9.6.1"
    id("java-library")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24" apply false

}

group = "com.jacky8399"
version = "1.4.2-26.4"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

allprojects {
    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
        maven("https://maven.enginehub.org/repo/")
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    implementation(project(":common"))

//    implementation(project(":v1_21_5_R1", configuration = "reobf"))
    implementation(project(":v26_2"))
    implementation(project(":v26_3"))
    implementation(project(":v26_4"))

    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.19")
    implementation("org.bstats:bstats-bukkit:3.0.0")
    compileOnly("net.dmulloy2:ProtocolLib:5.4.0")
}


tasks {
    assemble {
        dependsOn(shadowJar)
    }

    processResources {
        val props = mapOf("version" to version.toString())
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    shadowJar {
        archiveClassifier.set("")

        relocate("org.bstats", "com.jacky8399.fakesnow.bstats")
    }
}



