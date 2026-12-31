package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.Sound
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.sound.SoundUtils
import java.util.function.Predicate

/**
 * Use item.
 *
 * @property item      The item.
 * @property sound     The sound to play on use.
 * @property condition The condition when to use the item.
 */
data class EntityGoalUseItem(
    val item: ItemStack,
    val sound: Sound,
    val condition: Predicate<LivingEntity>
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalUseItem>(NamespacedKey.minecraft("use_item")) {
        override val description = "Allows an entity to use an item."

        override val arguments = arguments {
            require(
                name = "item",
                message = "You must specify the item!",
                description = "The item to use.",
                type = ArgType.ITEM,
                example = "apple"
            )
            require(
                name = "sound",
                message = "You must specify the sound!",
                description = "The sound to play on use.",
                type = ArgType.SOUND,
                example = "item_totem_use"
            )
            require(
                name = "condition",
                message = "You must specify the condition!",
                description = "An entity lookup string that the entity must match to use the item, e.g. to require a certain amount of health.",
                type = ArgType.ENTITY,
                example = "zombie health:10"
            )
        }

        override fun create(config: Config): EntityGoalUseItem? {
            val filter = Entities.lookup(config.getString("condition"))

            val sound = SoundUtils.getSound(config.getString("sound"))

            if (sound == null) {
                return null
            }

            return EntityGoalUseItem(
                Items.lookup(config.getString("item")).getItem(),
                sound,
                filter::matches
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalUseItem> = Deserializer()
    }
}
