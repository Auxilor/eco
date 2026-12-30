plugins {
    `maven-publish`
}

val minecraftApiVersion: String by project

repositories {
    maven("https://ecohub.wiki/maven/api/")

    // Purpur
    maven("https://repo.purpurmc.org/snapshots")

    // Spigot API, Bungee API
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    // Purpur API is a superset of Paper API, needed by the Purpur integration.
    compileOnly("org.purpurmc.purpur:purpur-api:$minecraftApiVersion")

    // Provided at runtime by plugin.yml's libraries
    compileOnly("org.xerial:sqlite-jdbc:3.51.0.0")
    compileOnly("com.zaxxer:HikariCP:7.0.2")
    compileOnly("net.kyori:adventure-platform-bukkit:4.4.1")
    compileOnly("redis.clients:jedis:5.2.0")
    compileOnly("io.hotmoka:toml4j:0.7.3") {
        exclude(group = "com.google.code.gson", module = "gson")
    }

    // Provided by the server
    compileOnly("com.google.code.gson:gson:2.13.2")
    compileOnly("org.yaml:snakeyaml:2.5")

    // Bundled
    implementation("dev.romainguy:kotlin-math:1.6.0") {
        isTransitive = false
    }

    testImplementation("com.github.fppt:jedis-mock:1.1.4")

    // The config tests load and parse real yaml, which is provided by the server at runtime.
    testImplementation("org.yaml:snakeyaml:2.5")
}

java {
    withSourcesJar()
}

tasks {
    build {
        dependsOn(publishToMavenLocal)
    }

    test {
        maxHeapSize = "2g"
    }

    // Vendored plugin jars can bundle their own copies of libraries eco ships, so what ships has to win,
    // or eco compiles against members that don't exist at runtime. The stdlib's old JetBrains annotations
    // are left out: they ship no classes eco needs, and ahead of the newer ones they change how Kotlin
    // reads the nullability of Java APIs.
    compileKotlin {
        libraries.setFrom(
            configurations.runtimeClasspath.map { shipped -> shipped.filter { !it.name.startsWith("annotations-") } },
            configurations.compileClasspath
        )
    }

    shadowJar {
        minimize()
    }
}

// A missed module version bump stops the whole release, before anything that can't be overwritten is up.
tasks.withType<PublishToMavenRepository>().configureEach {
    dependsOn(":eco-modules:checkModuleVersions")
}

publishing {
    publications {
        create<MavenPublication>("shadow") {
            from(components["java"])
            artifactId = "eco"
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
