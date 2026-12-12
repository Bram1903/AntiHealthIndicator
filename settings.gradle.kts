pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenLocal {
            content { includeGroup("com.deathmotion.conduit") }
        }
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.spongepowered.org/repository/maven-public/") {
            content { includeGroup("org.spongepowered") }
        }
        maven("https://maven.fabricmc.net/") {
            content { includeGroup("net.fabricmc") }
        }
        maven("https://maven.neoforged.net/releases/") {
            content {
                includeGroup("net.neoforged")
                includeGroup("net.neoforged.fancymodloader")
            }
        }
    }
}

rootProject.name = "AntiHealthIndicator"

include(":common")
include(
    ":platforms:bukkit",
    ":platforms:velocity",
    ":platforms:bungeecord",
    ":platforms:sponge",
    ":platforms:fabric",
    ":platforms:neoforge",
    ":platforms:minestom",
)
