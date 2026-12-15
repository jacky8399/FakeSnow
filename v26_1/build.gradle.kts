plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v26_1"

// paperweight needs a recent JDK, the bytecode targets the Java version of that Minecraft release
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
paperweight.javaLauncher = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(25) }
tasks.compileJava { options.release = 25 }

dependencies {
    paperweight.paperDevBundle("26.1.2.build.74-stable")
    implementation(project(":common"))
}
