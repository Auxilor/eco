---
title: "Making an Extension"
sidebar_position: 10
---

An extension is a jar that adds to one of the plugins built on eco, such as EcoEnchants. It has its own configs,
commands, listeners and items, and uses the plugin it belongs to instead of being a plugin itself.

This guide builds a small extension for EcoEnchants, then covers the parts most extensions need. The files in
[Project setup](#project-setup) and [The main class](#the-main-class) are complete, so you can copy them and build.

## Project setup

You need a JDK of version 21 or newer. Compile against eco, the plugin's API and Paper. Everything is `compileOnly`,
because the server already has it.

`settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        maven("https://ecohub.wiki/maven/api/")
    }
}

rootProject.name = "Example"
```

`build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    id("com.gradleup.shadow") version "9.6.1"
}

version = "1.0.0"

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
    compileOnly("wiki.ecohub:eco:2027.01")
    compileOnly("wiki.ecohub:EcoEnchants:2027.01")
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_21)

tasks {
    compileJava {
        options.release = 21
    }

    jar {
        archiveClassifier = "plain"
    }

    shadowJar {
        archiveClassifier = ""
        exclude("META-INF/**")
        relocate("kotlin", "wiki.ecohub.libs.kotlin") {
            exclude("kotlin.kotlin_builtins")
        }
        dependencies {
            exclude(dependency("org.jetbrains.kotlin:.*"))
            exclude(dependency("org.jetbrains:annotations"))
        }
    }

    build {
        dependsOn(shadowJar)
    }
}
```

The relocation matters. The plugins use Kotlin from `wiki.ecohub.libs.kotlin`, so an extension that is not relocated the
same way fails with a `NoSuchMethodError` or `NoClassDefFoundError`. Do not put Kotlin in your jar.

## extension.yml

Every extension has an `extension.yml` at the root of its jar.

`src/main/resources/extension.yml`

```yaml
id: example
main: com.example.ExampleExtension
version: 1.0.0
authors:
  - Example
minimum-plugin-version: 2027.01
```

| Key | Needed | What it is |
|---|---|---|
| `id` | Yes | The ID, unique among the extensions of the plugin. Lowercase letters, numbers, `-` and `_`. |
| `main` | Yes | The full name of the class that extends `Extension`. |
| `version` | Yes | The version of the extension. |
| `authors` | No | A list of authors. |
| `depends` | No | IDs of extensions that must load before this one. |
| `soft-depends` | No | IDs of extensions that load before this one when they are installed. |
| `minimum-plugin-version` | No | The lowest version of the plugin the extension works on. |

## The main class

The main class extends `Extension` and has a public constructor that takes an `ExtensionContext`.

`src/main/kotlin/com/example/ExampleExtension.kt`

```kotlin
package com.example

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext

class ExampleExtension(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        getLogger().info("Hello from ${getID()} in ${plugin.name}")
    }

    override fun getListeners(): Collection<Listener> = listOf(JoinListener())
}

class JoinListener : Listener {
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage("This server uses the example extension")
    }
}
```

`plugin` is the plugin the extension belongs to. `getLogger()` puts the extension's ID in front of every line.

| Hook | When it runs | Use it for |
|---|---|---|
| The constructor | While the plugin loads | Creating configs and keys |
| `handleLoad` | Straight after the constructor | Rarely needed |
| `handleEnable` | After the plugin enables, once its API is ready | Registrations |
| `addSubcommands` | Straight after `handleEnable` | Commands |
| `handleAfterLoad` | Once the server is up, before the first reload | Anything that needs other plugins |
| `handleReload` | After every reload of the plugin, the first one included | Reading configs and building menus |
| `createTasks` | After the plugin creates its tasks | Prefer `getRepeatableTasks` |
| `handleDisable` | Before the plugin disables, or when the extension fails | Undoing your registrations |

The plugin's API is not ready in the constructor, so create anything that uses it with `by lazy`:

```kotlin
private val api by lazy { EcoEnchantsApi.get() }
```

A hook that throws stops the extension: `handleDisable` runs, no other hook is called, and extensions that depend on it
stop as well. The plugin and the other extensions keep running.

## Installing and testing

1. Run `./gradlew build`. The jar is in `build/libs/`, without `-plain` in its name.
2. Put the jar in the `extensions` folder of the plugin, such as `plugins/EcoEnchants/extensions/`. Create the folder if
   it is not there. The jar does not go in `plugins/`.
3. Set `extensions.enabled` to `true` in `plugins/eco/config.yml`. It is `false` by default, because extensions run with
   full access to the server. Only install ones you trust.
4. Restart the server. Reloading the plugin does not load new or changed jars.

To update an extension, stop the server before you replace its jar. Replacing it while the server runs breaks the
extension until the next restart.

The console shows what happened:

| Line | Meaning |
|---|---|
| `[EcoEnchants] Loaded extensions (1): example v1.0.0` | It loaded. Each plugin lists its own extensions. |
| `[EcoEnchants] Skipping 1 custom extension(s) in ...` | `extensions.enabled` is `false`. |
| `[EcoEnchants] Extension example not loaded: ...` | A dependency is missing or the plugin is too old. |
| `[EcoEnchants] Extension example failed to load` | The main class is wrong or threw. The error follows. |
| `[EcoEnchants] Extension example failed on enable` | A hook threw. The error follows. |
| `[EcoEnchants] Could not read extension example.jar: ...` | The `extension.yml` is missing or wrong. |

The extension's files are in a folder named after its ID, such as `plugins/EcoEnchants/extensions/example/`.

## Configs

A config made with an extension is stored in the extension's folder and copied from its jar the first time.

```kotlin
class ConfigYml(extension: ExampleExtension) : BaseConfig("config", extension, false, ConfigType.YAML)
```

```kotlin
private val config = ConfigYml(this)

override fun handleReload() {
    maximum = config.getInt("maximum")
}
```

- The first argument is the file name without `.yml`. Put the default file in `src/main/resources/`.
- **Reloading the plugin reloads your configs too.** `/ecoenchants reload` reads the file again and then calls
  `handleReload`. If you keep values from a config in fields, read them again there.
- Keys missing from the file on the server are added back from the one in your jar, so owners get new options when they
  update. A key an owner deletes comes back as well, so give options an off value instead of having owners delete them.
- Files you read yourself, such as a folder with one file per item, are not reloaded for you. Read them in
  `handleReload`.

## Adding keys to configs you do not own

An extension can read its own keys from the plugin's configs, such as the files in `plugins/EcoEnchants/enchants/`.

> Put every key your extension adds to a config it does not own under one section named after your extension's ID. Never
> add keys at the top level. Extension IDs are unique within a plugin, so two extensions can then use keys with the same
> name. eco does not enforce this, so please stick to it.

This is an enchantment with keys for an extension whose ID is `tinkerer`:

```yaml
display-name: "Razor"
type: normal

tinkerer:
  black-scroll:
    removable: true
    min-success: 20
    max-success: 60
```

```kotlin
val removable = file.readConfig().getBoolOrNull("tinkerer.black-scroll.removable")
```

Only read these files. Writing to them would lose the owner's comments. Treat every key as optional, and use the
`OrNull` getters to tell a missing key from a value.

## Listeners and tasks

Return listeners from `getListeners` and repeating tasks from `getRepeatableTasks`. They are registered when the
extension enables and removed when it stops. Tasks are also scheduled again after every reload, which a task you schedule
yourself is not.

```kotlin
override fun getListeners(): Collection<Listener> = listOf(JoinListener())

override fun getRepeatableTasks(): Collection<RepeatableProviderTask> =
    listOf(RepeatableProviderTask(20L, 20L, CheckTask(plugin)))
```

To work on Folia, only touch a player on the thread that owns them:

```kotlin
class CheckTask(private val plugin: EcoPlugin) : Runnable {
    override fun run() {
        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) { check(player) }
        }
    }
}
```

Use `plugin.scheduler.onEntity(player).run { }` to do something a tick later.

## Commands and messages

An extension adds to its plugin, so put its commands in the plugin's main command, the one named after the plugin.
Override `addSubcommands` and add them to the builder:

```kotlin
override fun addSubcommands(command: CommandBuilder<CommandSender>) {
    command.subcommand(name = "example", permission = "ecoenchants.command.example") {
        executes { sender.sendMessage(lang.message("hello")) }
    }
}
```

In an EcoEnchants extension this adds `/ecoenchants example`. eco calls it once, after `handleEnable`, and removes the
subcommands when the extension stops.

- A subcommand needs the main command's permission unless it sets its own. The sender always needs the main command's
  permission too.
- A name the main command already has is left out, with a warning in the console. The plugin's own subcommands come
  first, then those of extensions in the order they load.
- For a subcommand only players can run, check `sender as? Player ?: fail("not-player")`.

An extension has no `plugin.yml`, so its permissions are for operators only unless you register them with another default:

```kotlin
if (Bukkit.getPluginManager().getPermission(name) == null) {
    Bukkit.getPluginManager().addPermission(Permission(name, description, PermissionDefault.TRUE))
}
```

Keep messages in your own `lang.yml`, as a second config, and format them with `StringUtils.format`. The plugin's own
language file has no place for them.

## Custom items

Register an item with eco to make it work everywhere eco reads items, such as shops, crates and recipes.

```kotlin
val key = plugin.namespacedKeyFactory.create("magic_dust")

CustomItem(key, { itemStack -> isMagicDust(itemStack) }, magicDust).register()
```

Other configs can then use `ecoenchants:magic_dust`. The namespace is the plugin's, so choose IDs that will not clash.

- Recognise your item by data you put on it, not by its name or lore.
- Every copy eco hands out is the same. An item with a random value has to get it later, for example from a task that
  checks inventories.
- Remove the item with `Items.removeCustom(key)` in `handleDisable`, and before you register it again on a reload.

## Item lore

To show lines on items without saving them to the item, add a `DisplayModule`:

```kotlin
class ExampleDisplay(plugin: EcoPlugin) : DisplayModule(plugin, DisplayPriority.HIGH) {
    override fun display(context: DisplayContext) {
        context.getLore().append(listOf(StringUtils.formatToComponent("&7An example line")))
    }
}
```

Register it with `Display.registerDisplayModule(display)` in `handleAfterLoad` and remove it with
`Display.unregisterDisplayModule(display)` in `handleDisable`. It runs for every item sent to every player, so keep it
fast.

To leave out icons in menus, check both `inGui` and `inInventory` of `context.getProperties()`. `inGui` alone is `true` for
every item while a menu is open, the player's own included.

## Effects, conditions and triggers

An extension can add effects, conditions, triggers, filters, mutators and effect arguments. Owners can then use them in
any config that takes effects, in every plugin that uses eco.

`src/main/kotlin/com/example/EffectExampleHeal.kt`

```kotlin
package com.example

import org.bukkit.attribute.Attribute
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object EffectExampleHeal : Effect<NoCompileData>("example_heal") {
    override val description = "Heals the player."

    override val parameters = setOf(TriggerParameter.PLAYER)

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount to heal!",
            description = "The health to give. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val maximum = player.getAttribute(Attribute.MAX_HEALTH)?.value ?: return false

        player.health = (player.health + config.getDoubleFromExpression("amount", data)).coerceAtMost(maximum)

        return true
    }
}
```

There are two ways to register it. Pick one for each effect.

**On the extension itself.** The main class also implements `EffectsSystemProvider`:

```kotlin
class ExampleExtension(context: ExtensionContext) : Extension(context), EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectExampleHeal)
}
```

If you override `onLoad` as well, call `super<EffectsSystemProvider>.onLoad(plugin)`, as that is what registers them.

**Through the plugin.** Useful when the effects are in a class of their own, or only registered sometimes:

```kotlin
class ExampleEffects : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectExampleHeal)
}
```

```kotlin
override fun handleEnable() {
    plugin.externalProviderManager.load(ExampleEffects())
}
```

Both are ready before the plugin reads its configs again after enabling, so an enchantment can use the effect:

```yaml
effects:
  - id: example_heal
    args:
      amount: "2 * %level%"
    triggers:
      - melee_attack
```

IDs are shared by every plugin on the server, so start yours with your extension's ID.

To learn how to write each kind of element, see [Creating an Effect](creating-an-effect),
[Creating a Trigger](creating-a-trigger) and [Creating a Condition](creating-a-condition).

## Using eco's modules

Menus, drag and drop and anvils are in separate modules. To compile against them, add the modules plugin to the
`plugins` block and choose the modules. The plugin you extend already has them, so do not bundle them.

```kotlin
import wiki.ecohub.gradle.modules.EcoModulesExtension

plugins {
    id("wiki.ecohub.eco-modules") version "1.0.0"
}

configure<EcoModulesExtension> {
    use("menus", "recipe")
    bundle.set(false)
}
```

Set the version of eco they are for in `gradle.properties`:

```properties
eco-version=2027.01
```

Only use modules that the plugin itself uses. The others may not be on the server.

Some registries hold one handler, or one handler for each ID, such as `AnvilHandlers`. To add to what the plugin does,
keep the handler that is there, register one that calls it, and put the old one back in `handleDisable`. EcoEnchants
registers its anvil handler again on every reload, so wrap that one in `handleReload`.

## Depending on other extensions

List the IDs in `depends`, or in `soft-depends` when you can work without them. Your extension loads after them and can
use their classes. Compile against their jar with `compileOnly`.

```kotlin
val other = plugin.extensions["other-extension"]
```

This is `null` when it is not running. An extension whose `depends` did not load is not loaded either, and the console
says why.

## Good to know

- An extension belongs to one plugin. To support two plugins, make an extension for each.
- Classes come from the plugin first and then from your jar, so a class of yours with the same full name as one in the
  plugin is never used. Resources come from your jar first.
- Undo what you registered yourself in `handleDisable`: items, display modules and handlers. Subcommands
  from `addSubcommands`, and listeners and tasks from `getListeners` and `getRepeatableTasks`, are removed for you.
- When the server stops, `handleDisable` runs after the plugin's listeners stop. A menu that holds a player's items has
  to return them in `handleDisable`, because its close handler does not run.
- Use the plugin's API where it has one. Its other classes can change in any version.
- If you use Paper methods that Spigot does not have, check for them first or say that your extension needs Paper.
