plugins {
    id("antihealthindicator.platform")
}

// Minestom runs on Java 25 alone, and the library is compiled for 21 all the same
configurations.compileClasspath {
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
    }
}

// a library the server's own project depends on, beside Minestom and Conduit
dependencies {
    compileOnly(libs.conduit.api.minestom)
    compileOnly(libs.minestom)
    compileOnly(libs.slf4j.api)
}
