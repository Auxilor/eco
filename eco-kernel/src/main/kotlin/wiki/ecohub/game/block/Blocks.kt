@file:JvmName("BlocksExtensions")

package wiki.ecohub.game.block

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.Container
import org.bukkit.block.CreatureSpawner
import org.bukkit.block.data.BlockData
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco
import wiki.ecohub.core.nms.block.BlockDropsProxy
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.data.pdc.getPersistentData
import wiki.ecohub.game.block.Blocks.getCustomBlock
import wiki.ecohub.game.block.Blocks.isCustomBlock
import wiki.ecohub.game.block.Blocks.registerTag
import wiki.ecohub.game.block.lookup.BlockArgParseResult
import wiki.ecohub.game.block.lookup.BlockArgParser
import wiki.ecohub.game.block.lookup.BlockTag
import wiki.ecohub.game.block.lookup.EmptyTestableBlock
import wiki.ecohub.game.block.lookup.GroupedTestableBlocks
import wiki.ecohub.game.block.lookup.MaterialTestableBlock
import wiki.ecohub.game.block.lookup.ModifiedTestableBlock
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.block.lookup.UnrestrictedMaterialTestableBlock
import wiki.ecohub.game.block.lookup.VanillaBlockTag
import wiki.ecohub.game.item.FriendlyMaterials
import wiki.ecohub.game.item.createBlockDataOrNull
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.game.lookup.TestableRegistry
import wiki.ecohub.game.lookup.vanillaTags
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.provider.gameplay.ExternalBiomeService
import wiki.ecohub.rules.holder.BlockDispatcher
import wiki.ecohub.rules.holder.Dispatcher
import java.time.Duration
import java.util.Collections
import java.util.LinkedList
import java.util.Optional

private const val CHUNK_COORDINATE_MASK = 15
private const val HEX_RADIX = 16

/**
 * Class to manage all custom and vanilla blocks.
 */
object Blocks : TestableRegistry<Block, TestableBlock, BlockTag, BlockArgParser>(
    { it is EmptyTestableBlock },
    { EmptyTestableBlock() },
    { GroupedTestableBlocks(it) }
) {
    /**
     * Cached custom block lookups, using [HashedBlock].
     */
    private val CACHE: EcoCache<HashedBlock, Optional<TestableBlock>> =
        EcoCache.builder<HashedBlock, Optional<TestableBlock>>()
            .expireAfterAccess(Duration.ofMinutes(10))
            .build { key ->
                Optional.ofNullable(customs.values.firstOrNull { it.shouldMarkAsCustom() && it.matches(key.block) })
            }

    /**
     * Locations currently being resolved by [getCustomBlock], per thread.
     *
     * A registered block that layers a modifier on top of a plain material (e.g. a note
     * block with a specific instrument) matches via a [MaterialTestableBlock] handle,
     * whose [MaterialTestableBlock.matches] itself calls [isCustomBlock]
     * to exclude locations shadowed by a more specific custom block. Without this guard, that
     * call re-enters the cache computation for the same location, which Caffeine cannot
     * complete and answers with an unusable result.
     */
    private val RESOLVING: ThreadLocal<MutableSet<HashedBlock>> = ThreadLocal.withInitial { Collections.synchronizedSet(HashSet()) }

    /**
     * Instance of EmptyTestableBlock.
     */
    private val EMPTY_TESTABLE_BLOCK: TestableBlock = EmptyTestableBlock()

    /**
     * Block materials by friendly name (without underscores, etc.)
     */
    private val MATERIALS = FriendlyMaterials(Material::isBlock)

    /**
     * Offsets treated as adjacent by [getVein].
     */
    private val VEIN_OFFSETS: List<Triple<Int, Int, Int>> = buildSet {
        for (face in BlockFace.entries) {
            add(Triple(first = face.modX, second = face.modY, third = face.modZ))
        }

        for (x in -1..1) {
            for (y in -1..1) {
                for (z in -1..1) {
                    add(Triple(first = x, second = y, third = z))
                }
            }
        }

        remove(Triple(0, 0, 0))
    }.toList()

    /**
     * Turn a Block back into a lookup string.
     *
     * @param block The Block.
     * @return The lookup string.
     */
    @JvmStatic
    fun toLookupString(block: Block?): String {
        if (block == null) {
            return ""
        }

        return getCustomBlock(block)?.run { getKey().toString() } ?: block.type.keyPath
    }

    /**
     * This is the backbone of the eco block system.
     *
     * You can look up a TestableBlock for any material or custom block,
     * and it will return it.
     *
     * If you want to get a Block instance from this, then just call
     * [TestableBlock.place].
     *
     * A lookup string is a set of space-separated tokens, where a quoted section is
     * treated as a single token. The first token selects the base block, and may be
     * any of:
     * - `stone` - a vanilla block material; underscores may be omitted and a
     *   trailing `s` is accepted, so `oak_log`, `oaklog` and
     *   `oaklogs` all resolve
     * - `*stone` - the same, but matching the material even if the block is
     *   also a registered custom block
     * - `#tag` - a [BlockTag] registered with [registerTag]
     * - `namespace:key` - a custom block registered under that key, or a block
     *   resolved on demand from the [BlockProvider] registered for that namespace
     *
     * Every remaining token is passed to the registered [BlockArgParser]s as a
     * modifier of the block data; these are conventionally of the form `name:value`,
     * for example `age:3`. A [CustomBlock] only takes the modifiers of parsers that
     * know it. Unlike items, there is no stack size token.
     *
     * Whole lookup strings can be combined with segment separators, which must be
     * surrounded by spaces: `a || b` matches either segment, and `a ? b`
     * resolves to the first segment that produces a valid block.
     *
     * @param key The lookup string.
     * @return The testable block, or an [EmptyTestableBlock] if not found.
     */
    override fun lookup(key: String): TestableBlock = super.lookup(key)

    override fun parse(args: Array<String>): TestableBlock {
        if (args.isEmpty()) {
            return EmptyTestableBlock()
        }

        val token = args[0]
        val split = ":".toPattern().split(token.lowercase())

        val block = when {
            token.startsWith("#") -> tagged(token.substring(1))
            split.size == 1 -> MATERIALS[token]?.let {
                if (token.startsWith("*")) UnrestrictedMaterialTestableBlock(it) else MaterialTestableBlock(it)
            }

            split.size == 2 -> custom(namespace = split[0], id = split[1])
            else -> null
        } ?: return EmptyTestableBlock()

        val modifierArgs = args.copyOfRange(fromIndex = 1, toIndex = args.size)
        val parseResults = parseModifiers(block, modifierArgs) ?: return EmptyTestableBlock()

        if (parseResults.isEmpty()) {
            return block
        }

        return ModifiedTestableBlock(
            block,
            { test -> parseResults.all { it.test.test(test) } },
            { location ->
                val placed = block.place(location)

                for (parseResult in parseResults) {
                    parseResult.modifier.accept(placed)
                }

                placed
            }
        )
    }

    /**
     * What the arg parsers make of [args] on [block], or null if its material has no block data.
     */
    private fun parseModifiers(block: TestableBlock, args: Array<String>): List<BlockArgParseResult>? = when (block) {
        is MaterialTestableBlock -> block.getMaterial().createBlockDataOrNull()?.let { blockData ->
            argParsers.mapNotNull { it.parseArguments(args, blockData) }
        }

        is CustomBlock -> argParsers.mapNotNull { it.parseCustomArguments(args, block) }
        else -> emptyList()
    }

    /**
     * Get a Testable Block from a Block.
     *
     * Will search for registered blocks first. If there are no matches in the registry,
     * then it will return a [MaterialTestableBlock] matching the block type.
     *
     * Does not account for modifiers (arg parser data).
     *
     * @param block The Block.
     * @return The found Testable Block.
     */
    @JvmStatic
    fun getBlock(block: Block?): TestableBlock {
        if (block == null || block.type.isAir) {
            return EmptyTestableBlock()
        }

        return getCustomBlock(block)
            ?: customs.values.firstOrNull { it.matches(block) }
            ?: MaterialTestableBlock(block.type)
    }

    /**
     * Get if block is a custom block.
     *
     * @param block The block to check.
     * @return If is custom.
     */
    @JvmStatic
    fun isCustomBlock(block: Block): Boolean = getCustomBlock(block) != null

    /**
     * Get custom block from block.
     *
     * Implementation notes:
     * - `return null`: Already resolving this location on this thread; this is a re-entrant call
     *   made while testing a candidate for a match, so treat it as unshadowed rather
     *   than recursing into the cache.
     *
     * @param block The block.
     * @return The custom block, or null if not exists.
     */
    @JvmStatic
    fun getCustomBlock(block: Block?): CustomBlock? {
        if (block == null) {
            return null
        }

        val hashed = HashedBlock.from(block)
        val resolving = RESOLVING.get()

        if (!resolving.add(hashed)) {
            return null
        }

        try {
            return checkNotNull(CACHE[hashed]).map(::getOrWrap).orElse(null)
        } finally {
            resolving.remove(hashed)
        }
    }

    /**
     * Get all registered custom blocks.
     *
     * @return A set of all blocks.
     */
    @JvmStatic
    fun getCustomBlocks(): Set<CustomBlock> = customs.values.map(::getOrWrap).toSet()

    /**
     * Return a CustomBlock instance for a given TestableBlock.
     *
     * @param block The block.
     * @return The CustomBlock.
     */
    @JvmStatic
    fun getOrWrap(block: TestableBlock): CustomBlock {
        return block as? CustomBlock ?: CustomBlock(
            NamespacedKeyUtils.createEcoKey("wrapped_" + NumberUtils.randInt(min = 0, max = 100_000)),
            block::matches,
            block::place
        )
    }

    /**
     * Convert an array of materials to an array of testable blocks.
     *
     * @param materials The materials.
     * @return An array of functionally identical testable blocks.
     */
    @JvmStatic
    fun fromMaterials(vararg materials: Material): Array<TestableBlock> = fromMaterials(materials.asIterable()).toTypedArray()

    /**
     * Convert a collection of materials into a collection of testable blocks.
     *
     * @param materials The materials.
     * @return A collection of functionally identical testable blocks.
     */
    @JvmStatic
    fun fromMaterials(materials: Iterable<Material>): Collection<TestableBlock> = materials.filter { it.isBlock }.map(::MaterialTestableBlock)

    /**
     * Get the effective hardness of a block, preferring the value reported by
     * the custom block plugin when available.
     *
     * Falls back to [Material.getHardness] when no custom
     * hardness is registered (e.g. vanilla blocks or plugins that don't expose it).
     *
     * @param block The block.
     * @return The hardness, the vanilla material hardness as a fallback, or -1 if the block is null.
     */
    @JvmStatic
    fun hardness(block: Block?): Float {
        if (block == null) {
            return -1f
        }

        val custom = getBlock(block).hardness()
        return if (custom >= 0) custom else block.type.hardness
    }

    /**
     * Get if a block is empty.
     *
     * @param block The block.
     * @return If empty.
     */
    @JvmStatic
    fun isEmpty(block: Block?): Boolean = EMPTY_TESTABLE_BLOCK.matches(block)

    /**
     * Register every vanilla material tag as a block tag.
     */
    @JvmStatic
    fun registerVanillaTags() {
        for ((name, tag) in vanillaTags(Material::class)) {
            registerTag(VanillaBlockTag(name, tag))
        }
    }

    /**
     * Get a set of all blocks in contact with each other of a specific type.
     *
     * The search is a flood fill starting at the given block. Every block touching another at a
     * face, an edge or a corner is adjacent, so diagonally touching blocks are included in the
     * vein. The horizontal offsets of every [BlockFace] value are adjacent as well.
     *
     * On Folia the search stops at the boundary of the calling thread's region, so a vein
     * spanning two regions is returned only in part. Off Folia there is no such bound.
     *
     * Implementation notes:
     * - `if (!Eco.get().isOwnedByCurrentRegion(adjacentBlock.location))`: On Folia a vein can cross a region boundary, and reading a block in
     *   another region is not allowed. Off Folia this is always owned, so the
     *   fill is unbounded exactly as before.
     *
     * @param start         The initial block, which is only included if it matches one of the allowed blocks.
     * @param allowedBlocks A list of all valid [TestableBlock]s.
     * @param limit         The maximum size of vein to return.
     * @return A set of all matching [Block]s, containing at most limit blocks,
     *         or empty if the initial block does not match.
     */
    @JvmStatic
    fun getVein(
        start: Block,
        allowedBlocks: List<TestableBlock>,
        limit: Int
    ): Set<Block> {
        val blocks = HashSet<Block>()
        val toProcess = LinkedList<Block>()

        if (allowedBlocks.any { it.matches(start) }) {
            toProcess.add(start)
        }

        while (toProcess.isNotEmpty() && blocks.size < limit) {
            val currentBlock = toProcess.poll()

            if (currentBlock in blocks) {
                continue
            }

            blocks.add(currentBlock)

            for ((x, y, z) in VEIN_OFFSETS) {
                val adjacentBlock = currentBlock.getRelative(x, y, z)

                if (!Eco.get().isOwnedByCurrentRegion(adjacentBlock.location)) {
                    continue
                }

                if (adjacentBlock !in blocks && allowedBlocks.any { it.matches(adjacentBlock) }) {
                    toProcess.add(adjacentBlock)
                }
            }
        }

        return blocks
    }

    /**
     * Get if a block was placed by a player.
     *
     * This reads a marker stored by eco in the persistent data container of the block's
     * [Chunk], so it only reports blocks placed while eco was tracking them.
     *
     * Markers are keyed by the block's position within its chunk. Markers written by older
     * versions of eco are keyed by the location hash, which several positions can share, and
     * are still read so that blocks placed before the update stay player-placed.
     *
     * @param block The block.
     * @return If placed by a player.
     */
    @JvmStatic
    fun isPlayerPlaced(block: Block): Boolean {
        val chunk = block.chunk

        return chunk.getPersistentData(
            NamespacedKeyUtils.createEcoKey("placed_" + (block.x and CHUNK_COORDINATE_MASK) + "_" + block.y + "_" + (block.z and CHUNK_COORDINATE_MASK)).toString(),
            Int::class
        ) != null || chunk.getPersistentData(
            NamespacedKeyUtils.createEcoKey(Integer.toString(block.location.hashCode(), HEX_RADIX)).toString(),
            Int::class
        ) != null
    }
}

/** @see Blocks.matchesAny */
fun Collection<TestableBlock>.matches(block: Block): Boolean =
    Blocks.matchesAny(block, this)

/** @see Blocks.matchesAny */
fun Collection<TestableBlock>.matches(blocks: Collection<Block>): Boolean =
    Blocks.matchesAny(blocks, this)

/** @see Blocks.toLookupString */
fun Block?.toLookupString(): String =
    Blocks.toLookupString(this)

/** @see Blocks.isEmpty */
@Deprecated("Use Block.isEcoEmpty", ReplaceWith("isEcoEmpty"))
val Block?.isEmpty: Boolean
    get() = Blocks.isEmpty(this)

/** @see Blocks.isEmpty */
val Block?.isEcoEmpty: Boolean
    get() = Blocks.isEmpty(this)

/**
 * If this block was placed by a player.
 *
 * Determined by looking up the block's location in its chunk's persistent data container,
 * so this only holds for blocks tracked by eco's player-placed block registry.
 *
 * @see Blocks.isPlayerPlaced
 */
val Block.isPlayerPlaced: Boolean
    get() = Blocks.isPlayerPlaced(this)

/**
 * Convert a block to a dispatcher.
 */
fun Block.toDispatcher(): Dispatcher<Block> = BlockDispatcher(this)

/**
 * Get Biome name for the location of the block.
 */
val Block.biomeName: String?
    get() = ExternalBiomeService.getBiomeAtLocation(location)

/**
 * The container this block is, such as a chest or brewing stand, or null if it is not one.
 *
 * This is a snapshot of the block state: its inventory is live, but other changes need `update()`.
 */
val Block.container: Container?
    get() = state as? Container

/**
 * The entity type key this block spawns if it is a spawner, such as `minecraft:zombie`, or null.
 */
var Block.spawnerEntityType: String?
    get() = (state as? CreatureSpawner)?.run { spawnedType?.run { key.toString() } }
    set(type) {
        val spawner = state as? CreatureSpawner ?: return
        spawner.spawnedType = type?.let(NamespacedKey::fromString)?.let(Registry.ENTITY_TYPE::get)
        spawner.update()
    }

/**
 * What a block of this data at [location] would drop if broken with no tool, rolled from its
 * loot table without changing the world. Works the same on Paper, Spigot and Folia.
 */
fun BlockData.getDropsAt(location: Location): List<ItemStack> =
    Eco.get().getEcoPlugin().getProxy(BlockDropsProxy::class.java).getDrops(this, location)
