plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:v26_2", configuration = "shadow"))
    paperweight.paperDevBundle("26.3.build.+")
}

kotlin {
    jvmToolchain(25)
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v26_2",
            "wiki.ecohub.internal.spigot.proxy.v26_3"
        )

        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/CommonsInitializer*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/DatapackCodec*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/DraftAwareLookup*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/ItemComponents*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/Hologram*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/hologram/HologramHandleV262*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/common/ai/entity/CatLieOnBedGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/common/ai/entity/TryFindWaterGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_2/common/packet/trident/TridentPacketCodec*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
