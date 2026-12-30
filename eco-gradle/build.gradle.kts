plugins {
    `kotlin-dsl`
    `maven-publish`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("ecoModules") {
            id = "wiki.ecohub.eco-modules"
            implementationClass = "wiki.ecohub.gradle.modules.EcoModulesPlugin"
            displayName = "eco modules"
            description = "Compiles an eco plugin against the eco modules it uses and bundles them in its jar."
        }
    }
}

publishing {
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
