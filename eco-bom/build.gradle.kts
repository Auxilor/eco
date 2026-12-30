plugins {
    `java-platform`
    `maven-publish`
}

// Pins eco and every module, plain and shaded, to the versions built with this eco, so plugins
// name modules without versions.
val moduleProjects = rootProject.project(":eco-modules").subprojects
moduleProjects.forEach { evaluationDependsOn(it.path) }

dependencies {
    constraints {
        api("wiki.ecohub:eco:${project.version}")

        moduleProjects.forEach { module ->
            api("wiki.ecohub.modules:${module.name}:${module.version}")
            api("wiki.ecohub.modules:${module.name}-module:${module.version}")
        }
    }
}

// A missed module version bump stops the whole release, before anything that can't be overwritten is up.
tasks.withType<PublishToMavenRepository>().configureEach {
    dependsOn(":eco-modules:checkModuleVersions")
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            artifactId = "eco-bom"
            from(components["javaPlatform"])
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
