import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("io.papermc.paperweight.userdev")
}

group = "com.willfp"
version = rootProject.version

dependencies {
    implementation(project(":eco-core:core-nms:v26_3", configuration = "shadow"))
    paperweight.paperDevBundle("26.4.build.+")
}

tasks {
    shadowJar {
        relocate(
            "com.willfp.eco.internal.spigot.proxy.v26_3",
            "com.willfp.eco.internal.spigot.proxy.v26_4"
        )

        exclude("com/willfp/eco/internal/spigot/proxy/v26_3/DatapackCodec*.class")
        exclude("com/willfp/eco/internal/spigot/proxy/v26_3/common/ai/entity/RangedAttackGoalFactory*.class")
        exclude("com/willfp/eco/internal/spigot/proxy/v26_3/common/item/TooltipDisplays*.class")
        exclude("com/willfp/eco/internal/spigot/proxy/v26_3/common/packet/trident/TridentPacketCodec*.class")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    compileJava {
        options.release.set(25)
    }

    compileKotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
