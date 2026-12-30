package wiki.ecohub.game.item

import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.builder.SkullUtils

/**
 * Merge the other ItemMeta onto the receiver, returning the receiver.
 *
 * @see Items.mergeFrom
 */
fun ItemMeta.mergeFrom(other: ItemMeta): ItemMeta =
    Items.mergeFrom(from = other, to = this)

/**
 * The base64-encoded texture of this skull meta.
 *
 * Null when the skull has no texture. Assigning null is a no-op: it does not clear an existing
 * texture, so the value read back may differ from the value assigned.
 *
 * @see SkullUtils.getSkullTexture
 * @see SkullUtils.setSkullTexture
 */
var SkullMeta.texture: String?
    get() = SkullUtils.getSkullTexture(this)
    set(value) {
        if (value != null) {
            SkullUtils.setSkullTexture(this, value)
        }
    }

/**
 * If the server has the custom model data component added in 1.21.4. Older servers only have
 * the single number.
 */
private val hasModelDataComponent: Boolean
    get() = Prerequisite.hasVersion(major = 1, minor = 21, patch = 4).isMet

/**
 * If this meta sets custom model data, on any supported version: any part of the component on
 * 1.21.4 and newer, or the number before 1.21.4.
 */
fun ItemMeta.hasAnyModelData(): Boolean = when {
    Prerequisite.hasVersion(major = 1, minor = 21, patch = 5).isMet -> hasCustomModelDataComponent()
    hasModelDataComponent -> customModelDataComponent.run {
        floats.isNotEmpty() || flags.isNotEmpty() || strings.isNotEmpty() || colors.isNotEmpty()
    }
    else -> hasCustomModelData()
}

/**
 * Copy the custom model data [from] sets onto this meta, on any supported version. Does nothing
 * if [from] sets none.
 */
fun ItemMeta.copyModelDataFrom(from: ItemMeta) {
    if (!from.hasAnyModelData()) {
        return
    }

    if (hasModelDataComponent) {
        setCustomModelDataComponent(from.customModelDataComponent)
    } else {
        setCustomModelData(from.customModelData)
    }
}

/**
 * Remove any custom model data from this meta, on any supported version.
 */
fun ItemMeta.removeModelData() {
    if (hasModelDataComponent) {
        setCustomModelDataComponent(null)
    } else {
        setCustomModelData(null)
    }
}
