package wiki.ecohub.internal.spigot.proxy.common.hologram

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.EntityType
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.entity.Player
import org.bukkit.util.Transformation
import org.joml.Quaternionf
import org.joml.Vector3f
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.provider.hologram.Billboard
import wiki.ecohub.provider.hologram.HologramOptions
import wiki.ecohub.provider.hologram.TextAlignment
import wiki.ecohub.ui.text.StringUtils
import org.bukkit.entity.Display as BukkitDisplay
import org.bukkit.entity.TextDisplay as BukkitTextDisplay

/**
 * Packet-based [Display.TextDisplay] hologram, compiled once against mojang mappings and
 * reused by every version module via reobfuscation. The entity is bound to a [ServerLevel]
 * but never added to it - it exists only as packets sent to players.
 *
 * Render state is set through the Bukkit API ([BukkitTextDisplay]), never
 * reflection: reobfuscation rewrites direct `net.minecraft` references but not reflective
 * name lookups, so mojang-mapped reflection would break at runtime on obfuscated members.
 */
class CommonHologramHandle private constructor(
    private val display: Display.TextDisplay
) : NativeHologramHandle {

    override val entityId: Int
        get() = display.id

    /**
     * Implementation notes:
     * - `val serverEntity = throwawayServerEntity(display)`: ClientboundAddEntityPacket(Entity, ServerEntity) reads the entity's real double
     *   position; the (Entity, int, BlockPos) overload would floor it to block coordinates.
     *   The ServerEntity is a throwaway built purely to produce the positioned packet.
     *   No explicit Packet<*> type here - that class lives per-version under net.minecraft,
     *   so naming it in this common module would tie compilation to one version's shape.
     *   Inlined as arguments so Kotlin infers the type from ServerEntity's constructor instead.
     */
    override fun spawn(player: Player) {
        val nms = player.toNMS()

        val serverEntity = throwawayServerEntity(display)
        nms.connection.send(ClientboundAddEntityPacket(display, serverEntity))
        sendData(nms)
    }

    override fun despawn(player: Player) {
        player.toNMS().connection.send(ClientboundRemoveEntitiesPacket(display.id))
    }

    override fun updateData(player: Player, contents: List<String>) {
        applyText(display, contents)
        sendData(player.toNMS())
    }

    override fun updateLocation(player: Player, location: Location) {
        display.setPos(location.x, location.y, location.z)
        display.setYRot(location.yaw)
        display.setXRot(location.pitch)

        player.toNMS().connection.send(teleportPacket(display))
    }

    private fun sendData(nms: ServerPlayer) {
        val values = display.entityData.nonDefaultValues
        if (!values.isNullOrEmpty()) {
            nms.connection.send(ClientboundSetEntityDataPacket(display.id, values))
        }
    }

    /**
     * Factory for handles.
     */
    companion object {
        /**
         * Implementation notes:
         * - `val display = Display.TextDisplay(EntityType.TEXT_DISPLAY, level)`: The TextDisplay constructor assigns a unique entity id from the vanilla counter.
         */
        fun create(location: Location, options: HologramOptions): CommonHologramHandle {
            val world = location.world
                ?: throw IllegalArgumentException("Hologram location must have a non-null world")
            val level = (world as CraftWorld).handle

            val display = Display.TextDisplay(EntityType.TEXT_DISPLAY, level)
            display.setPos(location.x, location.y, location.z)
            display.setYRot(location.yaw)
            display.setXRot(location.pitch)

            applyOptions(display, options)
            applyText(display, options.contents)

            return CommonHologramHandle(display)
        }

        private fun bukkitOf(display: Display.TextDisplay): BukkitTextDisplay =
            display.bukkitEntity as BukkitTextDisplay

        private fun applyText(display: Display.TextDisplay, contents: List<String>) {
            val joined = contents.joinToString("\n")
            display.setText(StringUtils.toComponent(joined).toNMS())
        }

        private fun applyOptions(display: Display.TextDisplay, options: HologramOptions) {
            val bukkit = bukkitOf(display)

            bukkit.billboard = when (options.billboard) {
                Billboard.FIXED -> BukkitDisplay.Billboard.FIXED
                Billboard.VERTICAL -> BukkitDisplay.Billboard.VERTICAL
                Billboard.HORIZONTAL -> BukkitDisplay.Billboard.HORIZONTAL
                Billboard.CENTER -> BukkitDisplay.Billboard.CENTER
            }

            bukkit.viewRange = options.viewRange

            val scale = options.scale
            bukkit.transformation = Transformation(
                Vector3f(0f, 0f, 0f),
                Quaternionf(),
                Vector3f(scale, scale, scale),
                Quaternionf()
            )

            val backgroundColor = options.backgroundColor
            if (backgroundColor != null) {
                bukkit.isDefaultBackground = false
                bukkit.backgroundColor = Color.fromARGB(backgroundColor)
            } else {
                bukkit.isDefaultBackground = true
            }

            options.lineWidth?.let { bukkit.lineWidth = it }
            options.textOpacity?.let { bukkit.textOpacity = it }

            bukkit.isShadowed = options.hasTextShadow()
            bukkit.isSeeThrough = options.isSeeThrough()

            bukkit.alignment = when (options.alignment) {
                TextAlignment.CENTER -> BukkitTextDisplay.TextAlignment.CENTER
                TextAlignment.LEFT -> BukkitTextDisplay.TextAlignment.LEFT
                TextAlignment.RIGHT -> BukkitTextDisplay.TextAlignment.RIGHT
            }
        }
    }
}
