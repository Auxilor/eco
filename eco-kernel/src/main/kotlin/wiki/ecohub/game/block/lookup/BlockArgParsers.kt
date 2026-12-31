package wiki.ecohub.game.block.lookup

import org.bukkit.block.BlockFace
import org.bukkit.block.data.Ageable
import org.bukkit.block.data.AnaloguePowerable
import org.bukkit.block.data.Attachable
import org.bukkit.block.data.Bisected
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.Directional
import org.bukkit.block.data.FaceAttachable
import org.bukkit.block.data.Hangable
import org.bukkit.block.data.Hatchable
import org.bukkit.block.data.Levelled
import org.bukkit.block.data.Lightable
import org.bukkit.block.data.MultipleFacing
import org.bukkit.block.data.Openable
import org.bukkit.block.data.Orientable
import org.bukkit.block.data.Powerable
import org.bukkit.block.data.Rail
import org.bukkit.block.data.Rotatable
import org.bukkit.block.data.Snowable
import org.bukkit.block.data.Waterlogged
import org.bukkit.block.data.type.Bamboo
import org.bukkit.block.data.type.BubbleColumn
import org.bukkit.block.data.type.Cake
import org.bukkit.block.data.type.Campfire
import org.bukkit.block.data.type.Candle
import org.bukkit.block.data.type.CaveVinesPlant
import org.bukkit.block.data.type.Chest
import org.bukkit.block.data.type.CommandBlock
import org.bukkit.block.data.type.Comparator
import org.bukkit.block.data.type.Crafter
import org.bukkit.block.data.type.DaylightDetector
import org.bukkit.block.data.type.Dispenser
import org.bukkit.block.data.type.Door
import org.bukkit.block.data.type.EndPortalFrame
import org.bukkit.block.data.type.Farmland
import org.bukkit.block.data.type.Gate
import org.bukkit.block.data.type.HangingMoss
import org.bukkit.block.data.type.Jigsaw
import org.bukkit.block.data.type.MossyCarpet
import org.bukkit.block.data.type.NoteBlock
import org.bukkit.block.data.type.PointedDripstone
import org.bukkit.block.data.type.RedstoneWire
import org.bukkit.block.data.type.Repeater
import org.bukkit.block.data.type.RespawnAnchor
import org.bukkit.block.data.type.Sapling
import org.bukkit.block.data.type.Scaffolding
import org.bukkit.block.data.type.SculkSensor
import org.bukkit.block.data.type.SculkShrieker
import org.bukkit.block.data.type.SeaPickle
import org.bukkit.block.data.type.Slab
import org.bukkit.block.data.type.Snow
import org.bukkit.block.data.type.Stairs
import org.bukkit.block.data.type.StructureBlock
import org.bukkit.block.data.type.TNT
import org.bukkit.block.data.type.TrialSpawner
import org.bukkit.block.data.type.Tripwire
import org.bukkit.block.data.type.TurtleEgg
import org.bukkit.block.data.type.Vault
import org.bukkit.block.data.type.Wall
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.lookup.LookupArg

/**
 * The block argument parsers built into eco, in registration order.
 */
object BlockArgParsers {
    /**
     * Every block argument parser, in registration order. Parsers whose block data type is missing on this server version are left out.
     */
    val all: List<BlockArgParser> = builtInParsers
}

/**
 * Crafters and jigsaws use the shared [org.bukkit.block.Orientation] only on Paper 1.21.5+. Spigot
 * and older Paper use their own Orientation enums, so orientation is not parsed there.
 */
private val hasSharedOrientation: Boolean
    get() = Platform.current.isPaper && Prerequisite.hasVersion(major = 1, minor = 21, patch = 5).isMet

private val crafterProperties = buildList {
    if (hasSharedOrientation) {
        add(enumProperty(key = "orientation", get = Crafter::getOrientation, set = Crafter::setOrientation))
    }
    add(keyFlagProperty(key = "triggered", get = Crafter::isTriggered, set = Crafter::setTriggered))
    add(keyFlagProperty(key = "crafting", get = Crafter::isCrafting, set = Crafter::setCrafting))
}

private val pointedDripstoneProperties = buildList {
    add(
        choiceProperty(
            key = "direction",
            options = PointedDripstone::getVerticalDirections,
            get = PointedDripstone::getVerticalDirection,
            set = PointedDripstone::setVerticalDirection
        )
    )
    // Paper 26.2+ moved thickness to Speleothem; Spigot and older Paper use PointedDripstone's own enum
    if (Platform.current.isPaper && Prerequisite.hasVersion(major = 26, minor = 2, patch = 0).isMet) {
        add(enumProperty(key = "thickness", get = PointedDripstone::getThickness, set = PointedDripstone::setThickness))
    }
}

/**
 * Hanging moss and mossy carpets were added in 1.21.2.
 */
private val hasWinterDrop: Boolean
    get() = Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet

/**
 * A getter, so the MossyCarpet references only load on versions that have the class.
 *
 * Spigot's MossyCarpet uses its own Height enum, so Paper's getHeight/setHeight would not link there. Paper
 * used that enum too before 1.21.5.
 */
private val mossyCarpetProperties: List<BlockProperty<MossyCarpet>>
    get() = buildList {
        if (Platform.current.isPaper && Prerequisite.hasVersion(major = 1, minor = 21, patch = 5).isMet) {
            add(wallHeightsProperty(key = "height", get = MossyCarpet::getHeight, set = MossyCarpet::setHeight))
        }
        add(keyFlagProperty(key = "bottom", get = MossyCarpet::isBottom, set = MossyCarpet::setBottom))
    }

/**
 * Create a property for per-face values set by `face:<face>[:<value>]`, where unset faces are [unset]. Without any
 * such argument the faces are left alone, so the block matches however it is connected.
 *
 * @param T The type of the block data.
 * @param V The type of the value set on each face.
 * @param allowedFaces The faces the block data supports.
 * @param unset The value of a face that is not set.
 * @param parseValue Parses the value part of the argument, which is null if the argument has none.
 * @param get Reads the value of a face.
 * @param set Changes the value of a face.
 */
private fun <T : BlockData, V : Any> facesProperty(
    allowedFaces: (T) -> Set<BlockFace>,
    unset: V,
    parseValue: (String?) -> V?,
    get: (T, BlockFace) -> V,
    set: (T, BlockFace, V) -> Unit
): BlockProperty<T> = BlockProperty { args, blockData ->
    val given = mutableMapOf<BlockFace, V>()

    for (arg in args) {
        val argSplit = arg.split(":")
        val faceName = argSplit.getOrNull(1)?.takeIf { argSplit[0].equals("face", true) }
        val face = allowedFaces(blockData).firstOrNull { it.name.equals(faceName, true) }
        val value = face?.let { parseValue(argSplit.getOrNull(2)) }

        if (face != null && value != null) {
            given[face] = value
        }
    }

    faceValues(given, allowedFaces(blockData), unset, get, set)
}

/**
 * Last in the file, as it is built from the properties above.
 */
private val builtInParsers: List<BlockArgParser> = listOfNotNull(
    @LookupArg(
        usage = "age:<age>",
        description = "Sets the age, from `0` to the highest age of the block.",
        example = "wheat age:7",
        appliesTo = "Crops and other blocks that grow"
    )
    blockArgParser<Ageable>(
        intProperty(
            key = "age",
            valid = { blockData, age -> age in 0..blockData.maximumAge },
            get = Ageable::getAge,
            set = Ageable::setAge
        )
    ),
    @LookupArg(
        usage = "power:<power>",
        description = "Sets the redstone power, from `0` to `15`.",
        example = "daylight_detector power:10",
        appliesTo = "Daylight detectors, sculk sensors, redstone wire and weighted pressure plates"
    )
    blockArgParser<AnaloguePowerable>(
        intProperty(
            key = "power",
            valid = { blockData, power -> power in 0..blockData.maximumPower },
            get = AnaloguePowerable::getPower,
            set = AnaloguePowerable::setPower
        )
    ),
    @LookupArg(
        usage = "attached",
        description = "Makes the block attached.",
        example = "tripwire_hook attached",
        appliesTo = "Tripwire hooks and tripwire"
    )
    blockArgParser<Attachable>(
        flagProperty(key = "attached", get = Attachable::isAttached, set = Attachable::setAttached)
    ),
    @LookupArg(
        usage = "leaves:<type>",
        description = "Sets the leaves: `none`, `small` or `large`.",
        example = "bamboo leaves:large",
        appliesTo = "Bamboo"
    )
    blockArgParser<Bamboo>(enumProperty(key = "leaves", get = Bamboo::getLeaves, set = Bamboo::setLeaves)),
    @LookupArg(
        usage = "bisected:<half>",
        description = "Sets the half: `top` or `bottom`.",
        example = "tall_grass bisected:top",
        appliesTo = "Doors, stairs, trapdoors and tall plants"
    )
    blockArgParser<Bisected>(enumProperty(key = "bisected", get = Bisected::getHalf, set = Bisected::setHalf)),
    @LookupArg(
        usage = "drag",
        description = "Makes the column pull entities down.",
        example = "bubble_column drag",
        appliesTo = "Bubble columns"
    )
    blockArgParser<BubbleColumn>(
        flagProperty(key = "drag", get = BubbleColumn::isDrag, set = BubbleColumn::setDrag)
    ),
    @LookupArg(
        usage = "bites:<bites>",
        description = "Sets how many slices are eaten, from `0` to `6`.",
        example = "cake bites:3",
        appliesTo = "Cakes"
    )
    blockArgParser<Cake>(
        intProperty(
            key = "bites",
            valid = { blockData, bites -> bites in 0..blockData.maximumBites },
            get = Cake::getBites,
            set = Cake::setBites
        )
    ),
    @LookupArg(
        usage = "signal_fire",
        description = "Makes the campfire a signal fire.",
        example = "campfire signal_fire",
        appliesTo = "Campfires"
    )
    blockArgParser<Campfire>(
        flagProperty(key = "signal_fire", get = Campfire::isSignalFire, set = Campfire::setSignalFire)
    ),
    @LookupArg(
        usage = "quantity:<amount>",
        description = "Sets the number of candles, from `1` to `4`.",
        example = "candle quantity:3",
        appliesTo = "Candles"
    )
    blockArgParser<Candle>(
        intProperty(
            key = "quantity",
            valid = { blockData, candles -> candles in 0..blockData.maximumCandles },
            get = Candle::getCandles,
            set = Candle::setCandles
        )
    ),
    @LookupArg(
        usage = "berries",
        description = "Adds glow berries.",
        example = "cave_vines_plant berries",
        appliesTo = "Cave vines"
    )
    blockArgParser<CaveVinesPlant>(
        flagProperty(key = "berries", get = CaveVinesPlant::isBerries, set = CaveVinesPlant::setBerries)
    ),
    @LookupArg(
        usage = "type:<type>",
        description = "Sets the chest type: `single`, `left` or `right`.",
        example = "chest type:left",
        appliesTo = "Chests"
    )
    blockArgParser<Chest>(enumProperty(key = "type", get = Chest::getType, set = Chest::setType)),
    @LookupArg(
        usage = "conditional",
        description = "Makes the command block conditional.",
        example = "command_block conditional",
        appliesTo = "Command blocks"
    )
    blockArgParser<CommandBlock>(
        flagProperty(key = "conditional", get = CommandBlock::isConditional, set = CommandBlock::setConditional)
    ),
    @LookupArg(
        usage = "mode:<mode>",
        description = "Sets the mode: `compare` or `subtract`.",
        example = "comparator mode:subtract",
        appliesTo = "Comparators"
    )
    blockArgParser<Comparator>(enumProperty(key = "mode", get = Comparator::getMode, set = Comparator::setMode)),
    @LookupArg(
        usage = "orientation:<orientation>",
        description = "Sets the orientation, such as `north_up` or `down_south`. Paper only.",
        example = "crafter orientation:north_up",
        appliesTo = "Crafters",
        since = "1.21.5"
    )
    @LookupArg(
        usage = "triggered",
        description = "Makes the crafter triggered.",
        example = "crafter triggered",
        appliesTo = "Crafters"
    )
    @LookupArg(
        usage = "crafting",
        description = "Makes the crafter crafting.",
        example = "crafter crafting",
        appliesTo = "Crafters"
    )
    blockArgParser(crafterProperties),
    @LookupArg(
        usage = "inverted",
        description = "Inverts the detector.",
        example = "daylight_detector inverted",
        appliesTo = "Daylight detectors"
    )
    blockArgParser<DaylightDetector>(
        flagProperty(key = "inverted", get = DaylightDetector::isInverted, set = DaylightDetector::setInverted)
    ),
    @LookupArg(
        usage = "direction:<face>",
        description = "Sets the direction: `north`, `south`, `east`, `west`, `up` or `down`.",
        example = "furnace direction:north",
        appliesTo = "Blocks with a front, such as furnaces and stairs"
    )
    blockArgParser<Directional>(
        choiceProperty(
            key = "direction",
            options = Directional::getFaces,
            get = Directional::getFacing,
            set = Directional::setFacing
        )
    ),
    @LookupArg(
        usage = "triggered",
        description = "Makes the block triggered.",
        example = "dispenser triggered",
        appliesTo = "Dispensers and droppers"
    )
    blockArgParser<Dispenser>(
        flagProperty(key = "triggered", get = Dispenser::isTriggered, set = Dispenser::setTriggered)
    ),
    @LookupArg(
        usage = "hinge:<side>",
        description = "Sets the side of the hinge: `left` or `right`.",
        example = "oak_door hinge:left",
        appliesTo = "Doors"
    )
    blockArgParser<Door>(enumProperty(key = "hinge", get = Door::getHinge, set = Door::setHinge)),
    @LookupArg(
        usage = "eye",
        description = "Adds an eye of ender.",
        example = "end_portal_frame eye",
        appliesTo = "End portal frames"
    )
    blockArgParser<EndPortalFrame>(
        flagProperty(key = "eye", get = EndPortalFrame::hasEye, set = EndPortalFrame::setEye)
    ),
    @LookupArg(
        usage = "attached_face:<face>",
        description = "Sets what the block is attached to: `floor`, `wall` or `ceiling`.",
        example = "lever attached_face:ceiling",
        appliesTo = "Buttons, levers and grindstones"
    )
    blockArgParser<FaceAttachable>(
        enumProperty(
            key = "attached_face",
            get = FaceAttachable::getAttachedFace,
            set = FaceAttachable::setAttachedFace
        )
    ),
    @LookupArg(
        usage = "moisture:<moisture>",
        description = "Sets the moisture, from `0` to `7`.",
        example = "farmland moisture:7",
        appliesTo = "Farmland"
    )
    blockArgParser<Farmland>(
        intProperty(
            key = "moisture",
            valid = { blockData, moisture -> moisture in 0..blockData.maximumMoisture },
            get = Farmland::getMoisture,
            set = Farmland::setMoisture
        )
    ),
    @LookupArg(
        usage = "in_wall",
        description = "Lowers the gate to fit between walls.",
        example = "oak_fence_gate in_wall",
        appliesTo = "Fence gates"
    )
    blockArgParser<Gate>(flagProperty(key = "in_wall", get = Gate::isInWall, set = Gate::setInWall)),
    @LookupArg(
        usage = "hanging",
        description = "Makes the block hang.",
        example = "lantern hanging",
        appliesTo = "Lanterns and mangrove propagules"
    )
    blockArgParser<Hangable>(flagProperty(key = "hanging", get = Hangable::isHanging, set = Hangable::setHanging)),
    if (hasWinterDrop) {
        @LookupArg(
            usage = "tip",
            description = "Makes the block the tip.",
            example = "pale_hanging_moss tip",
            appliesTo = "Pale hanging moss",
            since = "1.21.2"
        )
        blockArgParser<HangingMoss>(flagProperty(key = "tip", get = HangingMoss::isTip, set = HangingMoss::setTip))
    } else {
        null
    },
    @LookupArg(
        usage = "quantity:<stage>",
        description = "Sets the hatch stage, from `0` to `2`.",
        example = "sniffer_egg quantity:1",
        appliesTo = "Sniffer eggs"
    )
    blockArgParser<Hatchable>(
        intProperty(
            key = "quantity",
            // TurtleEgg is Hatchable, but its quantity is the number of eggs
            valid = { blockData, hatch -> blockData !is TurtleEgg && hatch in 0..blockData.maximumHatch },
            get = Hatchable::getHatch,
            set = Hatchable::setHatch
        )
    ),
    if (hasSharedOrientation) {
        @LookupArg(
            usage = "orientation:<orientation>",
            description = "Sets the orientation, such as `north_up` or `down_south`. Paper only.",
            example = "jigsaw orientation:north_up",
            appliesTo = "Jigsaw blocks",
            since = "1.21.5"
        )
        blockArgParser<Jigsaw>(
            enumProperty(key = "orientation", get = Jigsaw::getOrientation, set = Jigsaw::setOrientation)
        )
    } else {
        null
    },
    @LookupArg(
        usage = "level:<level>",
        description = "Sets the level, up to the highest level of the block.",
        example = "water level:3",
        appliesTo = "Water, lava, cauldrons, composters and light blocks"
    )
    blockArgParser<Levelled>(
        intProperty(
            key = "level",
            valid = { blockData, level -> level in 0..blockData.maximumLevel },
            get = Levelled::getLevel,
            set = Levelled::setLevel
        )
    ),
    @LookupArg(
        usage = "lit",
        description = "Makes the block lit.",
        example = "campfire lit",
        appliesTo = "Furnaces, candles, campfires and other blocks that light up"
    )
    blockArgParser<Lightable>(flagProperty(key = "lit", get = Lightable::isLit, set = Lightable::setLit)),
    if (hasWinterDrop) {
        @LookupArg(
            usage = "height:<face>:<height>",
            description = "Sets the height of a face (`north`, `south`, `east` or `west`): `none`, `low` or `tall`. Paper only.",
            example = "pale_moss_carpet height:east:low",
            appliesTo = "Pale moss carpets",
            since = "1.21.5"
        )
        @LookupArg(
            usage = "bottom",
            description = "Makes the block the bottom part.",
            example = "pale_moss_carpet bottom",
            appliesTo = "Pale moss carpets",
            since = "1.21.2"
        )
        blockArgParser(mossyCarpetProperties)
    } else {
        null
    },
    @LookupArg(
        usage = "face:<face>",
        description = "Connects a face: `north`, `south`, `east`, `west`, `up` or `down`. Use it more than once for more faces.",
        example = "vine face:north face:east",
        appliesTo = "Vines, fences, glass panes and mushroom blocks"
    )
    blockArgParser<MultipleFacing>(
        facesProperty(
            allowedFaces = MultipleFacing::getAllowedFaces,
            unset = false,
            parseValue = { true },
            get = MultipleFacing::hasFace,
            set = MultipleFacing::setFace
        )
    ),
    @LookupArg(
        usage = "instrument:<instrument>",
        description = "Sets the [instrument](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Instrument.html).",
        example = "note_block instrument:bell",
        appliesTo = "Note blocks"
    )
    blockArgParser<NoteBlock>(
        enumProperty(key = "instrument", get = NoteBlock::getInstrument, set = NoteBlock::setInstrument)
    ),
    @LookupArg(
        usage = "open",
        description = "Makes the block open.",
        example = "oak_door open",
        appliesTo = "Doors, trapdoors, fence gates and barrels"
    )
    blockArgParser<Openable>(flagProperty(key = "open", get = Openable::isOpen, set = Openable::setOpen)),
    @LookupArg(
        usage = "axis:<axis>",
        description = "Sets the axis: `x`, `y` or `z`.",
        example = "oak_log axis:x",
        appliesTo = "Logs, pillars and other blocks with an axis"
    )
    blockArgParser<Orientable>(
        choiceProperty(
            key = "axis",
            options = Orientable::getAxes,
            get = Orientable::getAxis,
            set = Orientable::setAxis
        )
    ),
    @LookupArg(
        usage = "direction:<direction>",
        description = "Sets the direction: `up` or `down`.",
        example = "pointed_dripstone direction:down",
        appliesTo = "Pointed dripstone"
    )
    @LookupArg(
        usage = "thickness:<thickness>",
        description = "Sets the thickness: `tip_merge`, `tip`, `frustum`, `middle` or `base`. Paper only.",
        example = "pointed_dripstone thickness:tip",
        appliesTo = "Pointed dripstone",
        since = "26.2"
    )
    blockArgParser(pointedDripstoneProperties),
    @LookupArg(
        usage = "powered",
        description = "Makes the block powered.",
        example = "stone_button powered",
        appliesTo = "Buttons, levers, pressure plates and other redstone blocks"
    )
    blockArgParser<Powerable>(
        flagProperty(key = "powered", get = Powerable::isPowered, set = Powerable::setPowered)
    ),
    @LookupArg(
        usage = "shape:<shape>",
        description = "Sets the shape, such as `north_south`, `east_west` or `ascending_north`.",
        example = "rail shape:north_south",
        appliesTo = "Rails"
    )
    blockArgParser<Rail>(
        choiceProperty(key = "shape", options = Rail::getShapes, get = Rail::getShape, set = Rail::setShape)
    ),
    @LookupArg(
        usage = "face:<face>:<connection>",
        description = "Sets the connection of a face (`north`, `south`, `east` or `west`): `up`, `side` or `none`.",
        example = "redstone_wire face:north:side",
        appliesTo = "Redstone wire"
    )
    blockArgParser<RedstoneWire>(
        facesProperty(
            allowedFaces = RedstoneWire::getAllowedFaces,
            unset = RedstoneWire.Connection.NONE,
            parseValue = { value -> RedstoneWire.Connection.entries.firstOrNull { it.name.equals(value, true) } },
            get = RedstoneWire::getFace,
            set = RedstoneWire::setFace
        )
    ),
    @LookupArg(
        usage = "delay:<delay>",
        description = "Sets the delay, from `1` to `4`.",
        example = "repeater delay:3",
        appliesTo = "Repeaters"
    )
    @LookupArg(
        usage = "locked",
        description = "Makes the repeater locked.",
        example = "repeater locked",
        appliesTo = "Repeaters"
    )
    blockArgParser<Repeater>(
        intProperty(
            key = "delay",
            valid = { blockData, delay -> delay in blockData.minimumDelay..blockData.maximumDelay },
            get = Repeater::getDelay,
            set = Repeater::setDelay
        ),
        keyFlagProperty(key = "locked", get = Repeater::isLocked, set = Repeater::setLocked)
    ),
    @LookupArg(
        usage = "charges:<charges>",
        description = "Sets the charges, from `0` to `4`.",
        example = "respawn_anchor charges:3",
        appliesTo = "Respawn anchors"
    )
    blockArgParser<RespawnAnchor>(
        intProperty(
            key = "charges",
            valid = { blockData, charges -> charges in 0..blockData.maximumCharges },
            get = RespawnAnchor::getCharges,
            set = RespawnAnchor::setCharges
        )
    ),
    @LookupArg(
        usage = "rotation:<face>",
        description = "Sets the rotation to a [block face](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/block/BlockFace.html), such as `south` or `north_east`.",
        example = "oak_sign rotation:south",
        appliesTo = "Standing signs, banners and heads"
    )
    blockArgParser<Rotatable>(
        enumProperty(key = "rotation", get = Rotatable::getRotation, set = Rotatable::setRotation)
    ),
    @LookupArg(
        usage = "age:<stage>",
        description = "Sets the growth stage: `0` or `1`.",
        example = "oak_sapling age:1",
        appliesTo = "Saplings"
    )
    blockArgParser<Sapling>(
        intProperty(
            key = "age",
            valid = { blockData, stage -> stage in 0..blockData.maximumStage },
            get = Sapling::getStage,
            set = Sapling::setStage
        )
    ),
    @LookupArg(
        usage = "distance:<distance>",
        description = "Sets the distance from support, from `0` to `7`.",
        example = "scaffolding distance:3",
        appliesTo = "Scaffolding"
    )
    @LookupArg(
        usage = "bottom",
        description = "Makes the block the bottom part.",
        example = "scaffolding bottom",
        appliesTo = "Scaffolding"
    )
    blockArgParser<Scaffolding>(
        intProperty(
            key = "distance",
            valid = { blockData, distance -> distance in 0..blockData.maximumDistance },
            get = Scaffolding::getDistance,
            set = Scaffolding::setDistance
        ),
        keyFlagProperty(key = "bottom", get = Scaffolding::isBottom, set = Scaffolding::setBottom)
    ),
    @LookupArg(
        usage = "phase:<phase>",
        description = "Sets the phase: `inactive`, `active` or `cooldown`.",
        example = "sculk_sensor phase:active",
        appliesTo = "Sculk sensors"
    )
    blockArgParser<SculkSensor>(
        enumProperty(key = "phase", get = SculkSensor::getPhase, set = SculkSensor::setPhase)
    ),
    @LookupArg(
        usage = "can_summon",
        description = "Lets the shrieker summon a warden.",
        example = "sculk_shrieker can_summon",
        appliesTo = "Sculk shriekers"
    )
    @LookupArg(
        usage = "shrieking",
        description = "Makes the shrieker shriek.",
        example = "sculk_shrieker shrieking",
        appliesTo = "Sculk shriekers"
    )
    blockArgParser<SculkShrieker>(
        flagProperty(key = "can_summon", get = SculkShrieker::isCanSummon, set = SculkShrieker::setCanSummon),
        flagProperty(key = "shrieking", get = SculkShrieker::isShrieking, set = SculkShrieker::setShrieking)
    ),
    @LookupArg(
        usage = "quantity:<amount>",
        description = "Sets the number of sea pickles, from `1` to `4`.",
        example = "sea_pickle quantity:3",
        appliesTo = "Sea pickles"
    )
    blockArgParser<SeaPickle>(
        intProperty(
            key = "quantity",
            valid = { blockData, pickles -> pickles in 0..blockData.maximumPickles },
            get = SeaPickle::getPickles,
            set = SeaPickle::setPickles
        )
    ),
    @LookupArg(
        usage = "slab:<type>",
        description = "Sets the slab type: `top`, `bottom` or `double`.",
        example = "oak_slab slab:top",
        appliesTo = "Slabs"
    )
    blockArgParser<Slab>(enumProperty(key = "slab", get = Slab::getType, set = Slab::setType)),
    @LookupArg(
        usage = "layers:<layers>",
        description = "Sets the number of layers, from `1` to `8`.",
        example = "snow layers:4",
        appliesTo = "Snow"
    )
    blockArgParser<Snow>(
        intProperty(
            key = "layers",
            valid = { blockData, layers -> layers in blockData.minimumLayers..blockData.maximumLayers },
            get = Snow::getLayers,
            set = Snow::setLayers
        )
    ),
    @LookupArg(
        usage = "snowy",
        description = "Makes the block snowy.",
        example = "grass_block snowy",
        appliesTo = "Grass blocks, podzol and mycelium"
    )
    blockArgParser<Snowable>(flagProperty(key = "snowy", get = Snowable::isSnowy, set = Snowable::setSnowy)),
    @LookupArg(
        usage = "shape:<shape>",
        description = "Sets the shape: `straight`, `inner_left`, `inner_right`, `outer_left` or `outer_right`.",
        example = "oak_stairs shape:inner_left",
        appliesTo = "Stairs"
    )
    blockArgParser<Stairs>(enumProperty(key = "shape", get = Stairs::getShape, set = Stairs::setShape)),
    @LookupArg(
        usage = "mode:<mode>",
        description = "Sets the mode: `save`, `load`, `corner` or `data`.",
        example = "structure_block mode:save",
        appliesTo = "Structure blocks"
    )
    blockArgParser<StructureBlock>(
        enumProperty(key = "mode", get = StructureBlock::getMode, set = StructureBlock::setMode)
    ),
    @LookupArg(
        usage = "unstable",
        description = "Makes the TNT explode when it is broken.",
        example = "tnt unstable",
        appliesTo = "TNT"
    )
    blockArgParser<TNT>(flagProperty(key = "unstable", get = TNT::isUnstable, set = TNT::setUnstable)),
    @LookupArg(
        usage = "state:<state>",
        description = "Sets the state, such as `active` or `inactive`.",
        example = "trial_spawner state:active",
        appliesTo = "Trial spawners"
    )
    @LookupArg(
        usage = "ominous",
        description = "Makes the spawner ominous.",
        example = "trial_spawner ominous",
        appliesTo = "Trial spawners"
    )
    blockArgParser<TrialSpawner>(
        enumProperty(
            key = "state",
            get = TrialSpawner::getTrialSpawnerState,
            set = TrialSpawner::setTrialSpawnerState
        ),
        keyFlagProperty(key = "ominous", get = TrialSpawner::isOminous, set = TrialSpawner::setOminous)
    ),
    @LookupArg(
        usage = "disarmed",
        description = "Makes the tripwire disarmed.",
        example = "tripwire disarmed",
        appliesTo = "Tripwire"
    )
    blockArgParser<Tripwire>(
        flagProperty(key = "disarmed", get = Tripwire::isDisarmed, set = Tripwire::setDisarmed)
    ),
    @LookupArg(
        usage = "quantity:<amount>",
        description = "Sets the number of eggs, from `1` to `4`.",
        example = "turtle_egg quantity:3",
        appliesTo = "Turtle eggs"
    )
    blockArgParser<TurtleEgg>(
        intProperty(
            key = "quantity",
            valid = { blockData, eggs -> eggs in blockData.minimumEggs..blockData.maximumEggs },
            get = TurtleEgg::getEggs,
            set = TurtleEgg::setEggs
        )
    ),
    @LookupArg(
        usage = "state:<state>",
        description = "Sets the state, such as `active` or `inactive`.",
        example = "vault state:active",
        appliesTo = "Vaults"
    )
    @LookupArg(
        usage = "ominous",
        description = "Makes the vault ominous.",
        example = "vault ominous",
        appliesTo = "Vaults"
    )
    blockArgParser<Vault>(
        if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
            enumProperty(key = "state", get = Vault::getVaultState, set = Vault::setVaultState)
        } else {
            @Suppress("DEPRECATION")
            enumProperty(key = "state", get = Vault::getTrialSpawnerState, set = Vault::setTrialSpawnerState)
        },
        keyFlagProperty(key = "ominous", get = Vault::isOminous, set = Vault::setOminous)
    ),
    @LookupArg(
        usage = "face:<face>:<height>",
        description = "Sets the height of a face (`north`, `south`, `east` or `west`): `none`, `low` or `tall`.",
        example = "cobblestone_wall face:north:tall",
        appliesTo = "Walls"
    )
    @LookupArg(
        usage = "up",
        description = "Raises the center post.",
        example = "cobblestone_wall up",
        appliesTo = "Walls"
    )
    blockArgParser<Wall>(
        wallHeightsProperty(key = "face", get = Wall::getHeight, set = Wall::setHeight),
        keyFlagProperty(key = "up", get = Wall::isUp, set = Wall::setUp)
    ),
    @LookupArg(
        usage = "waterlogged",
        description = "Makes the block waterlogged.",
        example = "oak_slab waterlogged",
        appliesTo = "Slabs, stairs, fences and other blocks that hold water"
    )
    blockArgParser<Waterlogged>(
        flagProperty(key = "waterlogged", get = Waterlogged::isWaterlogged, set = Waterlogged::setWaterlogged)
    )
)
