pluginManagement {
    includeBuild("buildlogic") 
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "java25"
include("client", "server", "lib")
