import wiki.ecohub.gradle.NmsLinkageCheckTask

plugins {
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21" apply false
}

subprojects {
    dependencies {
        "compileOnly"(project(":eco-kernel"))
        // libraries.minecraft.net machine broke
        "compileOnly"("com.github.Mojang:brigadier:1.0.18")
    }

    pluginManager.withPlugin("io.papermc.paperweight.userdev") {
        dependencies {
            // Keep reobf tooling consistent across all NMS modules.
            "pluginRemapper"("net.fabricmc:tiny-remapper:0.13.1")
        }

        // NMS modules are compiled once and relocated into jars for newer versions, so a member
        // that Mojang or Paper removed or made less visible only blows up at runtime. Catch it at
        // build time.
        val checkNmsLinkage = tasks.register<NmsLinkageCheckTask>("checkNmsLinkage") {
            group = "verification"
            description = "Verifies every platform member used by the shaded jar exists on this version."

            jar.set(tasks.named<Jar>("shadowJar").flatMap { it.archiveFile })
            classpath.from(configurations.named("compileClasspath"))
            report.set(layout.buildDirectory.file("reports/nms-linkage.txt"))
        }

        tasks.named("check") {
            dependsOn(checkNmsLinkage)
        }
    }
}
