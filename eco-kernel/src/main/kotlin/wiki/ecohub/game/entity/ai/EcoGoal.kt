package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob

/**
 * Something a mob of type [T] can do or decide, ordered against its other goals by priority.
 */
interface EcoGoal<in T : Mob> {
    /**
     * The namespaced key of this goal, such as `minecraft:melee_attack`.
     */
    val key: String
}

/**
 * A goal that controls how a mob moves, looks or acts.
 */
interface EcoEntityGoal<in T : Mob> : EcoGoal<T>

/**
 * A goal that chooses what a mob attacks.
 */
interface EcoTargetGoal<in T : Mob> : EcoGoal<T>
