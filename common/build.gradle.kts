plugins {
    id("antihealthindicator.java")
}

dependencies {
    compileOnly(libs.conduit.api)
    // the loggers the platforms hand a plugin, each brought by the platforms that use it
    compileOnly(libs.slf4j.api)
    compileOnly(libs.log4j.api)
    testImplementation(libs.conduit.api)
}
