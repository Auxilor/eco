plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:common"))
    implementation(project(":eco-nms:v1_21_8", configuration = "shadow"))
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v1_21_8",
            "wiki.ecohub.internal.spigot.proxy.v1_21_11"
        )
        relocate(
            "wiki.ecohub.internal.spigot.proxy.common",
            "wiki.ecohub.internal.spigot.proxy.v1_21_11.common"
        )

        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/PlayerHandler*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/TPS*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/ItemComponents*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/ItemUse*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/CommonsInitializer*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/SNBTConverter*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/SpiderClimbing*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/EnchantmentRegistry*.class")

        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/Hologram*.class")
        // Superseded by this version's own handle, and no longer links here.
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/hologram/CommonHologramHandle*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/hologram/CommonHologramHandle*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/hologram/HologramServerEntity*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/hologram/HologramServerEntity*.class")

        // 1.21.11 moved the entity classes these goals use.
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/ai/entity/CatLieOnBedGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/ai/entity/CatSitOnBedGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/ai/entity/IllusionerBlindnessSpellGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/ai/entity/IllusionerMirrorSpellGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v1_21_8/common/ai/target/DefendVillageGoalFactory*.class")

        exclude("wiki/ecohub/internal/spigot/proxy/common/ai/entity/CatLieOnBedGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/ai/entity/CatSitOnBedGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/ai/entity/IllusionerBlindnessSpellGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/ai/entity/IllusionerMirrorSpellGoalFactory*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/common/ai/target/DefendVillageGoalFactory*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
