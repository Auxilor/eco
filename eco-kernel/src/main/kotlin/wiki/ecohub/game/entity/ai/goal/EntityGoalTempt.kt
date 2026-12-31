package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Allows an entity to be tempted by a set item.
 *
 * @property speed       The speed at which the entity follows the item.
 * @property items       The items that the entity will be attracted by.
 * @property canBeScared If the entity can be scared and lose track of the item.
 */
data class EntityGoalTempt(
    val speed: Double,
    val items: Collection<TestableItem>,
    val canBeScared: Boolean
) : EntityGoal<Mob> {
    /**
     * Create a new entity goal.
     *
     * @param speed       The speed at which the entity follows the item.
     * @param item        The item that the entity will be attracted by.
     * @param canBeScared If the entity can be scared and lose track of the item.
     */
    constructor(
        speed: Double,
        item: TestableItem,
        canBeScared: Boolean
    ) : this(speed, listOf(item), canBeScared)

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalTempt>(NamespacedKey.minecraft("tempt")) {
        override val description = "Allows an entity to be tempted by an item."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which the entity follows the item.",
                type = ArgType.DOUBLE,
                example = "0.8"
            )
            require(
                name = "items",
                message = "You must specify the items!",
                description = "The items that the entity is tempted by.",
                type = ArgType.ITEM_LIST,
                example = listOf("ecoitems:dark_blade", "diamond 16")
            )
            require(
                name = "canBeScared",
                message = "You must specify if the entity can be scared and lose track of the item!",
                description = "If the entity can be scared and lose track of the item.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
        }

        override fun create(config: Config): EntityGoalTempt {
            val items = config.getStrings("items")
                .map(Items::lookup)
                .filter { it !is EmptyTestableItem }

            return EntityGoalTempt(
                config.getDouble("speed"),
                items,
                config.getBool("canBeScared")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalTempt> = Deserializer()
    }
}
