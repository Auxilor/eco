plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    implementation(project(":eco-nms:v26_1_2", configuration = "shadow"))
    paperweight.paperDevBundle("26.2.build.+")
}

kotlin {
    jvmToolchain(25)
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.internal.spigot.proxy.v26_1_2",
            "wiki.ecohub.internal.spigot.proxy.v26_2"
        )

        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/common/recipes/RecipeManager*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/SNBTConverter*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/ItemComponents*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/ItemUse*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/PlayerHandler*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/Hologram*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/hologram/HologramHandleV2612*.class")
        exclude("wiki/ecohub/internal/spigot/proxy/v26_1_2/entity/EcoEntityController*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
