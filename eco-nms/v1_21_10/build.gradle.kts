plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:common"))
    implementation(project(":eco-nms:v1_21_8", configuration = "shadow"))
    paperweight.paperDevBundle("1.21.10-R0.1-SNAPSHOT")
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v1_21_8",
            "wiki.ecohub.internal.spigot.proxy.v1_21_10"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_10.common"
        )

        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/TPS*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/ItemComponents*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/Hologram*.class")
        // Superseded by this version's own handle, and no longer links here.
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/hologram/CommonHologramHandle*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/hologram/CommonHologramHandle*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/hologram/HologramServerEntity*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/hologram/HologramServerEntity*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
