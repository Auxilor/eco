import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import wiki.ecohub.gradle.EcoRelocations
import wiki.ecohub.gradle.ModuleVersionCheckTask
import wiki.ecohub.gradle.moduleBuildVersion
import wiki.ecohub.gradle.skipIfPublished
import wiki.ecohub.gradle.stripDocMetadata

/**
 * The Minecraft API version modules compile against, from the `minecraftApiVersion` Gradle property.
 */
val minecraftApiVersion: String by project

// Reads the published jars, so it isn't part of build. CI runs it on PRs, and publishing depends on it.
val checkModuleVersions by tasks.registering(ModuleVersionCheckTask::class) {
    group = "verification"
    description = "Verifies no module's shaded jar has changed without a new moduleVersion."

    url.set("https://ecohub.wiki/maven/api/")
}

subprojects {
    // Each module keeps its own version, as moduleVersion in its gradle.properties. Not
    // "version", as -Pversion on a release would override it, changing every module jar's hash.
    // Dev builds of eco add their -dev.N to the ones that aren't released yet.
    version = moduleBuildVersion(
        moduleVersion = property("moduleVersion").toString(),
        ecoVersion = rootProject.version.toString(),
        group = "wiki.ecohub.modules",
        artifacts = listOf(name, "$name-module"),
        url = "https://ecohub.wiki/maven/api/"
    )

    repositories {
        maven("https://ecohub.wiki/maven/api/")

        // Purpur
        maven("https://repo.purpurmc.org/snapshots")

        // Spigot API, Bungee API
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")

        // ExcellentEconomy, ExcellentShop, nightcore
        maven("https://repo.nightexpressdev.com/releases")

        // EssentialsX
        maven("https://repo.essentialsx.net/releases")

        // SuperiorSkyblock2
        maven("https://repo.bg-software.com/repository/api/")

        // mcMMO, PvPManager
        maven("https://repo.codemc.io/repository/maven-public/")

        // WorldGuard, WorldEdit
        maven("https://maven.enginehub.org/repo/")

        // MythicMobs, ModelEngine
        maven("https://mvn.lumine.io/repository/maven-public/")

        // RoseStacker, PlayerPoints
        maven("https://repo.rosewooddev.io/repository/public/")

        // HuskClaims, HuskTowns
        maven("https://repo.william278.net/releases")

        // FancyNpcs
        maven("https://repo.fancyinnovations.com/releases")

        // PhoenixNPCs
        maven("https://repo.phoenixplugins.com/repository/maven-public/")

        // Nexo
        maven("https://repo.nexomc.com/releases")

        // CraftEngine
        maven("https://repo.momirealms.net/releases/")

        // Towny
        maven("https://repo.glaremasters.me/repository/towny/")

        // AxTrade, AxEnvoy
        maven("https://repo.artillex-studios.com/releases/")

        // IridiumSkyblock
        maven("https://nexus.iridiumdevelopment.net/repository/maven-releases/") {
            content {
                includeGroup("com.iridium")
            }
        }

        // Multiverse-Inventories
        maven("https://repo.onarandombox.com/content/groups/public/")

        // Oraxen
        maven("https://repo.oraxen.com/releases")

        // Shopkeepers
        maven("https://repo.projectshard.dev/repository/releases/")

        // FactionsUUID
        exclusiveContent {
            forRepository {
                maven("https://dependency.download/releases")
            }

            filter {
                includeGroup("dev.kitteh")
            }
        }
    }

    dependencies {
        "compileOnly"(project(":eco-kernel"))
        "compileOnly"("org.purpurmc.purpur:purpur-api:$minecraftApiVersion")

        // Vendored plugin jars, for integrations not published to a repository
        "compileOnly"(fileTree(rootProject.file("lib")) {
            include("*.jar")
        })
    }

    // WorldEdit/WorldGuard pin Guava and Gson with strict constraints that clash with eco's versions.
    configurations.configureEach {
        resolutionStrategy.force(
            "com.google.guava:guava:33.6.0-jre",
            "com.google.code.gson:gson:2.13.2"
        )
    }

    // Vendored plugin jars bundle their own copies of libraries eco ships (EdPrison has an old bStats,
    // Terra has Caffeine), so what ships has to win, or a module compiles against members that don't
    // exist at runtime. The stdlib's old JetBrains annotations are left out: they ship no classes eco
    // needs, and ahead of the newer ones they change how Kotlin reads the nullability of Java APIs.
    tasks.named<KotlinCompile>("compileKotlin") {
        libraries.setFrom(
            configurations.named("runtimeClasspath").map { shipped -> shipped.filter { !it.name.startsWith("annotations-") } },
            configurations.named("compileClasspath")
        )
    }

    // Incremental compiles can order the generated interface delegates differently from a clean
    // compile, which changes the jar's SHA-256, so local builds would never match CI's hashes.
    tasks.withType<KotlinCompile>().configureEach {
        incremental = false
    }

    // Modules load against eco's classes, so they relocate the same way and leave out what eco
    // already ships; otherwise they reference unrelocated `kotlin.*` and the like, and calls into
    // eco (such as anything taking a lambda) fail to link at runtime.
    // The shaded jar, named "ECO <moduleName> v<version>.jar", is the one that ships. The plain jar is
    // what plugins and other modules compile against, as relocating `kotlin.*` hides the Kotlin API.
    // Reproducible, so a rebuild gives the same SHA-256 as the one verified on EcoHub.
    tasks.named<ShadowJar>("shadowJar") {
        archiveFileName.set("ECO ${project.property("moduleName")} v${project.version}.jar")
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true

        dependencies {
            EcoRelocations.shipped.forEach { exclude(dependency(it)) }
        }

        EcoRelocations.packages.forEach { (from, to) ->
            relocate(from, to) {
                EcoRelocations.excludes[from].orEmpty().forEach(::exclude)
            }
        }

        stripDocMetadata(project.configurations["compileClasspath"])
    }

    tasks.named<ProcessResources>("processResources") {
        val version = project.version.toString()
        inputs.property("version", version)

        filesMatching("extension.yml") {
            expand("version" to version)
        }
    }

    // Published twice: `<id>` is the plain jar to compile against, `<id>-module` is the shaded jar
    // plugins bundle. Both depend on the modules in extension.yml's `depends` and `soft-depends`, so a
    // plugin using a module gets the modules it needs, and the optional ones, as well.
    group = "wiki.ecohub.modules"

    apply(plugin = "maven-publish")

    val moduleDepends = file("src/main/resources/extension.yml").readLines()
        .mapNotNull { Regex("""^(?:soft-)?depends:\s*\[(.*)]""").find(it)?.groupValues?.get(1) }
        .flatMap { it.split(",") }
        .map { it.trim().trim('"', '\'') }
        .filter { it.isNotEmpty() }

    fun MavenPublication.dependsOnModules(suffix: String) {
        pom.withXml {
            val dependencies = asNode().appendNode("dependencies")
            for (depend in moduleDepends) {
                dependencies.appendNode("dependency").apply {
                    appendNode("groupId", "wiki.ecohub.modules")
                    appendNode("artifactId", depend + suffix)
                    appendNode("version", rootProject.project(":eco-modules:$depend").version.toString())
                }
            }
        }
    }

    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("api") {
                artifactId = project.name
                artifact(tasks.named("jar"))
                dependsOnModules(suffix = "")
            }
            create<MavenPublication>("module") {
                artifactId = "${project.name}-module"
                artifact(tasks.named("shadowJar")) {
                    classifier = ""
                }
                dependsOnModules(suffix = "-module")
            }
        }

        repositories {
            maven {
                name = "EcoHubApi"
                // Uploads take no folder: the plain username puts them in api/.
                url = uri("https://ecohub.wiki/maven/")
                credentials {
                    username = findProperty("ecohubUsername") as String?
                    password = findProperty("ecohubKey") as String?
                }
            }
        }
    }

    // Inside configure, "project" is eco-modules, not the module.
    val module = project
    checkModuleVersions.configure {
        module {
            path.set(module.path)
            group.set(module.group.toString())
            artifact.set("${module.name}-module")
            version.set(module.version.toString())
            jar.set(module.tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile })
        }
    }

    // Modules keep their version until they change, and Maven refuses to overwrite a released file.
    tasks.withType<PublishToMavenRepository>().configureEach {
        // Still runs when the publish itself is skipped, which is when a missed bump would go unseen.
        dependsOn(checkModuleVersions)
        skipIfPublished(repositoryName = "EcoHubApi", url = "https://ecohub.wiki/maven/api/")
    }
}
