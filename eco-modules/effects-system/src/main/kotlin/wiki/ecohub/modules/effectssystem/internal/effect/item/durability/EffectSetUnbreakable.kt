package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.ProviderBinding
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Makes an item in a specific slot unbreakable while the effect is active.
 *
 * Reads `value`, `slot` and `persist_on_disable`.
 */
object EffectSetUnbreakable : Effect<NoCompileData>("set_unbreakable") {
    override val description = "Makes an item in a specific slot unbreakable while the effect is active."
    override val categories = setOf("inventory")

    override val providerBinding = ProviderBinding.ITEM

    override val arguments = arguments {
        optional(
            "value",
            description = "Whether to make the item unbreakable (true) or breakable (false).",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "slot",
            description = "The equipment slot to target: holder, mainhand, offhand, helmet, chestplate, leggings, or boots.",
            type = ArgType.STRING,
            default = "holder",
            example = "mainhand"
        )
        optional(
            "persist_on_disable",
            description = "Whether the unbreakable state should remain when the effect is removed.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    private val VALID_SLOTS = setOf("holder", "mainhand", "offhand", "helmet", "chestplate", "leggings", "boots")

    private data class EnabledState(val slot: String, val persistOnDisable: Boolean)
    private val enabledStates = ConcurrentHashMap<UUID, EnabledState>()

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        val slot = config.getStringOrNull("slot")
        if (slot != null && slot.lowercase() !in VALID_SLOTS) {
            context.log(
                this,
                ConfigWarning(param = "slot", message = "Unknown slot '$slot'. Valid values: ${VALID_SLOTS.joinToString()}")
            )
        }
        return NoCompileData
    }

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val value = config.getBoolOrNull("value") != false
        val slot = config.getStringOrNull("slot") ?: "holder"
        val persistOnDisable = config.getBoolOrNull("persist_on_disable") != false

        enabledStates[identifiers.uuid] =EnabledState(slot, persistOnDisable)

        val player = dispatcher.get<Player>()
        val item = resolveItem(slot, player, holder) ?: return
        applyUnbreakable(item, value)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val state = enabledStates.remove(identifiers.uuid) ?: return
        if (state.persistOnDisable) return

        val player = dispatcher.get<Player>()
        val item = resolveItem(state.slot, player, holder) ?: return
        applyUnbreakable(item, false)
    }

    private fun resolveItem(slot: String, player: Player?, holder: ProvidedHolder): ItemStack? {
        val item = when (slot.lowercase()) {
            "holder" -> holder.getProvider<ItemStack>()
            "mainhand" -> player?.getEquippedItem(EquipmentSlot.HAND)
            "offhand" -> player?.getEquippedItem(EquipmentSlot.OFF_HAND)
            "helmet" -> player?.getEquippedItem(EquipmentSlot.HEAD)
            "chestplate" -> player?.getEquippedItem(EquipmentSlot.CHEST)
            "leggings" -> player?.getEquippedItem(EquipmentSlot.LEGS)
            "boots" -> player?.getEquippedItem(EquipmentSlot.FEET)
            else -> null
        }
        return item?.takeIf { !it.type.isAir }
    }

    private fun applyUnbreakable(item: ItemStack, value: Boolean): Boolean {
        val meta = item
        meta.unbreakable = value
        return true
    }
}
