package wiki.ecohub.game.block

import org.bukkit.Axis
import org.bukkit.block.data.Ageable
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.Levelled
import org.bukkit.block.data.Orientable

/**
 * If this block has an age, such as crops.
 */
val BlockData.isAgeable: Boolean
    get() = this is Ageable

/**
 * The age of this block, or null if it is not ageable.
 */
val BlockData.age: Int?
    get() = (this as? Ageable)?.age

/**
 * The fully grown age of this block, or null if it is not ageable.
 */
val BlockData.maximumAge: Int?
    get() = (this as? Ageable)?.maximumAge

/**
 * Set the age, doing nothing if this block is not ageable.
 */
fun BlockData.setAge(age: Int) {
    (this as? Ageable)?.age = age
}

/**
 * The level of this block, such as a liquid or cauldron, or null if it is not levelled.
 */
val BlockData.level: Int?
    get() = (this as? Levelled)?.level

/**
 * Set the level, doing nothing if this block is not levelled.
 */
fun BlockData.setLevel(level: Int) {
    (this as? Levelled)?.level = level
}

/**
 * If this block is ageable and fully grown.
 */
val BlockData.isFullyGrown: Boolean
    get() {
        val age = age ?: return false
        return age >= (maximumAge ?: return false)
    }

/**
 * The axis this block is aligned along, such as a log, or null if it is not orientable.
 */
val BlockData.axis: Axis?
    get() = (this as? Orientable)?.axis

/**
 * Set the axis, doing nothing if this block is not orientable or can't align along [axis].
 */
fun BlockData.setAxis(axis: Axis) {
    val orientable = this as? Orientable ?: return
    if (axis in orientable.axes) {
        orientable.axis = axis
    }
}
