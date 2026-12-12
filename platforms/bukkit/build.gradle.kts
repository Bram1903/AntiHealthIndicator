plugins {
    id("antihealthindicator.platform")
}

dependencies {
    compileOnly(libs.conduit.api.paper)
    compileOnly(libs.paper.api)
}
