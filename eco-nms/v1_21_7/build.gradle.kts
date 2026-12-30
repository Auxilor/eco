plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:common"))
    implementation(project(":eco-nms:v1_21_8", configuration = "shadow"))
    paperweight.paperDevBundle("1.21.7-R0.1-SNAPSHOT")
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
            "wiki.ecohub.internal.spigot.proxy.v1_21_7"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_7.common"
        )

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
