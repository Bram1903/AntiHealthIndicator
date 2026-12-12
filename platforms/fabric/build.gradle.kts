plugins {
    id("antihealthindicator.platform")
}

// the mod names no class of the game, so it compiles against the loader alone and runs on every release Conduit does
dependencies {
    compileOnly(libs.conduit.api.fabric)
    compileOnly(libs.fabric.loader)
    compileOnly(libs.log4j.api)
}
