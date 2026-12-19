pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositories {
        maven { url = uri("file:///home/hatch/workspace/tools/local-maven") }
        google(); mavenCentral()
    }
}
rootProject.name = "YediRayShell"
include(":app")
