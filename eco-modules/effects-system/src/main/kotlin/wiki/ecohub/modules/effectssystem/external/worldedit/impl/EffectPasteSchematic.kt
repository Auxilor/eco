package wiki.ecohub.modules.effectssystem.external.worldedit.impl

import com.sk89q.worldedit.WorldEdit
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.extent.clipboard.Clipboard
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats
import com.sk89q.worldedit.function.operation.Operations
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.math.transform.AffineTransform
import com.sk89q.worldedit.session.ClipboardHolder
import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

private val schematicExtensions = listOf("schem", "schematic")

/**
 * Effect `we_paste_schematic`.
 *
 * Pastes a WorldEdit schematic at the trigger location. Reads `schematic`, `rotation`,
 * `ignore_air` and `check_protection`.
 *
 * @param pluginName The name of the WorldEdit plugin whose schematics folder is read.
 */
class EffectPasteSchematic(
    private val pluginName: String
) : Effect<NoCompileData>("we_paste_schematic") {
    override val description = "Pastes a WorldEdit schematic at the trigger location."
    override val categories = setOf("world")
    override val additionalInfo = listOf(
        "Requires WorldEdit or FastAsyncWorldEdit.",
        "Schematics are read from the schematics folder of WorldEdit or FastAsyncWorldEdit.",
        "The schematic is pasted relative to the position it was copied from, as with //paste.",
        "When a player is present, nothing is pasted if they cannot place a block anywhere in the paste area."
    )

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "schematic",
            message = "You must specify the schematic to paste!",
            description = "The schematic file name, with or without the .schem or .schematic extension.",
            type = ArgType.STRING,
            example = "tower"
        )
        optional(
            name = "rotation",
            description = "Degrees to rotate the schematic clockwise around its origin: 0, 90, 180 or 270. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0"
        )
        optional(
            name = "ignore_air",
            description = "Whether air in the schematic leaves the existing blocks in place.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            name = "check_protection",
            description = "Whether to skip the paste when the player cannot place blocks in the paste area.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    private val clipboards = ConcurrentHashMap<File, LoadedClipboard>()

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location
        val world = location?.world
        val clipboard = findSchematic(config.getString("schematic"))?.let { loadClipboard(it) }

        if (location == null || world == null || clipboard == null) {
            return false
        }

        val holder = ClipboardHolder(clipboard).apply {
            transform = AffineTransform().rotateY(
                -config.getOrElse("rotation", 0) { getIntFromExpression(it, data) }.toDouble()
            )
        }

        val target = BlockVector3.at(location.blockX, location.blockY, location.blockZ)
        val ignoreAir = config.getBoolOrNull("ignore_air") != false
        val player = data.player

        val allowed = player == null || config.getBoolOrNull("check_protection") == false ||
            canPlaceAll(player, world, holder, target, ignoreAir)

        if (allowed) {
            WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world)).use { session ->
                Operations.complete(
                    holder.createPaste(session)
                        .to(target)
                        .ignoreAirBlocks(ignoreAir)
                        .build()
                )
            }
        }

        return allowed
    }

    private fun canPlaceAll(
        player: Player,
        world: World,
        holder: ClipboardHolder,
        target: BlockVector3,
        ignoreAir: Boolean
    ): Boolean {
        val clipboard = holder.clipboard
        val origin = clipboard.origin

        return clipboard.region.asSequence()
            .filterNot { ignoreAir && clipboard.getBlock(it).blockType.material.isAir }
            .all { position ->
                val offset = holder.transform.apply(position.subtract(origin).toVector3())

                ExternalAntigriefService.canPlaceBlock(
                    player,
                    world.getBlockAt(
                        target.x + offset.x.roundToInt(),
                        target.y + offset.y.roundToInt(),
                        target.z + offset.z.roundToInt()
                    )
                )
            }
    }

    private fun findSchematic(name: String): File? {
        val folder = Bukkit.getPluginManager().getPlugin(pluginName)?.run { dataFolder.resolve("schematics") }
            ?: return null

        val candidates = if (name.contains('.')) {
            listOf(name)
        } else {
            schematicExtensions.map { "$name.$it" }
        }

        return candidates
            .map { folder.resolve(it) }
            .firstOrNull { it.isFile && it.canonicalPath.startsWith(folder.canonicalPath + File.separator) }
    }

    private fun loadClipboard(file: File): Clipboard? {
        val modified = file.lastModified()

        return clipboards[file]?.takeIf { it.modified == modified }?.clipboard
            ?: readClipboard(file)?.also { clipboards[file] = LoadedClipboard(modified, it) }
    }

    private fun readClipboard(file: File): Clipboard? =
        ClipboardFormats.findByFile(file)?.let { format ->
            file.inputStream().use { stream -> format.getReader(stream).use { reader -> reader.read() } }
        }

    private data class LoadedClipboard(
        val modified: Long,
        val clipboard: Clipboard
    )
}
