plugins {
    id("antihealthindicator.platform")
}

// Velocity 4 runs on Java 25 alone, and the plugin is compiled for 21 all the same
configurations.compileClasspath {
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
    }
}

dependencies {
    compileOnly(libs.conduit.api.velocity)
    compileOnly(libs.velocity.api)
}
