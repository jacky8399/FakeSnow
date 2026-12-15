pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

rootProject.name = "FakeSnow"
include("common")
include("legacy")
include("v1_20_5_R1")
include("v1_21_1_R1")
include("v1_21_3_R1")
include("v1_21_4_R1")
include("v1_21_5_R1")
include("v1_21_8_R1")
include("v1_21_10_R1")
include("v1_21_11_R1")
include("v26_1")
include("v26_2")
include("v26_3")
include("v26_4")
