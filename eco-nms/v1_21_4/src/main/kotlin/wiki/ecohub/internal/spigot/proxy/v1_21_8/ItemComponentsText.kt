package wiki.ecohub.internal.spigot.proxy.v1_21_8

import com.google.gson.Gson
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents

private val gson = Gson()

/**
 * The plain value to parse for this component.
 *
 * 1.21.4 copy: before 1.21.5, item names and lore hold their text as a JSON string, so text given
 * as an object or plain string is written as JSON.
 */
internal fun DataComponentType<*>.textValueToParse(value: Any?): Any? = when {
    isFlatText -> value.toJsonText()
    this === DataComponents.LORE -> (value as? List<*>)?.map { it.toJsonText() } ?: value
    else -> value
}

/**
 * The plain value read back from this component, as [textValueToParse] takes it.
 *
 * 1.21.4 copy: the JSON text in item names and lore is read back as a text object.
 */
internal fun DataComponentType<*>.textValueRead(value: Any?): Any? = when {
    isFlatText -> value.fromJsonText()
    this === DataComponents.LORE -> (value as? List<*>)?.map { it.fromJsonText() } ?: value
    else -> value
}

// Matched by type: these components cache their encoding, so codec() is a wrapper, not the flat codec itself.
private val DataComponentType<*>.isFlatText: Boolean
    get() = this === DataComponents.ITEM_NAME || this === DataComponents.CUSTOM_NAME

private fun Any?.toJsonText(): Any? = this?.let(gson::toJson)

private fun Any?.fromJsonText(): Any? = if (this is String) gson.fromJson(this, Any::class.java) else this
