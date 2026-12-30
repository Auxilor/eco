package wiki.ecohub.rules.holder.slot

import wiki.ecohub.core.registry.Registry

private const val BOOTS_SLOT = 36
private const val LEGGINGS_SLOT = 37
private const val CHESTPLATE_SLOT = 38
private const val HELMET_SLOT = 39
private const val OFFHAND_SLOT = 40

/**
 * The registry of slot types.
 *
 * Unknown numeric IDs create a [NumericSlotType] (armor and offhand numbers map to their named
 * types), and comma-separated IDs create a [CustomCombinedSlotType].
 */
object SlotTypes : Registry<SlotType>() {
    /**
     * Every registered slot type that is not combined, updated on register and remove.
     */
    @Volatile
    lateinit var baseTypes: List<SlotType>
        private set

    /**
     * Implementation notes:
     * - `val idInt = id.toIntOrNull()`: Prevent registering numeric slot types that correspond to armor slots
     */
    override fun get(id: String): SlotType? {
        val existing = super[id]

        if (existing != null) {
            return existing
        }

        val idInt = id.toIntOrNull()
        if (idInt != null) {
            when (idInt) {
                OFFHAND_SLOT -> return SlotTypeOffhand
                BOOTS_SLOT -> return SlotTypeBoots
                LEGGINGS_SLOT -> return SlotTypeLeggings
                CHESTPLATE_SLOT -> return SlotTypeChestplate
                HELMET_SLOT -> return SlotTypeHelmet
            }
        }

        return synchronized(this) {
            super[id] ?: createNew(id)
                ?.apply { register(this) }
        }
    }

    private fun createNew(id: String): SlotType? {
        if (id.contains(",")) {
            return CustomCombinedSlotType(
                id.split(",")
                    .mapNotNull { get(it.trim()) }
            )
        }

        val idInt = id.toIntOrNull()
        if (idInt != null) {
            return NumericSlotType(idInt)
        }

        return null
    }

    override fun onRegister(element: SlotType) {
        baseTypes = values().filter { it !is CombinedSlotType }
    }

    override fun onRemove(element: SlotType) {
        baseTypes = values().filter { it !is CombinedSlotType }
    }

    init {
        register(SlotTypeAny)
        register(SlotTypeArmor)
        register(SlotTypeBoots)
        register(SlotTypeChestplate)
        register(SlotTypeHand)
        register(SlotTypeMainhand)
        register(SlotTypeHands)
        register(SlotTypeHelmet)
        register(SlotTypeLeggings)
        register(SlotTypeOffhand)

        for (slot in 0..OFFHAND_SLOT) {
            get(slot.toString())
        }
    }
}
