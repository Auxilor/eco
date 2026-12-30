package wiki.ecohub.ui.display.lore

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayProperties

/**
 * Finds display modules that still use the item-mutating display methods.
 */
internal object LegacyDisplayModules {
    /**
     * If each module class overrides a legacy display method.
     */
    private val OVERRIDES_LEGACY_DISPLAY = object : ClassValue<Boolean>() {
        override fun computeValue(type: Class<*>): Boolean {
            return overrides(type, ItemStack::class.java, Array<Any>::class.java)
                    || overrides(type, ItemStack::class.java, Player::class.java, Array<Any>::class.java)
                    || overrides(type, ItemStack::class.java, Player::class.java, DisplayProperties::class.java, Array<Any>::class.java)
        }
    }

    /**
     * If a module overrides any of the legacy display methods.
     *
     * @param module The module.
     * @return If the module is a legacy module.
     */
    @JvmStatic
    fun overridesLegacyDisplay(module: DisplayModule): Boolean = OVERRIDES_LEGACY_DISPLAY[module.javaClass]

    private fun overrides(
        type: Class<*>,
        vararg parameters: Class<*>
    ): Boolean {
        return try {
            type.getMethod("display", *parameters).declaringClass != DisplayModule::class.java
        } catch (_: NoSuchMethodException) {
            false
        }
    }
}
