plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

group = "com.jacky8399.fakesnow.v26_2"

dependencies {
    paperweight.paperDevBundle("26.2.build.135-stable")
    implementation(project(":common"))
}
