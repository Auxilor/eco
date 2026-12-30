package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.file.EcoLoadableConfig
import wiki.ecohub.config.file.EcoUpdatableConfig
import wiki.ecohub.config.lang.LangOverrides
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.core.plugin.PluginLike
import java.io.File
import java.nio.file.Path

class LangConfigOverridesTests {
    private val base = mapOf(
        "gui" to mapOf(
            "close" to mapOf("name" to "&cClose", "item" to "barrier"),
            "info" to mapOf("lore" to listOf("one", "two"))
        ),
        "enabled" to true
    )

    private val german = EcoConfigSection(
        ConfigType.YAML,
        mapOf(
            "gui" to mapOf(
                "close" to mapOf("name" to "&cSchließen"),
                "info" to mapOf("lore" to listOf("eins"))
            )
        )
    )

    private fun overridden() = EcoConfigSection(ConfigType.YAML, base).apply { setOverrides(german) }

    @Test
    fun `override reads language value`() {
        assertEquals("&cSchließen", overridden().getString("gui.close.name"))
    }

    @Test
    fun `override reads via subsection`() {
        assertEquals("&cSchließen", overridden().getSubsection("gui").getSubsection("close").getString("name"))
    }

    @Test
    fun `missing path reads config`() {
        val config = overridden()
        assertEquals("barrier", config.getString("gui.close.item"))
        assertEquals(true, config.getBool("enabled"))
    }

    @Test
    fun `a list is overridden whole`() {
        assertEquals(listOf("eins"), overridden().getStrings("gui.info.lore"))
    }

    @Test
    fun `overrides are not written out`() {
        assertFalse(overridden().toPlaintext().contains("Schließen"))
    }

    @Test
    fun `overrides survive a reload`() {
        val config = overridden()
        config.init(values = base, injections = emptyMap())
        assertEquals("&cSchließen", config.getString("gui.close.name"))
    }

    @Test
    fun `clearing restores config value`() {
        val config = overridden()
        config.setOverrides(null)
        assertEquals("&cClose", config.getString("gui.close.name"))
    }

    @Test
    fun `apply skips folder configs`(@TempDir dir: Path) {
        val plugin = pluginIn(dir, CapturingLogger().logger)
        File(dir.toFile(), "config.yml").writeText("gui:\n  close:\n    name: \"&cClose\"\n")
        File(dir.toFile(), "pets").mkdirs()
        File(dir.toFile(), "pets/config.yml").writeText("gui:\n  close:\n    name: \"&cClose\"\n")

        val root = rootConfig(plugin)
        val folder = EcoLoadableConfig(ConfigType.YAML, "config", plugin, "pets/", javaClass, true)
        val lang = EcoConfigSection(ConfigType.YAML, mapOf("configs" to mapOf("config" to german.toMap())))

        LangOverrides.apply(lang, listOf(root, folder))

        assertEquals("&cSchließen", root.getString("gui.close.name"))
        assertEquals("&cClose", folder.getString("gui.close.name"))
    }

    @Test
    fun `no overrides changes nothing`(@TempDir dir: Path) {
        val plugin = pluginIn(dir, CapturingLogger().logger)
        File(dir.toFile(), "config.yml").writeText("gui:\n  close:\n    name: \"&cClose\"\n")
        val root = rootConfig(plugin)

        LangOverrides.apply(EcoConfigSection(ConfigType.YAML, mapOf("configs" to mapOf("config" to german.toMap()))), listOf(root))
        LangOverrides.apply(EcoConfigSection(ConfigType.YAML), listOf(root))

        assertEquals("&cClose", root.getString("gui.close.name"))
    }

    private fun rootConfig(plugin: PluginLike) = EcoUpdatableConfig(
        type = ConfigType.YAML,
        configName = "config",
        plugin = plugin,
        subDirectoryPath = "",
        source = javaClass,
        removeUnused = false,
        requiresChangesToSave = true
    )
}
