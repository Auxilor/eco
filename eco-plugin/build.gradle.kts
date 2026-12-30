import wiki.ecohub.gradle.BuiltModulesTask
import wiki.ecohub.gradle.EcoRelocations
import wiki.ecohub.gradle.JarLinkageCheckTask
import wiki.ecohub.gradle.VerifiedModulesTask
import wiki.ecohub.gradle.stripDocMetadata

plugins {
    `maven-publish`
}

val minecraftApiVersion: String by project

// The module projects are read for their shadowJar tasks, so they must be configured first.
val moduleProjects = rootProject.project(":eco-modules").subprojects
moduleProjects.forEach { evaluationDependsOn(it.path) }

// Keep the jar named eco-<version>-all.jar
base {
    archivesName.set(rootProject.name)
}

repositories {
    maven("https://ecohub.wiki/maven/api/")

    // Purpur
    maven("https://repo.purpurmc.org/snapshots")

    // PlaceholderAPI
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")

    // Spigot API, Bungee API
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    implementation(project(path = ":eco-kernel", configuration = "shadow"))

    implementation(project(path = ":eco-nms:v1_21_1", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_3", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_4", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_5", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_6", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_7", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_8", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_10", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v1_21_11", configuration = "reobf"))
    implementation(project(path = ":eco-nms:v26_1_2", configuration = "shadow"))
    implementation(project(path = ":eco-nms:v26_2", configuration = "shadow"))
    implementation(project(path = ":eco-nms:v26_3", configuration = "shadow"))
    implementation(project(path = ":eco-nms:v26_4", configuration = "shadow"))

    compileOnly("org.purpurmc.purpur:purpur-api:$minecraftApiVersion")
    compileOnly("net.kyori:adventure-platform-bukkit:4.4.1")
    compileOnly("me.clip:placeholderapi:2.11.7")

    // Bundled
    implementation("org.bstats:bstats-bukkit:3.2.1")

    // The default calendar tests parse the bundled yaml, which the server provides at runtime
    testImplementation("org.yaml:snakeyaml:2.5")
}

java {
    withSourcesJar()
}

tasks {
    // Vendored plugin jars bundle their own copies of libraries eco ships (EdPrison has an old bStats,
    // Terra has Caffeine), so what ships has to win, or eco compiles against members that don't exist
    // at runtime. The stdlib's old JetBrains annotations are left out: they ship no classes eco needs,
    // and ahead of the newer ones they change how Kotlin reads the nullability of Java APIs.
    compileKotlin {
        libraries.setFrom(
            configurations.runtimeClasspath.map { shipped -> shipped.filter { !it.name.startsWith("annotations-") } },
            configurations.compileClasspath
        )
    }

    processResources {
        filesMatching(listOf("**plugin.yml", "**eco.yml")) {
            expand("projectVersion" to project.version)
        }
    }

    val moduleJars = moduleProjects.map { module ->
        module.tasks.named<Jar>("shadowJar").flatMap { it.archiveFile }
    }

    val writeBuiltModules by registering(BuiltModulesTask::class) {
        group = "eco modules"
        description = "Writes the SHA-256 of every eco module, for eco to trust the modules it was built with."

        modules.from(moduleJars)
        output.set(layout.buildDirectory.file("built-modules/built-modules.txt"))
    }

    shadowJar {
        from(writeBuiltModules)

        exclude("META-INF/**")
        // Comes in with the stdlib's JetBrains annotations, and nothing references it.
        exclude("org/intellij/**")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE

        // Shared with the modules, which must relocate the same way.
        EcoRelocations.packages.forEach { (from, to) ->
            relocate(from, to) {
                EcoRelocations.excludes[from].orEmpty().forEach(::exclude)
            }
        }

        // Adventure is not relocated, because it's a pain and doesn't *seem* to cause loader
        // constraint violations.

        stripDocMetadata(files())
    }

    val checkJarLinkage by registering(JarLinkageCheckTask::class) {
        group = "verification"
        description = "Verifies every reference to eco's own or relocated classes resolves within the plugin jar."

        jar.set(shadowJar.flatMap { it.archiveFile })
        report.set(layout.buildDirectory.file("reports/jar-linkage.txt"))
    }

    check {
        dependsOn(checkJarLinkage)
    }

    register<VerifiedModulesTask>("updateVerifiedModules") {
        group = "eco modules"
        description = "Builds every eco module and adds any new jar SHA-256 to the verified modules on EcoHub."

        modules.from(moduleJars)
        apiKey.set(providers.gradleProperty("ecohubModulesKey"))

        // Don't trust jars that are about to be refused for a missed version bump.
        mustRunAfter(":eco-modules:checkModuleVersions")
    }

    // Other eco versions refuse a module whose hash is not on EcoHub, so publishing sends the hashes too.
    matching { it.name.startsWith("publish") }.configureEach {
        dependsOn("updateVerifiedModules")
    }

    // Local dev builds leave the hashes alone unless asked, with -Peco.verifiedModules.build=true.
    if (providers.gradleProperty("eco.verifiedModules.build").map { it.toBoolean() }.getOrElse(false)) {
        build {
            dependsOn("updateVerifiedModules")
        }
    }

    register("publishToEcoHub") {
        dependsOn(
            // Plugin
            "publishPrivatePublicationToEcoHubRepository",
            // eco-kernel
            ":eco-kernel:publishShadowPublicationToEcoHubApiRepository",
            // eco-bom
            ":eco-bom:publishBomPublicationToEcoHubApiRepository",
        )
        // Modules, plain and shaded
        dependsOn(moduleProjects.flatMap { module ->
            listOf("Api", "Module").map { "${module.path}:publish${it}PublicationToEcoHubApiRepository" }
        })
    }
}

publishing {
    publications {
        // releases: only the shaded 'all' jar
        create<MavenPublication>("private") {
            // Not "eco", which is the API jar: EcoHub allows a version in only one of api/ and releases/.
            artifactId = "eco-plugin"
            artifact(tasks.named("shadowJar"))
        }
    }

    repositories {
        maven {
            name = "EcoHub"
            // Uploads take no folder: RELEASE on the end of the username puts them in releases/.
            url = uri("https://ecohub.wiki/maven/")
            credentials {
                username = (findProperty("ecohubUsername") as String?)?.let { "${it}RELEASE" }
                password = findProperty("ecohubKey") as String?
            }
        }
    }
}
