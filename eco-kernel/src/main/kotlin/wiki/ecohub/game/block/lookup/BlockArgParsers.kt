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

/**
 * The block argument parsers built into eco, in registration order.
 */
object BlockArgParsers {
    /**
     * Every block argument parser, in registration order. Parsers whose block data type is missing on this server version are left out.
     */
    val all: List<BlockArgParser> = listOfNotNull(
        blockArgParser<Ageable>(
            intProperty(
                key = "age",
                valid = { blockData, age -> age in 0..blockData.maximumAge },
                get = Ageable::getAge,
                set = Ageable::setAge
            )
        ),
        blockArgParser<AnaloguePowerable>(
            intProperty(
                key = "power",
                valid = { blockData, power -> power in 0..blockData.maximumPower },
                get = AnaloguePowerable::getPower,
                set = AnaloguePowerable::setPower
            )
        ),
        blockArgParser<Attachable>(
            flagProperty(key = "attached", get = Attachable::isAttached, set = Attachable::setAttached)
        ),
        blockArgParser<Bamboo>(enumProperty(key = "leaves", get = Bamboo::getLeaves, set = Bamboo::setLeaves)),
        blockArgParser<Bisected>(enumProperty(key = "bisected", get = Bisected::getHalf, set = Bisected::setHalf)),
        blockArgParser<BubbleColumn>(
            flagProperty(key = "drag", get = BubbleColumn::isDrag, set = BubbleColumn::setDrag)
        ),
        blockArgParser<Cake>(
            intProperty(
                key = "bites",
                valid = { blockData, bites -> bites in 0..blockData.maximumBites },
                get = Cake::getBites,
                set = Cake::setBites
            )
        ),
        blockArgParser<Campfire>(
            flagProperty(key = "signal_fire", get = Campfire::isSignalFire, set = Campfire::setSignalFire)
        ),
        blockArgParser<Candle>(
            intProperty(
                key = "quantity",
                valid = { blockData, candles -> candles in 0..blockData.maximumCandles },
                get = Candle::getCandles,
                set = Candle::setCandles
            )
        ),
        blockArgParser<CaveVinesPlant>(
            flagProperty(key = "berries", get = CaveVinesPlant::isBerries, set = CaveVinesPlant::setBerries)
        ),
        blockArgParser<Chest>(enumProperty(key = "type", get = Chest::getType, set = Chest::setType)),
        blockArgParser<CommandBlock>(
            flagProperty(key = "conditional", get = CommandBlock::isConditional, set = CommandBlock::setConditional)
        ),
        blockArgParser<Comparator>(enumProperty(key = "mode", get = Comparator::getMode, set = Comparator::setMode)),
        blockArgParser(crafterProperties),
        blockArgParser<DaylightDetector>(
            flagProperty(key = "inverted", get = DaylightDetector::isInverted, set = DaylightDetector::setInverted)
        ),
        blockArgParser<Directional>(
            choiceProperty(
                key = "direction",
                options = Directional::getFaces,
                get = Directional::getFacing,
                set = Directional::setFacing
            )
        ),
        blockArgParser<Dispenser>(
            flagProperty(key = "triggered", get = Dispenser::isTriggered, set = Dispenser::setTriggered)
        ),
        blockArgParser<Door>(enumProperty(key = "hinge", get = Door::getHinge, set = Door::setHinge)),
        blockArgParser<EndPortalFrame>(
            flagProperty(key = "eye", get = EndPortalFrame::hasEye, set = EndPortalFrame::setEye)
        ),
        blockArgParser<FaceAttachable>(
            enumProperty(
                key = "attached_face",
                get = FaceAttachable::getAttachedFace,
                set = FaceAttachable::setAttachedFace
            )
        ),
        blockArgParser<Farmland>(
            intProperty(
                key = "moisture",
                valid = { blockData, moisture -> moisture in 0..blockData.maximumMoisture },
                get = Farmland::getMoisture,
                set = Farmland::setMoisture
            )
        ),
        blockArgParser<Gate>(flagProperty(key = "in_wall", get = Gate::isInWall, set = Gate::setInWall)),
        blockArgParser<Hangable>(flagProperty(key = "hanging", get = Hangable::isHanging, set = Hangable::setHanging)),
        if (hasWinterDrop) {
            blockArgParser<HangingMoss>(flagProperty(key = "tip", get = HangingMoss::isTip, set = HangingMoss::setTip))
        } else {
            null
        },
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
            blockArgParser<Jigsaw>(
                enumProperty(key = "orientation", get = Jigsaw::getOrientation, set = Jigsaw::setOrientation)
            )
        } else {
            null
        },
        blockArgParser<Levelled>(
            intProperty(
                key = "level",
                valid = { blockData, level -> level in 0..blockData.maximumLevel },
                get = Levelled::getLevel,
                set = Levelled::setLevel
            )
        ),
        blockArgParser<Lightable>(flagProperty(key = "lit", get = Lightable::isLit, set = Lightable::setLit)),
        if (hasWinterDrop) blockArgParser(mossyCarpetProperties) else null,
        blockArgParser<MultipleFacing>(
            facesProperty(
                allowedFaces = MultipleFacing::getAllowedFaces,
                unset = false,
                parseValue = { true },
                get = MultipleFacing::hasFace,
                set = MultipleFacing::setFace
            )
        ),
        blockArgParser<NoteBlock>(
            enumProperty(key = "instrument", get = NoteBlock::getInstrument, set = NoteBlock::setInstrument)
        ),
        blockArgParser<Openable>(flagProperty(key = "open", get = Openable::isOpen, set = Openable::setOpen)),
        blockArgParser<Orientable>(
            choiceProperty(
                key = "axis",
                options = Orientable::getAxes,
                get = Orientable::getAxis,
                set = Orientable::setAxis
            )
        ),
        blockArgParser(pointedDripstoneProperties),
        blockArgParser<Powerable>(
            flagProperty(key = "powered", get = Powerable::isPowered, set = Powerable::setPowered)
        ),
        blockArgParser<Rail>(
            choiceProperty(key = "shape", options = Rail::getShapes, get = Rail::getShape, set = Rail::setShape)
        ),
        blockArgParser<RedstoneWire>(
            facesProperty(
                allowedFaces = RedstoneWire::getAllowedFaces,
                unset = RedstoneWire.Connection.NONE,
                parseValue = { value -> RedstoneWire.Connection.entries.firstOrNull { it.name.equals(value, true) } },
                get = RedstoneWire::getFace,
                set = RedstoneWire::setFace
            )
        ),
        blockArgParser<Repeater>(
            intProperty(
                key = "delay",
                valid = { blockData, delay -> delay in blockData.minimumDelay..blockData.maximumDelay },
                get = Repeater::getDelay,
                set = Repeater::setDelay
            ),
            keyFlagProperty(key = "locked", get = Repeater::isLocked, set = Repeater::setLocked)
        ),
        blockArgParser<RespawnAnchor>(
            intProperty(
                key = "charges",
                valid = { blockData, charges -> charges in 0..blockData.maximumCharges },
                get = RespawnAnchor::getCharges,
                set = RespawnAnchor::setCharges
            )
        ),
        blockArgParser<Rotatable>(
            enumProperty(key = "rotation", get = Rotatable::getRotation, set = Rotatable::setRotation)
        ),
        blockArgParser<Sapling>(
            intProperty(
                key = "age",
                valid = { blockData, stage -> stage in 0..blockData.maximumStage },
                get = Sapling::getStage,
                set = Sapling::setStage
            )
        ),
        blockArgParser<Scaffolding>(
            intProperty(
                key = "distance",
                valid = { blockData, distance -> distance in 0..blockData.maximumDistance },
                get = Scaffolding::getDistance,
                set = Scaffolding::setDistance
            ),
            keyFlagProperty(key = "bottom", get = Scaffolding::isBottom, set = Scaffolding::setBottom)
        ),
        blockArgParser<SculkSensor>(
            enumProperty(key = "phase", get = SculkSensor::getPhase, set = SculkSensor::setPhase)
        ),
        blockArgParser<SculkShrieker>(
            flagProperty(key = "can_summon", get = SculkShrieker::isCanSummon, set = SculkShrieker::setCanSummon),
            flagProperty(key = "shrieking", get = SculkShrieker::isShrieking, set = SculkShrieker::setShrieking)
        ),
        blockArgParser<SeaPickle>(
            intProperty(
                key = "quantity",
                valid = { blockData, pickles -> pickles in 0..blockData.maximumPickles },
                get = SeaPickle::getPickles,
                set = SeaPickle::setPickles
            )
        ),
        blockArgParser<Slab>(enumProperty(key = "slab", get = Slab::getType, set = Slab::setType)),
        blockArgParser<Snow>(
            intProperty(
                key = "layers",
                valid = { blockData, layers -> layers in blockData.minimumLayers..blockData.maximumLayers },
                get = Snow::getLayers,
                set = Snow::setLayers
            )
        ),
        blockArgParser<Snowable>(flagProperty(key = "snowy", get = Snowable::isSnowy, set = Snowable::setSnowy)),
        blockArgParser<Stairs>(enumProperty(key = "shape", get = Stairs::getShape, set = Stairs::setShape)),
        blockArgParser<StructureBlock>(
            enumProperty(key = "mode", get = StructureBlock::getMode, set = StructureBlock::setMode)
        ),
        blockArgParser<TNT>(flagProperty(key = "unstable", get = TNT::isUnstable, set = TNT::setUnstable)),
        blockArgParser<TrialSpawner>(
            enumProperty(
                key = "state",
                get = TrialSpawner::getTrialSpawnerState,
                set = TrialSpawner::setTrialSpawnerState
            ),
            keyFlagProperty(key = "ominous", get = TrialSpawner::isOminous, set = TrialSpawner::setOminous)
        ),
        blockArgParser<Tripwire>(
            flagProperty(key = "disarmed", get = Tripwire::isDisarmed, set = Tripwire::setDisarmed)
        ),
        blockArgParser<TurtleEgg>(
            intProperty(
                key = "quantity",
                valid = { blockData, eggs -> eggs in blockData.minimumEggs..blockData.maximumEggs },
                get = TurtleEgg::getEggs,
                set = TurtleEgg::setEggs
            )
        ),
        blockArgParser<Vault>(
            if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
                enumProperty(key = "state", get = Vault::getVaultState, set = Vault::setVaultState)
            } else {
                @Suppress("DEPRECATION")
                enumProperty(key = "state", get = Vault::getTrialSpawnerState, set = Vault::setTrialSpawnerState)
            },
            keyFlagProperty(key = "ominous", get = Vault::isOminous, set = Vault::setOminous)
        ),
        blockArgParser<Wall>(
            wallHeightsProperty(key = "face", get = Wall::getHeight, set = Wall::setHeight),
            keyFlagProperty(key = "up", get = Wall::isUp, set = Wall::setUp)
        ),
        blockArgParser<Waterlogged>(
            flagProperty(key = "waterlogged", get = Waterlogged::isWaterlogged, set = Waterlogged::setWaterlogged)
        )
    )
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
