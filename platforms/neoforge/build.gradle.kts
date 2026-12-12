plugins {
    id("antihealthindicator.platform")
}

// the mod names no class of the game, so it compiles against the loader alone and runs on every release Conduit does
dependencies {
    compileOnly(libs.conduit.api.neoforge)
    compileOnly(libs.neoforge.loader) { isTransitive = false }
    compileOnly(libs.neoforge.bus) { isTransitive = false }
    compileOnly(libs.neoforge.maven.artifact) { isTransitive = false }
    compileOnly(variantOf(libs.neoforge.mergetool) { classifier("api") }) { isTransitive = false }
    compileOnly(libs.log4j.api)
}
