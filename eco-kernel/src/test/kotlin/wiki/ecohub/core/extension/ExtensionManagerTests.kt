package wiki.ecohub.core.extension

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.bukkit.command.CommandSender
import org.bukkit.event.Listener
import org.bukkit.plugin.PluginDescriptionFile
import org.bukkit.plugin.java.JavaPlugin
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.CapturingLogger
import wiki.ecohub.core.Eco
import wiki.ecohub.core.Version
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.event.EventManager
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.core.scheduler.TaskContext
import wiki.ecohub.provider.ExternalProviderManager
import wiki.ecohub.provider.RepeatableProviderTask
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream
import kotlin.io.path.exists

private val events = CopyOnWriteArrayList<String>()

open class RecordingExtension(context: ExtensionContext) : Extension(context) {
    private fun record(stage: String) {
        events.add("${manifest.id}:$stage")
    }

    override fun handleLoad() {
        record("load")
    }

    override fun handleEnable() {
        record("enable")
    }

    override fun handleAfterLoad() {
        record("afterLoad")
    }

    override fun handleReload() {
        record("reload")
    }

    override fun createTasks() {
        record("tasks")
    }

    override fun handleDisable() {
        record("disable")
    }
}

class FailsOnLoadExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun handleLoad() {
        error("load failure")
    }
}

class FailsOnEnableExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun handleEnable() {
        error("enable failure")
    }
}

class SubcommandExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun addSubcommands(command: CommandBuilder<CommandSender>) {
        for (name in listOf("reload", "give")) {
            command.subcommand(name) { executes { events.add("${manifest.id}:$name $args") } }
        }
    }
}

class FailsOnSubcommandsExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun addSubcommands(command: CommandBuilder<CommandSender>) {
        command.subcommand("half") { executes { events.add("half") } }
        error("subcommand failure")
    }
}

object ProviderListener : Listener

open class ProviderExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun getListeners(): Collection<Listener> = listOf(ProviderListener)

    override fun getRepeatableTasks() = listOf(RepeatableProviderTask(delay = 1, interval = 20) { })

    override fun onLoad(plugin: BaseEcoPlugin) {
        events.add("${manifest.id}:providerLoad")
    }

    override fun onUnload(plugin: BaseEcoPlugin) {
        events.add("${manifest.id}:providerUnload")
    }
}

private object TestExtensionClassLoaders : ExtensionClassLoaders {
    override fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin) =
        ExtensionClassLoader(jar, owner.javaClass.classLoader, dependencies)

    override fun unregister(classLoader: ExtensionClassLoader) = Unit
}

class NotAnExtension(@Suppress("unused") context: ExtensionContext)

class ExtensionManagerTests {
    @TempDir
    lateinit var dir: Path

    private val logger = CapturingLogger()

    private val directory: File
        get() = dir.resolve("extensions").toFile()

    private val managers = CopyOnWriteArrayList<ExtensionManager>()

    private val eventManager = mockk<EventManager>(relaxed = true)

    private val repeatingTask = mockk<EcoTask>(relaxed = true)

    private val globalTasks = mockk<TaskContext>(relaxed = true).also {
        every { it.runTimer(any<Long>(), any<Long>(), any<Runnable>()) } returns repeatingTask
    }

    private var customExtensionsEnabled = true

    @BeforeEach
    fun setUp() {
        events.clear()
        val eco = mockk<Eco>(relaxed = true)
        every { eco.getEcoPlugin().configYml.getBoolOrNull("extensions.enabled") } answers { customExtensionsEnabled }
        mockkObject(Eco)
        every { Eco.get() } returns eco
        mockkObject(ExtensionClassLoaders.Companion)
        every { ExtensionClassLoaders.current } returns TestExtensionClassLoaders
    }

    // Open class loaders hold their jars, which stops the temp dir being deleted on Windows.
    @AfterEach
    fun tearDown() {
        managers.forEach { it.close() }
        unmockkObject(Eco, ExtensionClassLoaders.Companion)
    }

    private var mainCommand: EcoCommand? = null

    private fun manager(pluginVersion: String = "2026.43"): ExtensionManager {
        val description = mockk<PluginDescriptionFile>()
        every { description.version } returns pluginVersion

        val plugin = mockk<EcoPlugin>(relaxed = true)
        every { plugin.logger } returns logger.logger
        every { plugin.description } returns description
        every { plugin.name } returns "Test"
        every { plugin.mainCommand } answers { mainCommand }
        every { plugin.langYml.getMessage("invalid-command") } returns "invalid"
        every { plugin.eventManager } returns eventManager
        every { plugin.scheduler.global() } returns globalTasks
        every { plugin.externalProviderManager } returns ExternalProviderManager(plugin)

        return ExtensionManager(plugin, directory).also { managers.add(it) }
    }

    private fun jar(
        fileName: String,
        id: String,
        main: String = RecordingExtension::class.java.name,
        extraManifest: String = "",
        entries: Map<String, ByteArray> = emptyMap()
    ): File {
        directory.mkdirs()
        val manifest = "id: $id\nmain: $main\nversion: 1.0.0\n$extraManifest"
        return writeJar(File(directory, fileName), entries + ("extension.yml" to manifest.toByteArray()))
    }

    private fun writeJar(file: File, entries: Map<String, ByteArray>): File {
        JarOutputStream(FileOutputStream(file)).use { jarStream ->
            entries.forEach { (name, content) ->
                jarStream.putNextEntry(JarEntry(name))
                jarStream.write(content)
                jarStream.closeEntry()
            }
        }
        return file
    }

    private fun parse(yaml: String) = ExtensionManifest.parse(ByteArrayInputStream(yaml.toByteArray()))

    @Test
    fun `manifest keeps every field`() {
        val manifest = parse(
            """
                id: my-extension
                main: com.example.Main
                version: 2026.30
                authors: [Someone]
                depends: [other]
                soft-depends: [optional]
                minimum-plugin-version: 2026.40
            """.trimIndent()
        )

        assertEquals("my-extension", manifest.id)
        assertEquals("com.example.Main", manifest.main)
        assertEquals("2026.30", manifest.version)
        assertEquals(listOf("Someone"), manifest.authors)
        assertEquals(listOf("other"), manifest.depends)
        assertEquals(listOf("optional"), manifest.softDepends)
        assertEquals(Version("2026.40"), manifest.minimumPluginVersion)
    }

    @Test
    fun `incomplete manifest is invalid`() {
        assertThrows<InvalidExtensionException> { parse("main: a.B\nversion: 1") }
        assertThrows<InvalidExtensionException> { parse("id: a\nversion: 1") }
        assertThrows<InvalidExtensionException> { parse("id: a\nmain: a.B") }
        assertThrows<InvalidExtensionException> { parse("id: Not Valid\nmain: a.B\nversion: 1") }
        assertThrows<InvalidExtensionException> { parse("") }
    }

    @Test
    fun `missing directory is not made`() {
        val manager = manager()

        manager.load()

        assertTrue(manager.loaded.isEmpty())
        assertFalse(dir.resolve("extensions").exists())
    }

    @Test
    fun `disabled extensions skipped`() {
        customExtensionsEnabled = false
        jar(fileName = "a.jar", id = "only")
        val manager = manager()

        manager.load()

        assertTrue(manager.loaded.isEmpty())
        assertTrue(logger.warnings.any { it.startsWith("Skipping 1 custom extension(s)") })
    }

    @Test
    fun `hooks follow dependency order`() {
        jar(fileName = "a.jar", id = "dependent", extraManifest = "depends: [base]\n")
        jar(fileName = "b.jar", id = "base")
        val manager = manager()

        manager.load()
        manager.enable()
        manager.disable()

        assertEquals(
            listOf(
                "base:load", "dependent:load",
                "base:enable", "dependent:enable",
                "dependent:disable", "base:disable"
            ),
            events
        )
        assertTrue(manager.loaded.isEmpty())
    }

    @Test
    fun `extension receives every stage`() {
        jar(fileName = "a.jar", id = "only")
        val manager = manager()

        manager.load()
        events.clear()
        manager.afterLoad()
        manager.reload()
        manager.createTasks()

        assertEquals(listOf("only:afterLoad", "only:reload", "only:tasks"), events)
        assertEquals("only", manager["only"]?.run { manifest.id })
        assertNull(manager["other"])
    }

    @Test
    fun `unusable jar is skipped`() {
        directory.mkdirs()
        File(directory, "garbage.jar").writeText("not a jar")
        writeJar(File(directory, "no-manifest.jar"), mapOf("file.txt" to ByteArray(1)))
        File(directory, "notes.txt").writeText("ignored")
        jar(fileName = "good.jar", id = "good")
        val manager = manager()

        manager.load()

        assertEquals(listOf("good"), manager.loaded.map { it.manifest.id })
        assertEquals(2, logger.warnings.size)
    }

    @Test
    fun `duplicate id keeps first jar`() {
        jar(fileName = "a.jar", id = "same")
        jar(fileName = "b.jar", id = "same")
        val manager = manager()

        manager.load()

        assertEquals(1, manager.loaded.size)
        assertEquals("a.jar", manager["same"]?.run { getFile().name })
    }

    @Test
    fun `prepared loaders are reused`() {
        val created = mutableListOf<String>()
        every { ExtensionClassLoaders.current } returns object : ExtensionClassLoaders {
            override fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin) =
                TestExtensionClassLoaders.create(jar, dependencies, owner).also { created.add(jar.name) }

            override fun unregister(classLoader: ExtensionClassLoader) = Unit
        }
        jar(fileName = "a.jar", id = "dependent", extraManifest = "depends: [base]\n")
        jar(fileName = "b.jar", id = "base")
        val manager = manager()

        manager.prepareClassLoaders()

        assertEquals(listOf("b.jar", "a.jar"), created)
        assertTrue(events.isEmpty())

        manager.load()

        assertEquals(listOf("b.jar", "a.jar"), created)
        assertEquals(listOf("base", "dependent"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `prepare skips bad dependencies`() {
        val created = mutableListOf<String>()
        every { ExtensionClassLoaders.current } returns object : ExtensionClassLoaders {
            override fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin) =
                TestExtensionClassLoaders.create(jar, dependencies, owner).also { created.add(jar.name) }

            override fun unregister(classLoader: ExtensionClassLoader) = Unit
        }
        jar(fileName = "a.jar", id = "needs-missing", extraManifest = "depends: [absent]\n")
        jar(fileName = "b.jar", id = "first", extraManifest = "depends: [second]\n")
        jar(fileName = "c.jar", id = "second", extraManifest = "depends: [first]\n")
        jar(fileName = "e.jar", id = "good", extraManifest = "soft-depends: [absent]\n")
        val manager = manager()

        manager.prepareClassLoaders()
        manager.load()

        assertEquals(listOf("e.jar"), created)
        assertEquals(listOf("good"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `bad dependencies are rejected`() {
        jar(fileName = "a.jar", id = "needs-missing", extraManifest = "depends: [absent]\n")
        jar(fileName = "b.jar", id = "first", extraManifest = "depends: [second]\n")
        jar(fileName = "c.jar", id = "second", extraManifest = "depends: [first]\n")
        jar(fileName = "d.jar", id = "itself", extraManifest = "depends: [itself]\n")
        jar(fileName = "e.jar", id = "good")
        val manager = manager()

        manager.load()

        assertEquals(listOf("good"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `load failure stops dependents`() {
        jar(fileName = "a.jar", id = "broken", main = FailsOnLoadExtension::class.java.name)
        jar(fileName = "b.jar", id = "dependent", extraManifest = "depends: [broken]\n")
        jar(fileName = "c.jar", id = "wrong-type", main = NotAnExtension::class.java.name)
        jar(fileName = "d.jar", id = "missing-class", main = "does.not.Exist")
        jar(fileName = "e.jar", id = "good")
        val manager = manager()

        manager.load()

        assertEquals(listOf("good"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `soft dependency may be missing`() {
        jar(fileName = "a.jar", id = "dependent", extraManifest = "soft-depends: [absent]\n")
        val manager = manager()

        manager.load()

        assertEquals(listOf("dependent"), manager.loaded.map { it.manifest.id })
        assertTrue(logger.warnings.any { it.contains("optional extension absent did not load (not installed)") })
    }

    @Test
    fun `soft dependency may fail`() {
        jar(fileName = "a.jar", id = "broken", main = FailsOnLoadExtension::class.java.name)
        jar(fileName = "b.jar", id = "dependent", extraManifest = "soft-depends: [broken]\n")
        val manager = manager()

        manager.load()

        assertEquals(listOf("dependent"), manager.loaded.map { it.manifest.id })
        assertTrue(logger.warnings.any { it.contains("optional extension broken did not load (failed to load: load failure)") })
    }

    @Test
    fun `soft dependency loads first`() {
        jar(fileName = "a.jar", id = "dependent", extraManifest = "soft-depends: [optional]\n")
        jar(fileName = "b.jar", id = "optional")
        val manager = manager()

        manager.load()

        assertEquals(listOf("optional", "dependent"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `hard dependency must load`() {
        jar(fileName = "a.jar", id = "broken", main = FailsOnLoadExtension::class.java.name)
        jar(fileName = "b.jar", id = "dependent", extraManifest = "depends: [broken]\n")
        val manager = manager()

        manager.load()

        assertTrue(manager.loaded.isEmpty())
        assertTrue(logger.warnings.any { it.contains("dependency broken failed to load (failed to load: load failure)") })
    }

    @Test
    fun `soft dependency may stop`() {
        jar(fileName = "a.jar", id = "broken", main = FailsOnEnableExtension::class.java.name)
        jar(fileName = "b.jar", id = "dependent", extraManifest = "soft-depends: [broken]\n")
        val manager = manager()

        manager.load()
        events.clear()
        manager.enable()

        assertEquals(listOf("broken:disable", "dependent:enable"), events)
        assertEquals(listOf("dependent"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `unavailable module says why`() {
        jar(fileName = "b.jar", id = "dependent", extraManifest = "soft-depends: [skipped]\n")
        val manager = manager()
        manager.markUnavailable(id = "skipped", reason = "SHA-256 not verified")

        manager.load()

        assertTrue(logger.warnings.any { it.contains("optional extension skipped did not load (SHA-256 not verified)") })
        assertEquals("SHA-256 not verified", manager.failureReason("skipped"))
    }

    @Test
    fun `enable failure stops both`() {
        jar(fileName = "a.jar", id = "broken", main = FailsOnEnableExtension::class.java.name)
        jar(fileName = "b.jar", id = "dependent", extraManifest = "depends: [broken]\n")
        jar(fileName = "c.jar", id = "good")
        val manager = manager()

        manager.load()
        events.clear()
        manager.enable()
        manager.disable()

        assertEquals(
            listOf("broken:disable", "dependent:disable", "good:enable", "good:disable"),
            events
        )
    }

    @Test
    fun `hook failure stops dependents`() {
        jar(fileName = "a.jar", id = "first", main = FailsOnReloadExtension::class.java.name)
        jar(fileName = "b.jar", id = "second")
        jar(fileName = "c.jar", id = "dependent", extraManifest = "depends: [first]\n")
        val manager = manager()

        manager.load()
        events.clear()
        manager.reload()
        manager.createTasks()

        assertEquals(
            listOf("first:disable", "second:reload", "dependent:disable", "second:tasks"),
            events
        )
        assertEquals(listOf("second"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `logger is tagged with the id`() {
        jar(fileName = "a.jar", id = "only")
        val manager = manager()

        manager.load()
        manager["only"]!!.getLogger().warning("hello")

        assertEquals("[only] hello", logger.warnings.last())
    }

    @Test
    fun `own resources are listed first`() {
        val resource = "wiki/ecohub/core/extension/ExtensionManagerTests.class"
        val jarFile = jar(fileName = "a.jar", id = "only", entries = mapOf(resource to "from jar".toByteArray()))

        ExtensionClassLoader(jarFile, javaClass.classLoader, emptyList()).use { classLoader ->
            val urls = classLoader.getResources(resource).toList()

            assertEquals(2, urls.size)
            assertTrue(urls.first().toString().startsWith("jar:"))
        }
    }

    @Test
    fun `provider loads and unloads`() {
        jar(fileName = "a.jar", id = "provider", main = ProviderExtension::class.java.name)
        val manager = manager()

        manager.load()
        events.clear()
        manager.enable()

        verify(exactly = 1) { eventManager.registerListener(ProviderListener) }
        verify(exactly = 1) { globalTasks.runTimer(1L, repeat = 20L, runnable = any<Runnable>()) }
        assertEquals("provider", manager["provider"]!!.getID())

        manager.disable()

        verify(exactly = 1) { eventManager.unregisterListener(ProviderListener) }
        verify(exactly = 1) { repeatingTask.cancel() }
        assertEquals(
            listOf("provider:providerLoad", "provider:enable", "provider:disable", "provider:providerUnload"),
            events
        )
    }

    @Test
    fun `stopped provider is unloaded`() {
        jar(fileName = "a.jar", id = "provider", main = FailingProviderExtension::class.java.name)
        val manager = manager()

        manager.load()
        events.clear()
        manager.enable()

        verify(exactly = 1) { eventManager.unregisterListener(ProviderListener) }
        assertEquals(listOf("provider:providerLoad", "provider:disable", "provider:providerUnload"), events)
        assertTrue(manager.loaded.isEmpty())
    }

    private fun useMainCommand(manager: ExtensionManager, permission: String? = null): EcoCommand {
        val plugin = mockk<EcoPlugin>(relaxed = true)
        val command = plugin.command("test", permission) {
            subcommand("reload") { executes { events.add("plugin:reload") } }
        }
        mainCommand = command
        manager.load()
        manager.enable()
        events.clear()
        return command
    }

    private fun EcoCommand.run(vararg args: String) {
        onCommand(mockk(relaxed = true), mockk(), name, arrayOf(*args))
    }

    @Test
    fun `subcommands join main command`() {
        jar(fileName = "a.jar", id = "a", main = SubcommandExtension::class.java.name)
        val command = useMainCommand(manager())

        command.run("give", "Steve", "2")

        assertEquals(listOf("a:give [Steve, 2]"), events)
    }

    @Test
    fun `taken subcommand names stay`() {
        jar(fileName = "a.jar", id = "a", main = SubcommandExtension::class.java.name)
        jar(fileName = "b.jar", id = "b", main = SubcommandExtension::class.java.name)
        val command = useMainCommand(manager())

        command.run("reload")
        command.run("give")

        assertEquals(listOf("plugin:reload", "a:give []"), events)
        assertTrue(logger.warnings.any { "Extension b" in it && "/test give" in it })
    }

    @Test
    fun `subcommands leave on disable`() {
        jar(fileName = "a.jar", id = "a", main = SubcommandExtension::class.java.name)
        val manager = manager()
        val command = useMainCommand(manager)

        manager.disable()
        events.clear()
        command.run("give")
        command.run("reload")

        assertEquals(listOf("plugin:reload"), events)
    }

    @Test
    fun `failed subcommands stop it`() {
        jar(fileName = "a.jar", id = "a", main = FailsOnSubcommandsExtension::class.java.name)
        val manager = manager()
        val command = useMainCommand(manager)

        command.run("half")

        assertNull(manager["a"])
        assertTrue(events.isEmpty())
    }

    @Test
    fun `no main command is logged`() {
        jar(fileName = "a.jar", id = "a", main = SubcommandExtension::class.java.name)
        val manager = manager()

        manager.load()
        manager.enable()

        assertEquals("a", manager.loaded.single().manifest.id)
        assertTrue(logger.warnings.any { "Extension a" in it && "no main command" in it })
    }

    @Test
    fun `minimum version is enforced`() {
        jar(fileName = "a.jar", id = "too-new", extraManifest = "minimum-plugin-version: 2027.1\n")
        jar(fileName = "b.jar", id = "fine", extraManifest = "minimum-plugin-version: 2026.43\n")
        val manager = manager(pluginVersion = "2026.43")

        manager.load()

        assertEquals(listOf("fine"), manager.loaded.map { it.manifest.id })
    }

    @Test
    fun `context has folder and jar`() {
        val jarFile = jar(fileName = "a.jar", id = "only")
        val manager = manager()

        manager.load()

        val extension = manager["only"]!!
        assertEquals(File(directory, "only"), extension.getDataFolder())
        assertEquals(jarFile, extension.getFile())
    }

    @Test
    fun `own resources resolve first`() {
        val resourceInParent = "wiki/ecohub/core/extension/ExtensionManagerTests.class"
        val jarFile = jar(fileName = "a.jar", id = "only", entries = mapOf(resourceInParent to "from jar".toByteArray()))

        ExtensionClassLoader(jarFile, javaClass.classLoader, emptyList()).use { classLoader ->
            assertEquals("from jar", classLoader.getResourceAsStream(resourceInParent)!!.use { String(it.readBytes()) })
            assertTrue(classLoader.getResource("wiki/ecohub/core/extension/Extension.class") != null)
        }
    }

    @Test
    fun `dependency classes resolve`() {
        val className = DependencyClass::class.java.name
        val classPath = className.replace(oldChar = '.', newChar = '/') + ".class"
        val classBytes = javaClass.classLoader.getResourceAsStream(classPath)!!.use { it.readBytes() }
        val dependencyJar = writeJar(dir.resolve("dependency.jar").toFile(), mapOf(classPath to classBytes))
        val dependentJar = writeJar(dir.resolve("dependent.jar").toFile(), mapOf("file.txt" to ByteArray(1)))
        val platform = ClassLoader.getPlatformClassLoader()

        ExtensionClassLoader(dependencyJar, platform, emptyList()).use { dependency ->
            ExtensionClassLoader(dependentJar, platform, listOf(dependency)).use { dependent ->
                assertEquals(dependency, dependent.loadClass(className).classLoader)
                assertThrows<ClassNotFoundException> { dependent.loadClass("does.not.Exist") }
            }
        }
    }
}

class FailsOnReloadExtension(context: ExtensionContext) : RecordingExtension(context) {
    override fun handleReload() {
        error("reload failure")
    }
}

class FailingProviderExtension(context: ExtensionContext) : ProviderExtension(context) {
    override fun handleEnable() {
        error("enable failure")
    }
}

class DependencyClass
