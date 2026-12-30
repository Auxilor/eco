package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArgumentsBuilder

/**
 * Add the optional `damage_type` argument.
 *
 * @param default The damage type used when it is not set, or null for none.
 */
internal fun ConfigArgumentsBuilder.damageType(default: String? = null) {
    optional(
        "damage_type",
        description = "A custom damage type ID of your choice, read by the damage_type filter. " +
            "This does not change the damage cause. Has no effect with true_damage.",
        type = ArgType.STRING,
        default = default,
        example = "ice"
    )
}

/**
 * Get the damage type set in this config, or null if there is none.
 */
internal fun Config.getDamageType(): String? = getStringOrNull("damage_type")?.ifBlank { null }
