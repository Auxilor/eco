package wiki.ecohub.internal.spigot.proxy.common.hologram

import net.minecraft.server.level.ServerEntity
import net.minecraft.world.entity.Display
import org.bukkit.craftbukkit.CraftWorld
import java.util.function.Consumer

/**
 * A ServerEntity for [display] that is never tracked, used only to build its add-entity packet.
 *
 * 1.21.4 copy: the constructor has no broadcast-with-ignore consumer on this version.
 */
fun throwawayServerEntity(display: Display.TextDisplay): ServerEntity = ServerEntity(
    (display.bukkitEntity.world as CraftWorld).handle,
    display,
    0,
    false,
    Consumer { },
    emptySet()
)
