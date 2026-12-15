// Separate build for the Paper 1.18 - 1.20.4 modules.
// These servers use Spigot mappings and their dev bundles only work with paperweight 1.x on Java 17,
// so they can't live in the main (paperweight 2.x) build. The main build runs this one automatically.
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

rootProject.name = "FakeSnow-spigot-mapped"

include("common")
project(":common").projectDir = file("../common")

listOf("v1_18_R1", "v1_18_R2", "v1_19_R1", "v1_19_R2", "v1_19_R3", "v1_20_R1", "v1_20_2_R1", "v1_20_3_R1")
    .forEach { include(it) }
