@file:JvmName("ItemsExtensions")

package wiki.ecohub.game.item

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataContainer
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.Items.getOrWrap
import wiki.ecohub.game.item.Items.mergeFrom
import wiki.ecohub.game.item.Items.registerTag
import wiki.ecohub.game.item.Items.toLookupString
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.GroupedTestableItems
import wiki.ecohub.game.item.lookup.ItemTag
import wiki.ecohub.game.item.lookup.LookupArgParser
import wiki.ecohub.game.item.lookup.MaterialTestableItem
import wiki.ecohub.game.item.lookup.ModifiedTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookup.TestableStack
import wiki.ecohub.game.item.lookup.UnrestrictedMaterialTestableItem
import wiki.ecohub.game.item.lookup.VanillaItemTag
import wiki.ecohub.game.lookup.TestableRegistry
import wiki.ecohub.game.lookup.vanillaTags
import wiki.ecohub.math.NumberUtils
import java.time.Duration
import java.util.Optional
import java.util.function.Predicate

private const val LEGACY_TOKEN_PARTS = 3

/**
 * Class to manage all custom and vanilla items.
 */
object Items : TestableRegistry<ItemStack, TestableItem, ItemTag, LookupArgParser>(
    { it is EmptyTestableItem },
    { EmptyTestableItem() },
    { GroupedTestableItems(it) }
) {
    /**
     * Cached custom item lookups, using [HashedItem].
     */
    private val CACHE: EcoCache<HashedItem, Optional<TestableItem>> = EcoCache.builder<HashedItem, Optional<TestableItem>>()
        .expireAfterAccess(Duration.ofMinutes(10))
        .build { key -> Optional.ofNullable(findCustom(key.item)) }

    /**
     * Look up several items, leaving out those that do not exist.
     *
     * @param keys The lookup strings.
     * @return The items.
     */
    fun lookupAll(keys: Collection<String>): List<ItemStack> = keys.mapNotNull { key ->
        val item = lookup(key)
        if (item is EmptyTestableItem) null else item.getItem()
    }

    private fun findCustom(itemStack: ItemStack): TestableItem? {
        if (itemStack.isEmptyStack) {
            return null
        }

        var providedKey: NamespacedKey? = null
        for ((registeredKey, item) in customs) {
            if (!item.shouldMarkAsCustom() || !item.matches(itemStack)) {
                continue
            }

            if (registeredKey !in providedKeys) {
                return item
            }

            if (providedKey == null || registeredKey.toString() < providedKey.toString()) {
                providedKey = registeredKey
            }
        }

        return providedKey?.let { customs[it] }
    }

    /**
     * Instance of EmptyTestableItem.
     */
    private val EMPTY_TESTABLE_ITEM: TestableItem = EmptyTestableItem()

    /**
     * Item materials by friendly name (without underscores, etc.)
     */
    private val MATERIALS = FriendlyMaterials()

    /**
     * Turn an ItemStack back into a lookup string.
     *
     * @param itemStack The ItemStack.
     * @return The lookup string.
     */
    @JvmStatic
    fun toLookupString(itemStack: ItemStack?): String {
        if (itemStack == null) {
            return ""
        }

        val tokens = mutableListOf(
            getCustomItem(itemStack)?.run { getKey().toString() }
                ?: findProviderKey(itemStack)
                ?: itemStack.type.keyPath.lowercase()
        )

        if (itemStack.amount > 1) {
            tokens += itemStack.amount.toString()
        }

        tokens += argParsers.mapNotNull { it.serializeBack(itemStack) }

        return tokens.joinToString(" ")
    }

    /**
     * Turn an ItemStack into a lookup string that resolves back to the same item.
     *
     * A custom item is written as its key and amount alone, so it follows later changes
     * to that item. Anything else is written as in [toLookupString], unless that would
     * lose custom data held by the ItemStack, such as data from a plugin with no eco
     * integration. It is then written as SNBT, which matches by value.
     *
     * @param itemStack The ItemStack.
     * @return The lookup string.
     */
    @JvmStatic
    fun toExactLookupString(itemStack: ItemStack): String {
        val registeredKey = CACHE[HashedItem.from(itemStack)]?.orElse(null)?.let(::findRegisteredKey)

        if (registeredKey != null && registeredKey !in providedKeys) {
            return withAmount(registeredKey.toString(), itemStack)
        }

        val key = registeredKey?.toString() ?: findProviderKey(itemStack)
        val lookup = if (key != null) withAmount(key, itemStack) else toLookupString(itemStack)

        return if (ItemCustomData.isKeptBy(lookup, itemStack, argParsers)) lookup else ItemCustomData.toCompactSNBT(itemStack)
    }

    /**
     * Find the key an item is registered under. This isn't always the key from
     * [getOrWrap], which makes up a key for items that aren't a [CustomItem].
     *
     * @param item The registered item.
     * @return The key, or null if the item is no longer registered.
     */
    private fun findRegisteredKey(item: TestableItem): NamespacedKey? =
        customs.entries.firstOrNull { it.value === item }?.key

    private fun withAmount(key: String, itemStack: ItemStack): String =
        if (itemStack.amount > 1) "$key ${itemStack.amount}" else key

    /**
     * Find the lookup key of an ItemStack from the item providers, for items that nothing
     * has looked up yet.
     *
     * @param itemStack The ItemStack.
     * @return The key, or null if no provider has the item.
     */
    private fun findProviderKey(itemStack: ItemStack): String? {
        for (provider in getProviders()) {
            val id = askProvider(provider) { (provider as? ItemProvider)?.getKey(itemStack) } ?: continue
            val key = provider.getNamespace() + ":" + id.lowercase().replace(oldValue = ":", newValue = "__")

            if (lookup(key) !is EmptyTestableItem) {
                return key
            }
        }

        return null
    }

    override fun onProvidedReplaced() {
        CACHE.invalidateAll()
    }

    /**
     * This is the backbone of the entire eco item system.
     *
     * You can look up a TestableItem for any material, custom item,
     * or item in general, and it will return it with any modifiers
     * passed as parameters. This includes stack size (item amount)
     * and enchantments that should be present on the item.
     *
     * If you want to get an ItemStack instance from this, then just call
     * [TestableItem.getItem].
     *
     * The advantages of the testable item system are that there is the inbuilt
     * [TestableItem.matches] - this allows to check if any item
     * is that testable item; which may sound negligible, but actually it allows for
     * much more power and flexibility. For example, you can have an item with an
     * extra metadata tag, extra lore lines, different display name - and it
     * will still work as long as the test passes. This is very important
     * for custom crafting recipes where other plugins may add metadata
     * values or the play may rename the item.
     *
     * A lookup string is a set of space-separated tokens, where a quoted
     * section is treated as a single token (e.g. `name:"My Item"`).
     * The first token selects the base item, and may be any of:
     * - `stone` - a vanilla material; underscores may be omitted and a
     *   trailing `s` is accepted, so `diamond_sword`,
     *   `diamondsword` and `diamondswords` all resolve
     * - `*stone` - the same, but matching the material even if the item
     *   is also a registered custom item
     * - `#tag` - an [ItemTag] registered with [registerTag]
     * - `namespace:key` - a custom item registered under that key, or an item
     *   resolved on demand from the [ItemProvider] registered for that namespace
     *
     * If the second token is an integer, it is used as the stack size. Every remaining
     * token is passed to the registered [LookupArgParser]s as a modifier; these are
     * conventionally of the form `name:value`, for example `sharpness:5`.
     *
     * Whole lookup strings can be combined with segment separators, which must be
     * surrounded by spaces: `a || b` matches either segment, and `a ? b`
     * resolves to the first segment that produces a valid item.
     *
     * The legacy `material:amount` and `namespace:key:amount` formats are
     * still supported, but have been superseded by passing the amount as a second token.
     *
     * If the lookup string begins with `{` it is instead parsed as SNBT.
     *
     * @param key The lookup string.
     * @return The testable item, or an [EmptyTestableItem].
     */
    override fun lookup(key: String): TestableItem {
        if (key.startsWith("{")) {
            return Eco.get().testableItemFromSNBT(key)
        }

        return super.lookup(key)
    }

    /**
     * Implementation notes:
     * - `split.size == 2 -> custom(namespace = split[0], id = split[1]) ?: mate...`: Legacy material:amount, superseded by passing the amount as a second token.
     * - `split.size == 3 -> customs[NamespacedKeyUtils.create(namespace = split...`: Legacy namespace:key:amount, superseded by passing the amount as a second token.
     */
    override fun parse(args: Array<String>): TestableItem {
        if (args.isEmpty()) {
            return EmptyTestableItem()
        }

        val (item, legacyAmount) = parseBase(args[0])

        if (item == null || item is EmptyTestableItem) {
            return EmptyTestableItem()
        }

        val amountToken = args.getOrNull(1)?.toIntOrNull()
        val stackAmount = amountToken ?: legacyAmount

        val example = item.getItem()
        val modifierArgs = args.copyOfRange(fromIndex = if (amountToken != null) 2 else 1, toIndex = args.size)
        val predicates = argParsers.mapNotNull { it.parseArguments(modifierArgs, example) }

        val modified = if (predicates.isEmpty()) {
            item
        } else {
            ModifiedTestableItem(
                handle = item,
                test = Predicate { test -> predicates.all { it.test(test) } },
                example
            )
        }

        return if (stackAmount <= 1) modified else TestableStack(modified, stackAmount)
    }

    private fun parseBase(token: String): Pair<TestableItem?, Int> {
        val split = token.lowercase().split(":")

        return when {
            split[0].startsWith("#") -> tagged(token.substring(1).lowercase()) to 1
            split.size == 1 -> MATERIALS[token]?.let { materialItem(it, token.startsWith("*")) } to 1
            split.size == 2 -> custom(namespace = split[0], id = split[1])?.let { it to 1 } ?: parseMaterialAmount(split)
            split.size == LEGACY_TOKEN_PARTS -> parseCustomAmount(split)
            else -> null to 1
        }
    }

    private fun parseMaterialAmount(split: List<String>): Pair<TestableItem?, Int> {
        val material = materialOrNull(split[0].removePrefix("*").uppercase())
        val amount = split[1].toIntOrNull()

        if (material == null || material.isAir || amount == null) {
            return null to 1
        }

        return materialItem(material, split[0].startsWith("*")) to amount
    }

    private fun parseCustomAmount(split: List<String>): Pair<TestableItem?, Int> {
        val item = keyOrNull(namespace = split[0], id = split[1])?.let { customs[it] }
        val amount = split[2].toIntOrNull()

        return if (item == null || amount == null) null to 1 else item to amount
    }

    private fun materialItem(material: Material, unrestricted: Boolean): TestableItem =
        if (unrestricted) UnrestrictedMaterialTestableItem(material) else MaterialTestableItem(material)

    /**
     * Get a Testable Item from an ItemStack.
     *
     * Will search for registered items first. If there are no matches in the registry,
     * then it will return a [MaterialTestableItem] matching the item type.
     *
     * Does not account for modifiers (arg parser data).
     *
     * @param item The ItemStack.
     * @return The found Testable Item.
     */
    @JvmStatic
    fun getItem(item: ItemStack?): TestableItem {
        if (item == null || item.type.isAir) {
            return EmptyTestableItem()
        }

        return getCustomItem(item)
            ?: customs.values.firstOrNull { it.matches(item) }
            ?: MaterialTestableItem(item.type)
    }

    /**
     * Get if itemStack is a custom item.
     *
     * @param itemStack The itemStack to check.
     * @return If the item is a custom item.
     */
    @JvmStatic
    fun isCustomItem(itemStack: ItemStack?): Boolean = getCustomItem(itemStack) != null

    /**
     * Get custom item from item.
     *
     * @param itemStack The item.
     * @return The custom item, or null if not exists.
     */
    @JvmStatic
    fun getCustomItem(itemStack: ItemStack?): CustomItem? {
        if (itemStack == null) {
            return null
        }

        return CACHE[HashedItem.from(itemStack)]?.map { getOrWrap(it) }?.orElse(null)
    }

    /**
     * Get all registered custom items.
     *
     * @return A set of all items.
     */
    @JvmStatic
    fun getCustomItems(): Set<CustomItem> = customs.values.mapTo(HashSet()) { getOrWrap(it) }

    /**
     * Return a CustomItem instance for a given TestableItem.
     *
     * Used internally since 6.10.0 when the registration moved from [CustomItem]
     * to [TestableItem] for added flexibility.
     *
     * @param item The item.
     * @return The CustomItem.
     */
    @JvmStatic
    fun getOrWrap(item: TestableItem): CustomItem {
        return if (item is CustomItem) {
            item
        } else {
            CustomItem(
                NamespacedKeyUtils.createEcoKey("wrapped_" + NumberUtils.randInt(min = 0, max = 100_000)),
                { item.matches(it) },
                item.getItem()
            )
        }
    }

    /**
     * Convert an array of materials to an array of testable items.
     *
     * @param materials The materials.
     * @return An array of functionally identical testable items.
     */
    @JvmStatic
    fun fromMaterials(vararg materials: Material): Array<TestableItem> = materials.map { MaterialTestableItem(it) }.toTypedArray<TestableItem>()

    /**
     * Convert a collection of materials into a collection of testable items.
     *
     * @param materials The materials.
     * @return A collection of functionally identical testable items.
     */
    @JvmStatic
    fun fromMaterials(materials: Iterable<Material>): Collection<TestableItem> = materials.map(::MaterialTestableItem)

    /**
     * Merge ItemStack onto another ItemStack.
     *
     * Lore and the display name are copied as components, so items keep formatting that
     * legacy text can't represent, and lore lines keep the shape they were written in - which
     * [Display.revert] relies on to identify the
     * lines it added.
     *
     * Implementation notes:
     * - `val fastFrom = FastItemStack.wrap(from)`: The ItemMeta merge copies lore and the display name through legacy strings, as
     *   that's all ItemMeta exposes, so they're copied again here as components.
     *
     * @param from The ItemStack to merge from.
     * @param to   The ItemStack to merge onto.
     * @return The ItemStack, merged (same instance as to).
     */
    @JvmStatic
    fun mergeFrom(
        from: ItemStack,
        to: ItemStack
    ): ItemStack {
        val fromMeta = from.itemMeta ?: return to
        val toMeta = to.itemMeta ?: return to

        to.itemMeta = mergeFrom(from = fromMeta, to = toMeta)
        to.type = from.type
        to.amount = from.amount

        val fastFrom = FastItemStack.wrap(from)
        val fastTo = FastItemStack.wrap(to)

        val lore = fastFrom.getLoreComponents()
        fastTo.setLoreComponents(lore.ifEmpty { null })

        if (fromMeta.hasDisplayName()) {
            fastTo.setDisplayName(fastFrom.getDisplayNameComponent())
        }

        return to
    }

    /**
     * Merge ItemMeta onto other ItemMeta.
     *
     * ItemMeta only exposes lore and display names as legacy strings, so both are
     * round-tripped through legacy text here, which flattens their component tree and
     * discards anything legacy text can't represent. Use
     * [mergeFrom] where the items are available, as that copies
     * them as components instead.
     *
     * @param from The ItemMeta to merge from.
     * @param to   The ItemMeta to merge onto.
     * @return The ItemMeta, merged (same instance as to).
     */
    @JvmStatic
    @Suppress("DEPRECATION")
    fun mergeFrom(
        from: ItemMeta,
        to: ItemMeta
    ): ItemMeta {
        if (from.hasDisplayName()) {
            to.setDisplayName(from.displayName)
        }

        to.lore = from.lore

        for (enchant in to.enchants.keys) {
            to.removeEnchant(enchant)
        }

        for ((enchantment, level) in from.enchants) {
            to.addEnchant(enchantment, level, true)
        }

        if (from.hasCustomModelData()) {
            to.setCustomModelData(from.customModelData)
        } else {
            to.setCustomModelData(null)
        }

        return to
    }

    /**
     * Get the base NBT tag on an item.
     *
     * @param itemStack The ItemStack.
     * @return The base NBT.
     */
    @JvmStatic
    @Deprecated("Items are now component-based.")
    @Suppress("DEPRECATION", "REMOVAL")
    fun getBaseNBT(itemStack: ItemStack): PersistentDataContainer = FastItemStack.wrap(itemStack).getBaseTag()

    /**
     * Set the base NBT tag on an item.
     *
     * @param itemStack The ItemStack.
     * @param container The base NBT tag.
     * @return The ItemStack, modified. Not required to use, as this modifies the instance.
     */
    @JvmStatic
    @Deprecated("Items are now component-based.")
    @Suppress("DEPRECATION", "REMOVAL")
    fun setBaseNBT(
        itemStack: ItemStack,
        container: PersistentDataContainer?
    ): ItemStack = FastItemStack.wrap(itemStack).apply { setBaseTag(container) }.unwrap()

    /**
     * Get item from SNBT.
     *
     * @param snbt The NBT string.
     * @return The ItemStack, or null if invalid.
     */
    @JvmStatic
    fun fromSNBT(snbt: String): ItemStack? = Eco.get().fromSNBT(snbt)

    /**
     * Get if an item is empty.
     *
     * @param itemStack The item.
     * @return If empty.
     */
    @JvmStatic
    fun isEmpty(itemStack: ItemStack?): Boolean = EMPTY_TESTABLE_ITEM.matches(itemStack)

    /**
     * Register every vanilla material tag as an item tag.
     */
    @JvmStatic
    fun registerVanillaTags() {
        for ((name, tag) in vanillaTags(Material::class)) {
            registerTag(VanillaItemTag(name, tag))
        }
    }
}

/** @see Items.matchesAny */
fun Collection<TestableItem>.matches(item: ItemStack): Boolean =
    Items.matchesAny(item, this)

/** @see Items.matchesAny */
fun Collection<TestableItem>.matches(items: Collection<ItemStack>): Boolean =
    Items.matchesAny(items, this)
