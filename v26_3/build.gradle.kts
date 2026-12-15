plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v26_3"

dependencies {
    paperweight.paperDevBundle("26.3.build.273-stable")
    implementation(project(":common"))
}
