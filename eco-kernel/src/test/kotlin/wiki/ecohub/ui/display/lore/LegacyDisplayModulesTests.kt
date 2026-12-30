package wiki.ecohub.ui.display.lore

import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule

class LegacyDisplayModulesTests {
    private val plugin = mockk<EcoPlugin>(relaxed = true)

    @Test
    @DisplayName("a module overriding an old display method is legacy")
    fun `module overriding old display`() {
        val module = object : DisplayModule(plugin, 100) {
            override fun display(itemStack: ItemStack, player: Player?, args: Array<out Any>)= Unit
        }

        assertTrue(LegacyDisplayModules.overridesLegacyDisplay(module))
    }

    @Test
    @DisplayName("a module overriding only the context method is not legacy")
    fun `module overriding only context`() {
        val module = object : DisplayModule(plugin, 100) {
            override fun display(context: DisplayContext)= Unit
        }

        assertFalse(LegacyDisplayModules.overridesLegacyDisplay(module))
    }
}
