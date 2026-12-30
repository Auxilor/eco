plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    paperweight.paperDevBundle("1.21.1-R0.1-SNAPSHOT")
}

// This dev bundle's remapper predates Java 25 class files, so it runs on Java 21.
paperweight {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
}

// Built like v1_21_3, from the common and v1_21_8 sources with v1_21_4's and v1_21_3's overrides
// on top, then this module's own copy of each file that differs again on 1.21.1. A file in a later
// layer replaces the same path in every earlier one.
val layers = listOf(
    project(":eco-nms:common").file("src/main/kotlin"),
    project(":eco-nms:v1_21_8").file("src/main/kotlin"),
    project(":eco-nms:v1_21_4").file("src/main/kotlin"),
    project(":eco-nms:v1_21_3").file("src/main/kotlin"),
    file("src/main/kotlin")
)
val layerPaths = layers.map { layer ->
    fileTree(layer).files.map { it.relativeTo(layer).invariantSeparatorsPath }.toSet()
}
val unused = setOf(
    // Thrown trident models need the 1.21.5+ move packets; ThrownTrident is a no-op here.
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/RenderedTrident.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/ThrownTridentRenderer.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/TridentPacketCodec.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/TridentPacketTransformer.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/display/CursorOriginals.kt"
)

sourceSets {
    main {
        kotlin {
            layers.dropLast(1).forEach { srcDir(it) }
            exclude {
                val path = it.relativePath.pathString
                val layer = layers.indexOfFirst { root -> it.file.startsWith(root) }
                path in unused || (layer >= 0 && layerPaths.drop(layer + 1).any { later -> path in later })
            }
        }
    }
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v1_21_8",
            "wiki.ecohub.internal.spigot.proxy.v1_21_1"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_1.common"
        )
    }
}
