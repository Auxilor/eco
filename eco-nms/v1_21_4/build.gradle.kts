plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")
}

// This dev bundle's remapper predates Java 25 class files, so it runs on Java 21.
paperweight {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
}

// The v1_21_8 jar can't be shaded here, because 1.21.5 changed too much of the API it links
// against. Its sources, and common's, are compiled against 1.21.4 instead, with this module's
// own copy of each file that differs.
val upstreamSources = listOf(
    project(":eco-nms:common").file("src/main/kotlin"),
    project(":eco-nms:v1_21_8").file("src/main/kotlin")
)
val ownSources = file("src/main/kotlin")
val overridden = fileTree(ownSources).files.map { it.relativeTo(ownSources).invariantSeparatorsPath }.toSet()
val unused = setOf(
    // Thrown trident models need the 1.21.5+ move packets; ThrownTrident is a no-op here.
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/RenderedTrident.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/ThrownTridentRenderer.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/TridentPacketCodec.kt",
    "wiki/ecohub/internal/spigot/proxy/common/packet/trident/TridentPacketTransformer.kt",
    // 1.21.4 click packets carry the whole item, so displayed cursor items need no original.
    "wiki/ecohub/internal/spigot/proxy/common/packet/display/CursorOriginals.kt"
)

sourceSets {
    main {
        kotlin {
            upstreamSources.forEach { srcDir(it) }
            exclude {
                val path = it.relativePath.pathString
                path in unused || (path in overridden && !it.file.startsWith(ownSources))
            }
        }
    }
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v1_21_8",
            "wiki.ecohub.internal.spigot.proxy.v1_21_4"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_4.common"
        )
    }
}
