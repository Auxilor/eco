<div align="center">

# eco

**The core behind every Auxilor plugin, now with libreforge built in.**

[![Release](https://img.shields.io/github/v/release/Auxilor/eco?style=for-the-badge&color=2ea44f)](https://github.com/Auxilor/eco/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/eco/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/eco/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/10043?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/eco/10043)
[![Players](https://img.shields.io/bstats/players/10043?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/eco/10043)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-100%25%20of%20the%20core-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
[![License](https://img.shields.io/badge/license-BSL%201.1-lightgrey?style=flat-square)](LICENSE.md)

[Download](#download) · [Documentation](https://ecohub.wiki/wiki/eco) · [Build a plugin](#build-a-plugin) · [Modules](#modules) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

eco powers [EcoEnchants](https://ecohub.wiki/resources/ecoenchants), [EcoItems](https://ecohub.wiki/resources/ecoitems),
[EcoSkills](https://ecohub.wiki/resources/ecoskills), [EcoArmor](https://ecohub.wiki/resources/ecoarmor),
[Talismans](https://ecohub.wiki/resources/talismans), [Reforges](https://ecohub.wiki/resources/reforges) and many more.
It is a small core plus 16 modules, and each plugin bundles only the modules it needs.

## What's inside

- **Effects system.** Everything libreforge did: 300+ effects, 240+ triggers, 170+ conditions, 110+ filters and
  70+ mutators, all set up in configs.
- **Lookup strings.** Items, blocks, entities, particles and prices from one line of text, custom items from other
  plugins included.
- **60+ integrations.** Claims, economies, shops, anticheats, models, NPCs and more. See the
  [supported plugins](ecohub/what-plugins-are-supported.md).
- **Player data.** SQLite, MySQL, MariaDB, PostgreSQL or Redis, with automatic migration between them.
- **Menus and recipes.** A full GUI API, and crafting, smelting, brewing, smithing and anvil handling that understands
  stacks and custom items.
- **Fast items.** Reads and writes item data without going through `ItemMeta`, with packet-based item display.
- **Commands, configs, placeholders and math.** The parts every plugin needs, already written.
- **Folia from the start.** Global, region, entity and async schedulers behind one API.
- **Ten languages.** Language files can also translate text in configs, such as GUI titles.
- **Extensions.** Add to any eco plugin without forking it.

## Download

| | |
| --- | --- |
| **Releases** | [Modrinth](https://modrinth.com/plugin/eco-plugin), [EcoHub](https://ecohub.wiki/resources/eco), [GitHub](https://github.com/Auxilor/eco/releases), [SpigotMC](https://www.spigotmc.org/resources/eco.133178/) or [VoxelShop](https://polymart.org/resource/eco.773) |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put the jar in `plugins/` and restart. The [wiki](https://ecohub.wiki/wiki/eco) covers the rest.

> [!IMPORTANT]
> **Coming from an eco version before 2027.01?** Back up your server and database, then update eco and all of your eco
> plugins together. Old and new versions do not work with each other. libreforge settings move into eco on first start.
> MongoDB is no longer supported, so switch `data-handler` to another storage type before you update.

## Build a plugin

The `wiki.ecohub.eco-modules` Gradle plugin adds eco and the modules you name to your compile classpath, then bundles
those modules in your jar. Run Gradle on Java 25 or newer. Your plugin can still target Java 21.

`settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://ecohub.wiki/maven/api/")
    }
}
```

`build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    id("com.gradleup.shadow") version "9.6.1"
    id("wiki.ecohub.eco-modules") version "1.0.0"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
}

ecoModules {
    ecoVersion.set("2027.01")
    use("menus", "effects-system")
}

java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))
kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_21)

tasks.shadowJar {
    exclude("META-INF/**")
    relocate("kotlin", "wiki.ecohub.libs.kotlin") {
        exclude("kotlin.kotlin_builtins")
    }
}
```

`MyPlugin.kt`

```kotlin
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin

class MyPlugin : EcoPlugin() {
    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        command("myplugin", "myplugin.command.myplugin") {
            executes { sender.sendMessage("Hello from eco!") }
        }
    )
}
```

Add `depend: [eco]` to your `plugin.yml`, run `./gradlew shadowJar`, and use the `-all` jar from `build/libs`.

> [!WARNING]
> Do not relocate, minimise or repack the module jars. By default, eco only loads modules whose SHA-256 is on its
> verified list.

**Only need the API?** Depend on `wiki.ecohub:eco:2027.01` from `https://ecohub.wiki/maven/api/` as `compileOnly`
(Gradle) or `provided` (Maven).

### Developer guides

- [Making an extension](ecohub/developers/making-an-extension.md)
- [Creating an effect](ecohub/developers/creating-an-effect.md),
  [trigger](ecohub/developers/creating-a-trigger.md),
  [condition](ecohub/developers/creating-a-condition.md),
  [filter](ecohub/developers/creating-a-filter.md) or
  [mutator](ecohub/developers/creating-a-mutator.md)
- [Registering elements](ecohub/developers/registering-elements.md)
- [Glossary](ecohub/developers/glossary.md)

## Modules

| Module | Use it for |
| --- | --- |
| [`effects-system`](eco-modules/effects-system) | Effects, triggers, conditions, filters and mutators in configs |
| [`menus`](eco-modules/menus) | GUIs |
| [`recipe`](eco-modules/recipe) | Crafting and workstation recipes, and anvil handling |
| [`lookup-systems`](eco-modules/lookup-systems) | Items, blocks and entities from other plugins |
| [`economy`](eco-modules/economy) | Balances and prices from economy plugins |
| [`shops`](eco-modules/shops) | Sell prices from shop plugins |
| [`anti-grief`](eco-modules/anti-grief) | Claim and region checks |
| [`anti-cheat`](eco-modules/anti-cheat) | Anticheat exemptions |
| [`custom-models`](eco-modules/custom-models) | Models from ModelEngine and BetterModel |
| [`particles`](eco-modules/particles) | Particle shapes and animations |
| [`progression`](eco-modules/progression) | Levels and XP curves |
| [`leaderboards`](eco-modules/leaderboards) | Top lists |
| [`datapack`](eco-modules/datapack) | Content registered through a generated datapack |
| [`biomes`](eco-modules/biomes) | Biomes from custom terrain generators |
| [`afk`](eco-modules/afk) | AFK detection from other plugins |
| [`discord`](eco-modules/discord) | Discord integration |

If several plugins bundle the same module, eco uses the newest one.

## Work on eco

```bash
git clone https://github.com/Auxilor/eco
cd eco
./gradlew build
```

| Folder | Contents |
| --- | --- |
| [`eco-kernel`](eco-kernel) | The core and its public API, published as `wiki.ecohub:eco` |
| [`eco-modules`](eco-modules) | The modules above, each with its own version |
| [`eco-nms`](eco-nms) | Code for each supported Minecraft version |
| [`eco-plugin`](eco-plugin) | The plugin that servers install |
| [`eco-gradle`](eco-gradle) | The `wiki.ecohub.eco-modules` Gradle plugin |
| [`eco-bom`](eco-bom) | Matching versions of eco and every module |
| [`ecohub`](ecohub) | Source of the eco pages on the wiki |

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

eco 2027.01 and newer use the [Business Source License 1.1](LICENSE.md). Production use is free, as long as you do not
offer eco, or something derived from it, to others as a competing product or library. Each version becomes GPLv3 four
years after its release. Versions released before 27 December 2026 stay under the MIT License.

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
