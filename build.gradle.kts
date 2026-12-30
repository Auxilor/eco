import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    base
    kotlin("jvm") version "2.5.0" apply false
    id("com.gradleup.shadow") version "9.6.1" apply false
}

// java.lang.Record from the build JDK, for the eco-modules compile classpath (see below).
val javaRecordClass = layout.buildDirectory.dir("java-record")
val extractJavaRecordClass by tasks.registering {
    outputs.dir(javaRecordClass)
    doLast {
        val target = javaRecordClass.get().file("java/lang/Record.class").asFile.toPath()
        java.nio.file.Files.createDirectories(target.parent)
        val jrt = java.nio.file.FileSystems.getFileSystem(java.net.URI.create("jrt:/"))
        java.nio.file.Files.copy(
            jrt.getPath("modules", "java.base", "java", "lang", "Record.class"),
            target,
            java.nio.file.StandardCopyOption.REPLACE_EXISTING
        )
    }
}

subprojects {
    // A java-platform, which can't take the Kotlin and shadow setup below.
    if (path == ":eco-bom") {
        return@subprojects
    }

    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "com.gradleup.shadow")

    // Build with JDK 25 everywhere, but emit Java 8 bytecode.
    extensions.configure<KotlinJvmProjectExtension> {
        jvmToolchain(25)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_1_8)
        }
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
        // Dependencies (Paper etc.) publish as Java 21+; don't let the Java 8 target reject them.
        disableAutoTargetJvm()
    }

    // Link against the Java 8 JDK API too, so Java 9+ calls (e.g. Matcher#appendTail(StringBuilder)) fail
    // at compile time instead of NoSuchMethodError on Java 8 servers. Everything on the legacy (1.14.4)
    // load path: kernel, plugin, the 1.14.4 proxy and every module. Paperweight NMS modules only load on
    // Java 21+, so they're exempt.
    if (path in setOf(":eco-kernel", ":eco-plugin", ":eco-nms:v1_14_4") || path.startsWith(":eco-modules:")) {
        tasks.named<KotlinCompile>("compileKotlin") {
            compilerOptions.freeCompilerArgs.add("-Xjdk-release=1.8")
        }
        tasks.named<JavaCompile>("compileJava") {
            options.release.set(8)
        }
    }

    // Some integrated plugins' APIs (WorldEdit, HuskTowns, BetterModel, ...) use records. Those plugins
    // need Java 16+ themselves, so their integrations only ever load there, but Kotlin still has to resolve
    // java.lang.Record as a supertype when linking against the Java 8 API. Compile-only, never shipped.
    if (path.startsWith(":eco-modules:")) {
        dependencies {
            "compileOnly"(files(javaRecordClass).builtBy(extractJavaRecordClass))
        }
    }

    // Tests never ship, and mockk inlines target-17 bytecode, so they compile for 25.
    tasks.named<KotlinCompile>("compileTestKotlin") {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_25)
    }
    tasks.named<JavaCompile>("compileTestJava") {
        sourceCompatibility = "25"
        targetCompatibility = "25"
    }

    repositories {
        mavenCentral()

        // Paper
        maven("https://repo.papermc.io/repository/maven-public/")

        maven("https://jitpack.io") {
            content {
                includeGroupByRegex("com\\.github\\..*")
                excludeGroup("com.github.TownyAdvanced")
            }
        }
    }

    dependencies {
        "compileOnly"("org.jetbrains:annotations:26.1.0")
        "compileOnly"("com.google.guava:guava:33.6.0-jre")

        // Adventure is provided at runtime by plugin.yml's libraries
        "compileOnly"("net.kyori:adventure-api:5.0.1") {
            exclude("com.github.ben-manes.caffeine", "caffeine")
        }
        "compileOnly"("net.kyori:adventure-text-serializer-gson:5.0.1") {
            exclude("com.google.code.gson", "gson")
        }
        "compileOnly"("net.kyori:adventure-text-serializer-legacy:5.0.1")
        "compileOnly"("net.kyori:adventure-text-minimessage:5.0.1")

        // Provided at runtime by plugin.yml's libraries
        "compileOnly"("com.github.ben-manes.caffeine:caffeine:3.3.1")

        "testImplementation"("org.junit.jupiter:junit-jupiter-api:6.1.3")
        "testImplementation"("org.junit.jupiter:junit-jupiter-params:6.1.3")
        "testImplementation"("io.mockk:mockk-jvm:1.14.13")
        "testRuntimeOnly"("org.junit.jupiter:junit-jupiter-engine:6.1.3")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher:6.1.3")

        // mockk cannot subclass EcoPlugin without org.slf4j.Logger, which Paper's Plugin interface
        // exposes via getSLF4JLogger(), so tests get the slf4j-api production excludes below.
        "testRuntimeOnly"("org.slf4j:slf4j-api:2.0.17")

        // WorldEdit and WorldGuard pin fastutil strictly to an older version than the server API's.
        components.all {
            if (id.group.startsWith("com.sk89q")) {
                allVariants {
                    withDependencyConstraints {
                        removeAll { it.group == "it.unimi.dsi" && it.name == "fastutil" }
                    }
                }
            }
        }
    }

    configurations.configureEach {
        exclude(group = "org.codehaus.plexus", module = "plexus-utils")
        exclude(group = "com.mojang", module = "brigadier")
    }

    // The server provides slf4j-api, so it must not be bundled. Only these two are excluded because
    // exclude rules are inherited by extending configurations, which would strip it from tests.
    listOf("compileClasspath", "runtimeClasspath").forEach { name ->
        configurations.named(name) {
            exclude(group = "org.slf4j", module = "slf4j-api")
        }
    }

    // Tests run against what the server would provide, not only what is bundled.
    configurations.named("testImplementation") {
        setExtendsFrom(listOf(configurations["compileOnly"], configurations["implementation"]))
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()

        testLogging {
            events("passed", "skipped", "failed")
        }
    }

    tasks.named("build") {
        dependsOn("shadowJar")
    }
}

val pluginJar by tasks.registering(Copy::class) {
    group = "build"
    description = "Copies eco-plugin's shaded jar to bin/ as 'eco <version>.jar'"

    from(project(":eco-plugin").tasks.named("shadowJar"))
    into(layout.projectDirectory.dir("bin"))
    rename { "eco ${project.version}.jar" }
}

tasks.build {
    dependsOn(pluginJar)
}
