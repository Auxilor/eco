package wiki.ecohub.modules.recipe.workstation

import org.bukkit.Material

/**
 * The smelting workstation type for a [SmeltingRecipe].
 */
enum class SmeltingType {
    /**
     * Standard furnace. Default cook time: 200 ticks.
     */
    FURNACE,

    /**
     * Blast furnace; smelts ores twice as fast. Default cook time: 100 ticks.
     */
    BLAST_FURNACE,

    /**
     * Smoker; cooks food twice as fast. Default cook time: 100 ticks.
     */
    SMOKER,

    /**
     * Campfire; slow outdoor cooking. Default cook time: 600 ticks.
     */
    CAMPFIRE;

    /**
     * Smelting types by workstation block.
     */
    companion object {
        private val BY_BLOCK = mapOf(
            Material.FURNACE to FURNACE,
            Material.BLAST_FURNACE to BLAST_FURNACE,
            Material.SMOKER to SMOKER,
            Material.CAMPFIRE to CAMPFIRE,
            Material.SOUL_CAMPFIRE to CAMPFIRE
        )

        /**
         * Get the smelting type of a workstation block.
         *
         * @param block The block type.
         * @return The smelting type, or null if the block is not a smelting workstation.
         */
        @JvmStatic
        fun fromBlock(block: Material): SmeltingType? = BY_BLOCK[block]
    }
}
