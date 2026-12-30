package wiki.ecohub.modules.recipe.workstation

import org.bukkit.inventory.ItemStack

/**
 * Builds smithing results with Paper's data component API. Kept out of [WorkstationRecipeListener],
 * whose methods Bukkit reads when registering it, so Spigot never sees a Paper type there.
 */
internal object PaperSmithing {
    /** [base] turned into [output]'s type and amount, with the data components [output] overrides. */
    fun result(base: ItemStack, output: ItemStack): ItemStack =
        base.withType(output.type).apply {
            amount = output.amount
            copyDataFrom(output) { output.isDataOverridden(it) }
        }
}
