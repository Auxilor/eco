package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.Sound
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.EntityGoal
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
    private class Deserializer : KeyedDeserializer<EntityGoalUseItem> {
        override fun deserialize(config: Config): EntityGoalUseItem? {
            if (!(config.has("item") && config.has("sound") && config.has("condition"))) {
                return null
            }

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

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("use_item")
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
