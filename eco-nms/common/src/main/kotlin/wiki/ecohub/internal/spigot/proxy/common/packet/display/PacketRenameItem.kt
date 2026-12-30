package wiki.ecohub.internal.spigot.proxy.common.packet.display

import net.minecraft.core.component.DataComponents
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket
import org.bukkit.inventory.AnvilInventory
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import wiki.ecohub.ui.display.Display

/**
 * The client fills the anvil rename box with the name it was sent, which display modules may have
 * changed. Sending that name back unchanged would rename the item to it, so it is swapped for what
 * the client would have sent had it seen the real item.
 */
object PacketRenameItem : PacketListener {
    override fun onReceive(event: PacketEvent) {
        val packet = event.packet.handle as? ServerboundRenameItemPacket ?: return
        val item = (event.player.openInventory.topInventory as? AnvilInventory)?.getItem(0)

        if (item == null || item.type.isAir) return

        val realItem = item.asNMSStack()
        val realName = realItem.hoverName.string
        val displayedName = Display.render(item.clone(), event.player).asNMSStack().hoverName.string

        if (packet.name == displayedName && displayedName != realName) {
            event.packet.handle = ServerboundRenameItemPacket(
                if (realItem.has(DataComponents.CUSTOM_NAME)) realName else ""
            )
        }
    }
}
