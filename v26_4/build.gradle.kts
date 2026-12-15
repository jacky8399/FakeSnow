plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v26_4"

dependencies {
    paperweight.paperDevBundle("26.4.build.70-alpha")
    implementation(project(":common"))
}
