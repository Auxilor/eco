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
include(":eco-kernel")
include(":eco-plugin")
include(":eco-bom")
include(":eco-nms")
include(":eco-nms:common")
include(":eco-nms:v1_21_1")
include(":eco-nms:v1_21_3")
include(":eco-nms:v1_21_4")
include(":eco-nms:v1_21_5")
include(":eco-nms:v1_21_6")
include(":eco-nms:v1_21_7")
include(":eco-nms:v1_21_8")
include(":eco-nms:v1_21_10")
include(":eco-nms:v1_21_11")
include(":eco-nms:v26_1_2")
include(":eco-nms:v26_2")
include(":eco-nms:v26_3")
include(":eco-nms:v26_4")

// Modules
include(":eco-modules")
include(":eco-modules:effects-system")
include(":eco-modules:afk")
include(":eco-modules:anti-cheat")
include(":eco-modules:anti-grief")
include(":eco-modules:lookup-systems")
include(":eco-modules:shops")
include(":eco-modules:biomes")
include(":eco-modules:custom-models")
include(":eco-modules:discord")
include(":eco-modules:economy")
include(":eco-modules:progression")
include(":eco-modules:datapack")
include(":eco-modules:recipe")
include(":eco-modules:menus")
include(":eco-modules:leaderboards")
include(":eco-modules:particles")
