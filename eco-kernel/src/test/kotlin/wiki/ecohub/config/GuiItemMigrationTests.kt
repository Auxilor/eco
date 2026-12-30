package wiki.ecohub.config

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.file.EcoUpdatableConfig
import wiki.ecohub.core.plugin.PluginLike
import java.io.File
import java.nio.file.Path

class GuiItemMigrationTests {
    private fun update(dir: Path, contents: String): Pair<EcoUpdatableConfig, String> {
        val file = File(dir.toFile(), "gui-items.yml")
        file.writeText(contents)

        val plugin = mockk<PluginLike>(relaxed = true).also {
            every { it.getDataFolder() } returns dir.toFile()
        }

        val config = EcoUpdatableConfig(
            ConfigType.YAML,
            "gui-items",
            plugin,
            "",
            GuiItemMigrationTests::class.java,
            false,
            false
        )

        return config to file.readText()
    }

    @Test
    fun `inline name moves to name key`(@TempDir dir: Path) {
        val (config, _) = update(dir, "close:\n  item: barrier name:\"&cMy Close\" glint\n")

        assertEquals("barrier glint", config.getString("close.item"))
        assertEquals("&cMy Close", config.getString("close.name"))
    }

    @Test
    fun `direct item moves to item key`(@TempDir dir: Path) {
        val (config, _) = update(dir, "blocked: red_stained_glass_pane name:\"&4Full\"\n")

        assertEquals("red_stained_glass_pane", config.getString("blocked.item"))
        assertEquals("&4Full", config.getString("blocked.name"))
    }

    @Test
    fun `item-inactive moves to states`(@TempDir dir: Path) {
        val (config, _) = update(
            dir,
            """
                next-page:
                  item: spectral_arrow name:"&bOn"
                  item-inactive: black_dye name:"&8Off"
            """.trimIndent() + "\n"
        )

        assertEquals("spectral_arrow", config.getString("next-page.item.active"))
        assertEquals("black_dye", config.getString("next-page.item.inactive"))
        assertEquals("&bOn", config.getString("next-page.name.active"))
        assertEquals("&8Off", config.getString("next-page.name.inactive"))
        assertFalse(config.has("next-page.item-inactive"))
    }

    @Test
    fun `sibling states move to states`(@TempDir dir: Path) {
        val (config, _) = update(
            dir,
            """
                marker:
                  active: lime_dye name:"Yes"
                  inactive: gray_dye
            """.trimIndent() + "\n"
        )

        assertEquals("lime_dye", config.getString("marker.item.active"))
        assertEquals("gray_dye", config.getString("marker.item.inactive"))
        assertEquals("Yes", config.getString("marker.name.active"))
        assertEquals("&cOff", config.getString("marker.name.inactive"))
        assertFalse(config.has("marker.active"))
    }

    @Test
    fun `existing name key wins`(@TempDir dir: Path) {
        val (config, _) = update(dir, "close:\n  item: barrier name:\"Inline\"\n  name: \"Key\"\n")

        assertEquals("barrier", config.getString("close.item"))
        assertEquals("Key", config.getString("close.name"))
    }

    @Test
    fun `list names move to name key`(@TempDir dir: Path) {
        val (config, _) = update(dir, "buttons:\n  - item: dirt name:\"&fMine\"\n    amount: 3\n")

        val button = config.getSubsections("buttons").single()
        assertEquals("dirt", button.getString("item"))
        assertEquals("&fMine", button.getString("name"))
        assertEquals(3, button.getInt("amount"))
    }

    @Test
    fun `current config is unchanged`(@TempDir dir: Path) {
        val text = javaClass.getResource("/gui-items.yml")!!.readText()
        val (_, written) = update(dir, text)

        assertEquals(text, written)
    }

    @Test
    fun `material and icon move to item`(@TempDir dir: Path) {
        val (config, _) = update(dir, "close:\n  material: stone name:\"Mine\"\ninfo:\n  icon: paper\n")

        assertEquals("stone", config.getString("close.item"))
        assertEquals("Mine", config.getString("close.name"))
        assertFalse(config.has("close.material"))
        assertEquals("paper", config.getString("info.item"))
        assertFalse(config.has("info.icon"))
    }

    @Test
    fun `sibling lore moves into item`(@TempDir dir: Path) {
        val (config, _) = update(
            dir,
            """
                bag:
                  blocked-item: pane name:"Full"
                  blocked-item-lore:
                    - "Mine"
                  upgrade:
                    max-item: barrier
                    max-lore:
                      - "Max mine"
            """.trimIndent() + "\n"
        )

        assertEquals(listOf("Mine"), config.getStrings("bag.blocked-item.lore"))
        assertEquals(listOf("Max mine"), config.getStrings("bag.upgrade.max-item.lore"))
        assertFalse(config.has("bag.blocked-item-lore"))
        assertFalse(config.has("bag.upgrade.max-lore"))
    }

    @Test
    fun `name and lore spread to states`(@TempDir dir: Path) {
        val (config, _) = update(
            dir,
            """
                toggle:
                  item: green_dye
                  name: "Custom"
                  lore:
                    - "Mine"
            """.trimIndent() + "\n"
        )

        assertEquals("green_dye", config.getString("toggle.item.active"))
        assertEquals("Custom", config.getString("toggle.name.active"))
        assertEquals("&7Off", config.getString("toggle.name.inactive"))
        assertEquals(listOf("Mine"), config.getStrings("toggle.lore.active"))
        assertEquals(listOf("Mine"), config.getStrings("toggle.lore.inactive"))
    }

    @Test
    fun `item settings section is kept`(@TempDir dir: Path) {
        val (config, _) = update(dir, "settings:\n  item:\n    row: 4\n    column: 5\n")

        assertEquals(4, config.getInt("settings.item.row"))
        assertFalse(config.has("settings.item.active"))
    }

    @Test
    fun `mask items lose inline names`(@TempDir dir: Path) {
        val (config, _) = update(dir, "menu:\n  mask:\n    items:\n      - black_stained_glass_pane name:\" \"\n")

        assertEquals(listOf("black_stained_glass_pane"), config.getStrings("menu.mask.items"))
    }
}
