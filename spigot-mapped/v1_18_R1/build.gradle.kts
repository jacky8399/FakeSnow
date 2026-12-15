plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v1_18_R1"

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

dependencies {
    paperweight.paperDevBundle("1.18.1-R0.1-SNAPSHOT")
    implementation(project(":common"))
}

tasks.assemble {
    dependsOn(tasks.reobfJar)
}
