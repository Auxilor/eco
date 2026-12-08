pluginManagement {
    repositories {
        maven("https://repo.papermc.io/repository/maven-public/")
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "eco"

// Core
include(":eco-api")
include(":eco-core")
include(":eco-core:core-nms")
include(":eco-core:core-nms:common")
include(":eco-core:core-nms:v1_21_8")
include(":eco-core:core-nms:v1_21_10")
include(":eco-core:core-nms:v1_21_11")
include(":eco-core:core-nms:v26_1_2")
include(":eco-core:core-nms:v26_2")
include(":eco-core:core-nms:v26_3")
include(":eco-core:core-nms:v26_4")
include(":eco-core:core-plugin")
include(":eco-core:core-backend")
