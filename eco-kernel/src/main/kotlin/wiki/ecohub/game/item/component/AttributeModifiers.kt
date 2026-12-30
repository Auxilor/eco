package wiki.ecohub.game.item.component

import org.bukkit.attribute.AttributeModifier

/**
 * The namespaced key of this modifier, such as `myplugin:bonus_health`.
 */
val AttributeModifier.keyString: String
    get() = key.toString()

/**
 * The key without its namespace, such as `bonus_health`.
 */
val AttributeModifier.keyPath: String
    get() = keyString.substringAfter(':')
