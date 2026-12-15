plugins {
    id("com.gradleup.shadow") version "9.6.1"
    id("java-library")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24" apply false
}

group = "com.jacky8399"
version = "1.5.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
    // the version modules target newer Java versions than the plugin core (Java 8)
    disableAutoTargetJvm()
}

allprojects {
    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
        maven("https://maven.enginehub.org/repo/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.dmulloy2.net/repository/public/") {
            content { includeGroup("com.comphenix.protocol") }
        }
    }
}

subprojects {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> { disableAutoTargetJvm() }
        tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }
    }
}

// Paper 1.18 - 1.20.4 modules live in their own build (paperweight 1.x, Java 17), see spigot-mapped/settings.gradle.kts
val spigotMappedModules = listOf("v1_18_R1", "v1_18_R2", "v1_19_R1", "v1_19_R2", "v1_19_R3", "v1_20_R1", "v1_20_2_R1", "v1_20_3_R1")
val buildSpigotMapped = tasks.register<Exec>("buildSpigotMapped") {
    group = "build"
    description = "Builds the Spigot-mapped (1.18 - 1.20.4) modules"
    val java17 = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(17) }
    val subBuild = layout.projectDirectory.dir("spigot-mapped")
    workingDir = subBuild.asFile
    environment("JAVA_HOME", java17.get().metadata.installationPath.asFile.absolutePath)
    val windows = System.getProperty("os.name").lowercase().contains("windows")
    commandLine(if (windows) listOf("cmd", "/c", subBuild.file("gradlew.bat").asFile.absolutePath) else listOf(subBuild.file("gradlew").asFile.absolutePath))
    args("assemble", "--console=plain")
    inputs.files(fileTree(subBuild) { include("*/src/**", "*.kts", "*/*.kts") })
    inputs.files(fileTree("common/src"))
    outputs.files(spigotMappedModules.map { subBuild.file("$it/build/libs/$it-1.0.jar") })
}

dependencies {
    implementation(files(buildSpigotMapped))
    // compile the core against the oldest API so it can't use anything newer by accident
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
    implementation(project(":common"))
    implementation(project(":legacy"))
    implementation(project(":v1_20_5_R1"))
    implementation(project(":v1_21_1_R1"))
    implementation(project(":v1_21_3_R1"))
    implementation(project(":v1_21_4_R1"))
    implementation(project(":v1_21_5_R1"))
    implementation(project(":v1_21_8_R1"))
    implementation(project(":v1_21_10_R1"))
    implementation(project(":v1_21_11_R1"))
    implementation(project(":v26_1"))
    implementation(project(":v26_2"))
    implementation(project(":v26_3"))
    implementation(project(":v26_4"))

    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.4")
    implementation("org.bstats:bstats-bukkit:3.0.0")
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
        options.release.set(8)
    }

    jar {
        archiveClassifier.set("plain")
    }

    shadowJar {
        archiveClassifier.set("")
        // 1.20.5+ modules use Mojang names; tells Paper not to remap the jar
        manifest {
            attributes("paperweight-mappings-namespace" to "mojang")
        }
        relocate("org.bstats", "com.jacky8399.fakesnow.bstats")
    }
}
