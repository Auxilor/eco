package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.component.DataComponentType

/**
 * The plain value to parse for this component. Item text is stored as text components on this
 * version, so the value is used as it is.
 */
internal fun DataComponentType<*>.textValueToParse(value: Any?): Any? = value

/**
 * The plain value read back from this component, as [textValueToParse] takes it.
 */
internal fun DataComponentType<*>.textValueRead(value: Any?): Any? = value
