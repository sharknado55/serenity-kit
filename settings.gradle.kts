// Only for working on the kit alone. An app includes the folder `kit` as a module of its own build, see README.md.
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "serenity-kit"
include(":kit")
