plugins {
    id("java-library")
}

group = "com.jacky8399.fakesnow"

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.135-stable")
    compileOnlyApi("net.dmulloy2:ProtocolLib:5.4.0")
    compileOnlyApi("org.jetbrains:annotations:23.0.0")
}
