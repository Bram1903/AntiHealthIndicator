plugins {
    id("antihealthindicator.platform")
}

dependencies {
    compileOnly(libs.conduit.api.bungeecord)
    compileOnly(libs.bungeecord.api)
}
