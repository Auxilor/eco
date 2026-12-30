package wiki.ecohub.rules.trigger



/**
 * A key listened for by the hotkey triggers.
 */
enum class Hotkey(
    /**
     * The ID used in trigger config.
     */
    val id: String,
    /**
     * If pressing the key fires a server event.
     */
    val hasEvent: Boolean = true
) {
    /**
     * The swap hands key.
     */
    SWAP_HANDS("swap_hands"),
    /**
     * Hotbar slot 1.
     */
    SLOT_1("1"),
    /**
     * Hotbar slot 2.
     */
    SLOT_2("2"),
    /**
     * Hotbar slot 3.
     */
    SLOT_3("3"),
    /**
     * Hotbar slot 4.
     */
    SLOT_4("4"),
    /**
     * Hotbar slot 5.
     */
    SLOT_5("5"),
    /**
     * Hotbar slot 6.
     */
    SLOT_6("6"),
    /**
     * Hotbar slot 7.
     */
    SLOT_7("7"),
    /**
     * Hotbar slot 8.
     */
    SLOT_8("8"),
    /**
     * Hotbar slot 9.
     */
    SLOT_9("9"),
    /**
     * The drop key.
     */
    DROP("drop"),
    /**
     * The advancements key, which has no server event.
     */
    ADVANCEMENTS("advancements", hasEvent = false);

    /**
     * Hotkey lookups.
     */
    companion object {
        private val slots = listOf(SLOT_1, SLOT_2, SLOT_3, SLOT_4, SLOT_5, SLOT_6, SLOT_7, SLOT_8, SLOT_9)

        /**
         * The hotbar slot at [index], from 0 to 8.
         */
        fun slot(index: Int): Hotkey? = slots.getOrNull(index)
    }
}
