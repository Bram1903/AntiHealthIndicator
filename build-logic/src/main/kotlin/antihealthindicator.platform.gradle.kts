plugins {
    id("antihealthindicator.java")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    implementation(project(":common"))
}

// a platform module's resources are its descriptors, which name the plugin's version and the Conduit it needs
tasks.processResources {
    val properties = mapOf(
        "version" to project.version.toString(),
        "conduit" to libs.findVersion("conduit").get().requiredVersion,
    )
    inputs.properties(properties)
    filesMatching("**") {
        expand(properties)
    }
}

// one jar for each platform, with common inside it and no library, since Conduit is a plugin of its own
tasks.jar {
    archiveFileName = "${rootProject.name}-${project.name}-${project.version}.jar"
    from(configurations.runtimeClasspath.map { jars -> jars.map(::zipTree) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
