plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:v26_3", configuration = "shadow"))
    paperweight.paperDevBundle("26.4.build.+")
}

kotlin {
    jvmToolchain(25)
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v26_3",
            "wiki.ecohub.internal.spigot.proxy.v26_4"
        )

        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/BlockDrops*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/DatapackCodec*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/common/ai/entity/RangedAttackGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/common/ai/entity/TemptGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/common/ai/entity/EnhancedTemptGoal*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/common/item/TooltipFlags*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_3/common/packet/trident/TridentPacketCodec*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
