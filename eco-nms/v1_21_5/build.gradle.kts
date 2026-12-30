plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:common"))
    implementation(project(":eco-nms:v1_21_8", configuration = "shadow"))
    paperweight.paperDevBundle("1.21.5-R0.1-SNAPSHOT")
}

// This dev bundle's remapper predates Java 25 class files, so it runs on Java 21.
paperweight {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v1_21_8",
            "wiki.ecohub.internal.spigot.proxy.v1_21_5"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_5.common"
        )

        // 1.21.5 has no waypoints, so this version has its own no-op handler.
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/WaypointHandler*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    checkNmsLinkage {
        // DatapackCodec's lookup overrides this interface method, which 1.21.5 doesn't have yet.
        // Nothing on 1.21.5 calls the override, so the reference inside it is never linked.
        ignored.add(
            "missing method net/minecraft/resources/RegistryOps\$RegistryInfoLookup#lookupForValueCopyViaBuilders " +
                "()Lnet/minecraft/core/HolderLookup\$Provider; " +
                "(referenced by wiki/ecohub/internal/spigot/proxy/v1_21_5/DraftAwareLookup)"
        )
    }
}
