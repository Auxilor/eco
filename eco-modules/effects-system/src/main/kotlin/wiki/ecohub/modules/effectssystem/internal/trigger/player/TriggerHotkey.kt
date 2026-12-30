package wiki.ecohub.modules.effectssystem.internal.trigger.player

import wiki.ecohub.rules.trigger.Hotkey
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerOption
import wiki.ecohub.rules.trigger.TriggerOptions
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * `hotkey_<key>` and `shift_hotkey_<key>`, fired by [HotkeyListener].
 *
 * `hotkey_<key>` only fires while the player is not sneaking, and `shift_hotkey_<key>` only
 * while they are, so the two never overlap. Each is enabled by its own [option].
 *
 * @param id The trigger id.
 * @property hotkey The key that fires this trigger.
 * @property isSneaking If this trigger fires only while sneaking, rather than only while not.
 */
abstract class TriggerHotkey(
    id: String,
    val hotkey: Hotkey,
    val isSneaking: Boolean
) : Trigger(id) {
    override val option: TriggerOption = TriggerOptions.create("triggers.hotkeys.$id.enabled")

    /**
     * Every hotkey trigger, and lookups for them.
     */
    companion object {
        /**
         * One trigger for each hotkey, without and with sneaking.
         */
        val values: List<TriggerHotkey> = Hotkey.entries.flatMap { hotkey ->
            listOf(TriggerNormalHotkey(hotkey), TriggerShiftHotkey(hotkey))
        }

        /**
         * The trigger for [hotkey] pressed while [isSneaking] or not.
         */
        fun from(hotkey: Hotkey, isSneaking: Boolean): TriggerHotkey =
            values.first { it.hotkey == hotkey && it.isSneaking == isSneaking }

        /**
         * If the trigger for [hotkey] is enabled with or without sneaking.
         */
        fun isAnyEnabled(hotkey: Hotkey): Boolean =
            from(hotkey, false).option.isEnabled || from(hotkey, true).option.isEnabled
    }
}

/**
 * `hotkey_<key>`: fires when [hotkey] is pressed while the player is not sneaking.
 *
 * @param hotkey The key.
 */
class TriggerNormalHotkey internal constructor(
    hotkey: Hotkey
) : TriggerHotkey("hotkey_${hotkey.id}", hotkey, false) {
    override val description = "Fires when the player presses a hotkey while not sneaking."

    override val categories = setOf("hotkey")

    override val additionalInfo = listOf(
        "Replace <value> with the key: swap_hands (F by default), 1 to 9 (the hotbar keys), drop (Q by default, outside of an inventory) or advancements (L by default, opens the advancements screen).",
        "Requires triggers.hotkeys.hotkey_<key>.enabled to be set to true in eco's config.yml.",
        "While enabled, the key's normal action is always cancelled for every player who is not sneaking.",
        "The hotbar keys also fire when scrolling onto the slot, as the server cannot tell a number key apart from the scroll wheel.",
        "For drop, drops made by clicking in an inventory are ignored. This is detected on a best-effort basis.",
        "For advancements, the key is detected from the packet the client sends when the screen opens, so a modified client can skip it. Switching tabs while the screen is open does not fire it again."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item in the player's main hand for swap_hands and advancements, the item in the hotbar slot for 1 to 9, or the item that was dropped for drop."
    )

    override val parameters = setOfNotNull(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT.takeIf { hotkey.hasEvent },
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )
}

/**
 * `shift_hotkey_<key>`: fires when [hotkey] is pressed while the player is sneaking.
 *
 * @param hotkey The key.
 */
class TriggerShiftHotkey internal constructor(
    hotkey: Hotkey
) : TriggerHotkey("shift_hotkey_${hotkey.id}", hotkey, true) {
    override val description = "Fires when the player presses a hotkey while sneaking."

    override val categories = setOf("hotkey")

    override val additionalInfo = listOf(
        "Replace <value> with the key: swap_hands (F by default), 1 to 9 (the hotbar keys), drop (Q by default, outside of an inventory) or advancements (L by default, opens the advancements screen).",
        "Requires triggers.hotkeys.shift_hotkey_<key>.enabled to be set to true in eco's config.yml.",
        "While enabled, the key's normal action is always cancelled for every player who is sneaking.",
        "The hotbar keys also fire when scrolling onto the slot, as the server cannot tell a number key apart from the scroll wheel.",
        "For drop, drops made by clicking in an inventory are ignored. This is detected on a best-effort basis.",
        "For advancements, the key is detected from the packet the client sends when the screen opens, so a modified client can skip it. Switching tabs while the screen is open does not fire it again."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item in the player's main hand for swap_hands and advancements, the item in the hotbar slot for 1 to 9, or the item that was dropped for drop."
    )

    override val parameters = setOfNotNull(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT.takeIf { hotkey.hasEvent },
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )
}
