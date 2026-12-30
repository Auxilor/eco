package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.FurnaceRecipe
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropResult
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.ceil
import java.util.Collections

/**
 * Automatically smelts blocks as they are mined, converting drops to their furnace output.
 *
 * Reads `drop_xp`.
 */
object EffectAutosmelt : Effect<NoCompileData>("autosmelt") {
    override val description = "Automatically smelts blocks as they are mined, converting drops to their furnace output."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf("Requires a drop trigger: block_item_drop, entity_item_drop, catch_fish, & shear")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "drop_xp",
            message = "You must specify if xp should be dropped!",
            description = "Whether to drop smelting XP alongside the smelted item.",
            type = ArgType.BOOLEAN
        )
    }

    private val recipes: MutableMap<Material, Pair<Material, Int>> = Collections.synchronizedMap(mutableMapOf())

    private val fortuneMaterials = setOf(
        materialOf("minecraft:gold_ingot"),
        materialOf("minecraft:iron_ingot"),
        materialOf("minecraft:copper_ingot")
    )

    init {
        val iterator = Bukkit.recipeIterator()
        while (iterator.hasNext()) {
            val recipe = iterator.next()
            if (recipe !is FurnaceRecipe) {
                continue
            }
            val xp = ceil(recipe.experience).toInt()
            @Suppress("DEPRECATION")
            recipes[recipe.input.type] = Pair(recipe.result.type, xp)
        }
    }

    private fun getOutput(input: Material): Pair<Material, Int> {
        return recipes[input] ?: return Pair(input, 0)
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val event = data.event as? EditableDropEvent
        val item = data.item

        if (event != null && player != null) {
            handleEvent(player, event, config)
            return true
        } else {
            if (item != null) {
                handleItem(item)
                return true
            }
        }

        return false
    }

    private fun handleEvent(player: Player, event: EditableDropEvent, config: Config) {
        val fortune = FastItemStack.wrap(player.inventory.getItem(EquipmentSlot.HAND))
            .getEnchantmentLevel(checkNotNull(getEnchantment("fortune")), false)

        event.addModifier { drop ->
            val input = drop.type
            var (type, xp) = getOutput(input)
            @Suppress("DEPRECATION")
            drop.type = type

            if (fortune > 0 && input != type && isFortuneDrop(drop, type, event)) {
                xp++
            }

            if (!config.getBool("drop_xp")) {
                xp = 0
            }

            DropResult(drop, xp)
        }
    }

    private fun isFortuneDrop(drop: ItemStack, type: Material, event: EditableDropEvent): Boolean =
        drop.maxStackSize > 1 && event.cause == DropCause.BLOCK && type in fortuneMaterials

    private fun handleItem(item: ItemStack) {
        val (type, _) = getOutput(item.type)
        @Suppress("DEPRECATION")
        item.type = type
    }
}
