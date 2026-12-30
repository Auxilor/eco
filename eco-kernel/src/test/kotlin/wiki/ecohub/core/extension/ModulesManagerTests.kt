package wiki.ecohub.core.extension

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.CapturingLogger
import wiki.ecohub.core.plugin.EcoPlugin
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream

class ModulesManagerTests {
    @TempDir
    lateinit var dir: Path

    private val logger = CapturingLogger()

    private val directory: File
        get() = dir.resolve("eco/modules").toFile()

    private val verifiedModules = mockk<VerifiedModules>()

    private val manager: ModulesManager
        get() = ModulesManager(
            mockk<EcoPlugin>(relaxed = true).also { every { it.logger } returns logger.logger },
            directory,
            verifiedModules
        )

    private fun module(id: String, version: String): ByteArray = jarBytes(
        mapOf(ExtensionManifest.FILE_NAME to "id: $id\nmain: com.example.Main\nversion: $version\n".toByteArray())
    )

    private fun jarBytes(entries: Map<String, ByteArray>): ByteArray = ByteArrayOutputStream().also { bytes ->
        JarOutputStream(bytes).use { jar ->
            entries.forEach { (name, content) ->
                jar.putNextEntry(JarEntry(name))
                jar.write(content)
                jar.closeEntry()
            }
        }
    }.toByteArray()

    private fun ecoPlugin(name: String, bundled: Map<String, ByteArray>): EcoPlugin {
        val file = dir.resolve("plugins/$name.jar").toFile()
        file.parentFile.mkdirs()
        FileOutputStream(file).use { it.write(jarBytes(bundled.mapKeys { (path, _) -> "modules/$path" })) }

        return mockk<EcoPlugin>().also { every { it.file } returns file }
    }

    private fun sha256(bytes: ByteArray): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))

    private fun installed(): Map<String, String> = directory.listFiles().orEmpty()
        .associate { it.name to ExtensionManifest.read(it).version }

    private fun load(
        plugins: List<EcoPlugin>,
        verifyShas: Boolean = false,
        requireVerifiedShas: Boolean = false,
        allowCustomModules: Boolean = false,
        verifiedShas: Set<String> = emptySet()
    ) = manager.load(plugins, verifyShas, requireVerifiedShas, allowCustomModules, verifiedShas)

    @Test
    fun `installs newest bundled jar`() {
        load(
            listOf(
                ecoPlugin("EcoEnchants", mapOf("es.jar" to module(id = "effects-system", version = "1.2.3"))),
                ecoPlugin("Talismans", mapOf("es.jar" to module(id = "effects-system", version = "1.2.2"))),
                ecoPlugin("EcoCollections", mapOf("leaderboards.jar" to module(id = "leaderboards", version = "1.0.0")))
            )
        )

        assertEquals(
            mapOf("effects-system-1.2.3.jar" to "1.2.3", "leaderboards-1.0.0.jar" to "1.0.0"),
            installed()
        )
    }

    @Test
    fun `replaces older installed jar`() {
        directory.mkdirs()
        File(directory, "effects-system-1.0.0.jar").writeBytes(module(id = "effects-system", version = "1.0.0"))

        load(listOf(ecoPlugin("EcoEnchants", mapOf("es.jar" to module(id = "effects-system", version = "1.2.3")))))

        assertEquals(mapOf("effects-system-1.2.3.jar" to "1.2.3"), installed())
    }

    @Test
    fun `keeps newer installed jar`() {
        directory.mkdirs()
        File(directory, "es.jar").writeBytes(module(id = "effects-system", version = "2.0.0"))

        load(listOf(ecoPlugin("EcoEnchants", mapOf("es.jar" to module(id = "effects-system", version = "1.2.3")))))

        assertEquals(mapOf("es.jar" to "2.0.0"), installed())
    }

    @Test
    fun `skips jars without a manifest`() {
        load(listOf(ecoPlugin("EcoEnchants", mapOf("broken.jar" to jarBytes(emptyMap())))))

        assertEquals(emptyMap<String, String>(), installed())
    }

    @Test
    fun `required shas skip unverified`() {
        val verified = module(id = "effects-system", version = "1.2.3")

        load(
            listOf(
                ecoPlugin("EcoEnchants", mapOf("es.jar" to verified)),
                ecoPlugin("Custom", mapOf("bob.jar" to module(id = "bob", version = "1")))
            ),
            verifyShas = true,
            requireVerifiedShas = true,
            allowCustomModules = true,
            verifiedShas = setOf(sha256(verified))
        )

        assertEquals(mapOf("effects-system-1.2.3.jar" to "1.2.3"), installed())
    }

    @Test
    fun `skipped jar records its reason`() {
        val owner = mockk<EcoPlugin>(relaxed = true).also { every { it.logger } returns logger.logger }

        ModulesManager(owner, directory, verifiedModules).load(
            plugins = listOf(ecoPlugin("EcoEnchants", mapOf("shops.jar" to module(id = "shops", version = "1")))),
            verifyShas = true,
            requireVerifiedShas = true,
            allowCustomModules = false,
            verifiedShas = emptySet()
        )

        verify { owner.modules.markUnavailable(id = "shops", reason = "SHA-256 not verified") }
    }

    @Test
    fun `unverified jars can load`() {
        load(
            listOf(ecoPlugin("Custom", mapOf("bob.jar" to module(id = "bob", version = "1")))),
            verifyShas = true,
            allowCustomModules = true
        )

        assertEquals(mapOf("bob-1.jar" to "1"), installed())
    }

    @Test
    fun `custom jars skip if disallowed`() {
        load(listOf(ecoPlugin("Custom", mapOf("bob.jar" to module(id = "bob", version = "1")))), verifyShas = true)

        assertEquals(emptyMap<String, String>(), installed())
    }

    @Test
    fun `load reads all plugin jars`() {
        val verified = module(id = "effects-system", version = "3")
        val eco = ecoPlugin("eco", emptyMap())
        ecoPlugin("EcoPets", mapOf("effects-system.jar" to verified))
        ecoPlugin("NotLoadedYet", mapOf("progression.jar" to module(id = "progression", version = "1")))
        val owner = mockk<EcoPlugin>(relaxed = true)
        every { owner.logger } returns logger.logger
        every { owner.file } returns eco.file
        every { owner.configYml.getBoolOrNull("modules.require-verified-shas") } returns false
        every { owner.configYml.getBoolOrNull("modules.verify-shas") } returns true
        every { owner.configYml.getBool("modules.allow-custom-modules") } returns false
        every { verifiedModules.fetch() } returns setOf(sha256(verified))

        ModulesManager(owner, directory, verifiedModules).load()

        assertEquals(mapOf("effects-system-3.jar" to "3"), installed())
    }

    @Test
    fun `no lookup without bundled jars`() {
        val eco = ecoPlugin("eco", emptyMap())
        val owner = mockk<EcoPlugin>(relaxed = true)
        every { owner.logger } returns logger.logger
        every { owner.file } returns eco.file

        ModulesManager(owner, directory, verifiedModules).load()

        verify(exactly = 0) { verifiedModules.fetch() }
    }

    private fun loadBuilt(built: ByteArray, vararg bundled: ByteArray) {
        val eco = ecoPlugin("eco", emptyMap())
        bundled.forEachIndexed { index, jar -> ecoPlugin("Plugin$index", mapOf("menus.jar" to jar)) }
        val owner = mockk<EcoPlugin>(relaxed = true)
        every { owner.logger } returns logger.logger
        every { owner.file } returns eco.file
        every { owner.configYml.getBoolOrNull(any()) } returns true

        ModulesManager(owner, directory, verifiedModules, setOf(sha256(built))).load()
    }

    private fun variant(version: String, content: String): ByteArray = jarBytes(
        mapOf(
            ExtensionManifest.FILE_NAME to "id: menus\nmain: com.example.Main\nversion: $version\n".toByteArray(),
            "content.txt" to content.toByteArray()
        )
    )

    private fun installedShas(): List<String> = directory.listFiles().orEmpty().map { sha256(it.readBytes()) }

    @Test
    fun `built module needs no lookup`() {
        val built = variant(version = "7", content = "local")

        loadBuilt(built, built)

        assertEquals(listOf(sha256(built)), installedShas())
        verify(exactly = 0) { verifiedModules.fetch() }
    }

    @Test
    fun `dev label is not trusted`() {
        every { verifiedModules.fetch() } returns emptySet()

        loadBuilt(variant(version = "7", content = "local"), variant(version = "99-DEV", content = "tampered"))

        assertEquals(emptyList<String>(), installedShas())
    }

    @Test
    fun `built module wins a tie`() {
        val built = variant(version = "7", content = "local")

        loadBuilt(built, variant(version = "7", content = "published"), built)

        assertEquals(listOf(sha256(built)), installedShas())
    }

    @Test
    fun `release beats built dev module`() {
        val release = variant(version = "7", content = "published")
        val built = variant(version = "6-dev", content = "local")
        every { verifiedModules.fetch() } returns setOf(sha256(release))

        loadBuilt(built, built, release)

        assertEquals(listOf(sha256(release)), installedShas())
    }

    @Test
    fun `rebuilt module is reinstalled`() {
        val built = variant(version = "7", content = "new")
        directory.mkdirs()
        File(directory, "old-name.jar").writeBytes(variant(version = "7", content = "old"))

        loadBuilt(built, built)

        assertEquals(listOf(sha256(built)), installedShas())
    }
}
