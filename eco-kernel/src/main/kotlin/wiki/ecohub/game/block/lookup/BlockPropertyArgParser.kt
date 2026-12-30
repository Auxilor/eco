package wiki.ecohub.game.block.lookup

import org.bukkit.block.BlockFace
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.type.Wall
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.ui.text.lastParsed

private const val MIN_FACE_PARTS = 3

private val WALL_FACES = setOf(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST)

/**
 * A single block data property parsed from lookup arguments.
 */
fun interface BlockProperty<T : BlockData> {
    /**
     * Parse the property.
     *
     * @param args      The arguments.
     * @param blockData The block data of the base block.
     * @return The parsed property, or null if none of the arguments set it.
     */
    fun parse(args: Array<out String>, blockData: T): ParsedBlockProperty<T>?
}

/**
 * A parsed block data property.
 *
 * @param T The block data type the property applies to.
 * @property test  The test for the block data.
 * @property apply The modifier to apply to the block data.
 */
class ParsedBlockProperty<T : BlockData>(
    val test: (T) -> Boolean,
    val apply: (T) -> Unit
)

/**
 * A block argument parser for one type of block data, made of one or more properties.
 *
 * @param T The block data type this parser handles.
 * @param type       The block data type.
 * @param properties The properties, applied in order.
 */
class BlockPropertyArgParser<T : BlockData>(
    private val type: Class<T>,
    private val properties: List<BlockProperty<T>>
) : BlockArgParser {
    override fun parseArguments(args: Array<out String>, blockData: BlockData): BlockArgParseResult? {
        if (!type.isInstance(blockData)) return null

        val parsed = properties.mapNotNull { it.parse(args, type.cast(blockData)) }

        if (parsed.isEmpty()) return null

        return BlockArgParseResult(
            test = { element ->
                val data = element.blockData
                type.isInstance(data) && parsed.all { property -> property.test(type.cast(data)) }
            },
            modifier = { element ->
                val data = element.blockData
                if (type.isInstance(data)) {
                    parsed.forEach { property -> property.apply(type.cast(data)) }
                    element.setBlockData(data)
                }
            }
        )
    }
}

/**
 * Create a block argument parser for one type of block data.
 *
 * @param T The block data type the parser handles.
 * @param properties The properties, applied in order.
 * @return The parser.
 */
inline fun <reified T : BlockData> blockArgParser(vararg properties: BlockProperty<T>): BlockArgParser =
    blockArgParser(properties.toList())

/**
 * Create a block arg parser from a list of properties.
 *
 * @param T          The block data type the properties apply to.
 * @param properties The properties, applied in order.
 * @return The parser.
 */
inline fun <reified T : BlockData> blockArgParser(properties: List<BlockProperty<T>>): BlockArgParser =
    BlockPropertyArgParser(T::class.java, properties)

/**
 * Create a property from a value parser.
 *
 * @param T The block data type the property applies to.
 * @param V The type of the parsed value.
 * @param parse The value parser.
 * @param get   The getter.
 * @param set   The setter.
 * @return The property.
 */
fun <T : BlockData, V : Any> valueProperty(
    parse: (Array<out String>, T) -> V?,
    get: (T) -> V,
    set: (T, V) -> Unit
): BlockProperty<T> = BlockProperty { args, blockData ->
    parse(args, blockData)?.let { value ->
        ParsedBlockProperty(test = { get(it) == value }, apply = { set(it, value) })
    }
}

/**
 * Create a property set to true by an argument equal to [key].
 */
fun <T : BlockData> flagProperty(
    key: String,
    get: (T) -> Boolean,
    set: (T, Boolean) -> Unit
): BlockProperty<T> = valueProperty(
    parse = { args, _ -> if (args.any { it.equals(key, true) }) true else null },
    get = get,
    set = set
)

/**
 * Create a property set to true by an argument whose part before the first `:` is equal to [key].
 */
fun <T : BlockData> keyFlagProperty(
    key: String,
    get: (T) -> Boolean,
    set: (T, Boolean) -> Unit
): BlockProperty<T> = valueProperty(
    parse = { args, _ -> if (args.any { it.split(":")[0].equals(key, true) }) true else null },
    get = get,
    set = set
)

/**
 * Create a property set by `key:<int>`, where [valid] checks the value against the base block data.
 */
fun <T : BlockData> intProperty(
    key: String,
    valid: (T, Int) -> Boolean,
    get: (T) -> Int,
    set: (T, Int) -> Unit
): BlockProperty<T> = valueProperty(
    parse = { args, blockData ->
        args.lastParsed(key) { it.toIntOrNull()?.takeIf { value -> valid(blockData, value) } }
    },
    get = get,
    set = set
)

/**
 * Create a property set by `key:<enum constant>`.
 */
inline fun <T : BlockData, reified E : Enum<E>> enumProperty(
    key: String,
    noinline get: (T) -> E,
    noinline set: (T, E) -> Unit
): BlockProperty<T> = valueProperty(
    parse = { args, _ ->
        args.lastParsed(key) { value -> runCatching { enumValueOf<E>(value.uppercase()) }.getOrNull() }
    },
    get = get,
    set = set
)

/**
 * Create a property set by `key:<option>`, where the options come from the base block data.
 */
fun <T : BlockData, E : Enum<E>> choiceProperty(
    key: String,
    options: (T) -> Collection<E>,
    get: (T) -> E,
    set: (T, E) -> Unit
): BlockProperty<T> = valueProperty(
    parse = { args, blockData ->
        args.lastParsed(key) { value -> options(blockData).firstOrNull { it.name.equals(value.uppercase(), true) } }
    },
    get = get,
    set = set
)

/**
 * Create a property for wall heights set by `key:<face>:<height>`, where unset faces are [Wall.Height.NONE].
 * Without any such argument the heights are left alone, so the block matches however it is connected.
 */
fun <T : BlockData> wallHeightsProperty(
    key: String,
    get: (T, BlockFace) -> Wall.Height,
    set: (T, BlockFace, Wall.Height) -> Unit
): BlockProperty<T> = BlockProperty { args, _ ->
    val given = mutableMapOf<BlockFace, Wall.Height>()

    for (arg in args) {
        val argSplit = arg.split(":")

        if (argSplit[0].equals(key, true) && argSplit.size >= MIN_FACE_PARTS) {
            val face = WALL_FACES.firstOrNull { it.name.equals(argSplit[1], true) }
            val height = enumValueOfOrNull<Wall.Height>(argSplit[2].uppercase())

            if (face != null && height != null) {
                given[face] = height
            }
        }
    }

    faceValues(given, WALL_FACES, Wall.Height.NONE, get, set)
}

/**
 * The property setting each of [faces] to its value in [given], or to [unset] if it has none.
 *
 * @return The property, or null if no value is given.
 */
internal fun <T : BlockData, V : Any> faceValues(
    given: Map<BlockFace, V>,
    faces: Set<BlockFace>,
    unset: V,
    get: (T, BlockFace) -> V,
    set: (T, BlockFace, V) -> Unit
): ParsedBlockProperty<T>? {
    if (given.isEmpty()) return null

    val values = faces.associateWith { given[it] ?: unset }

    return ParsedBlockProperty(
        test = { blockData -> values.all { (face, value) -> get(blockData, face) == value } },
        apply = { blockData -> values.forEach { (face, value) -> set(blockData, face, value) } }
    )
}
