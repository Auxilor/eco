plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:common"))
    paperweight.paperDevBundle("1.21.8-R0.1-SNAPSHOT")

    testRuntimeOnly("net.kyori:adventure-platform-bukkit:4.4.1")
}

// paper-api references Adventure 4 types that Adventure 5 removed.
listOf("testCompileClasspath", "testRuntimeClasspath").forEach { name ->
    configurations.named(name) {
        resolutionStrategy.eachDependency {
            if (requested.group == "net.kyori" &&
                requested.name.startsWith("adventure-") &&
                requested.version?.startsWith("5.") == true
            ) {
                useVersion("4.20.0")
                because("paper-api references Adventure 4 types that Adventure 5 removed")
            }
        }
    }
}

tasks {
    test {
        workingDir = layout.buildDirectory.dir("test-run").get().asFile
        doFirst { workingDir.mkdirs() }
    }

    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_8.common"
        )
    }
}
