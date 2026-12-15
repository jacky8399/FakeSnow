plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v1_21_11_R1"

// paperweight needs a recent JDK, the bytecode targets the Java version of that Minecraft release
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
paperweight.javaLauncher = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(21) }
tasks.compileJava { options.release = 21 }

dependencies {
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
    implementation(project(":common"))
}
