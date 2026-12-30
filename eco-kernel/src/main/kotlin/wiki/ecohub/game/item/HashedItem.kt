package wiki.ecohub.game.item

import org.bukkit.inventory.ItemStack

/**
 * An item and its [FastItemStack] hash.
 *
 * @constructor Create new hashed item.
 * @property item The item.
 * @property hash The hash.
 */
class HashedItem private constructor(
    /**
     * The item.
     */
    val item: ItemStack,

    /**
     * The hash.
     */
    val hash: Int
) {
    /**
     * Kotlin destructuring support.
     *
     * @return The ItemStack.
     */
    operator fun component1(): ItemStack = this.item

    /**
     * Kotlin destructuring support.
     *
     * @return The hash.
     */
    operator fun component2(): Int = this.hash

    override fun hashCode(): Int = this.hash

    override fun equals(other: Any?): Boolean {
        if (other !is HashedItem) {
            return false
        }

        return other.hash == this.hash
    }

    /**
     * Factory for hashed items.
     */
    companion object {
        /**
         * Hashed item from an item.
         *
         * @param item The item.
         * @return The hashed item.
         */
        @JvmStatic
        fun from(item: ItemStack): HashedItem = HashedItem(item, FastItemStack.wrap(item).hashCode())

        /**
         * Hashed item from an item and a precomputed hash.
         *
         * Used where the hash identifies a different version of the item to the one being stored,
         * for example when caching a modified item against the hash of the item it was made from.
         *
         * @param item The item.
         * @param hash The hash.
         * @return The hashed item.
         */
        @JvmStatic
        fun from(
            item: ItemStack,
            hash: Int
        ): HashedItem = HashedItem(item, hash)

        /**
         * Hashed item from a fast item stack.
         *
         * @param item The item.
         * @return The hashed item.
         */
        @JvmStatic
        fun from(item: FastItemStack): HashedItem = HashedItem(item.unwrap(), item.hashCode())
    }
}
