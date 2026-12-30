package wiki.ecohub.internal.spigot.proxy.v26_1_2.packet

import net.minecraft.core.component.DataComponentExactPredicate
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.PatchedDataComponentMap
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket
import net.minecraft.world.item.trading.ItemCost
import net.minecraft.world.item.trading.MerchantOffers
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.ui.display.Display

/**
 * Displays the results and costs of outgoing merchant offers.
 *
 * Offers are copied, so the server's trades are not changed.
 */
object NewItemsPacketOpenWindowMerchant : PacketListener {
    private val field = ClientboundMerchantOffersPacket::class.java
        .declaredFields
        .first { it.type == MerchantOffers::class.java }
        .apply { isAccessible = true }

    /**
     * Implementation notes:
     * - `new.baseCostA = new.baseCostA.displayed(event.player)`: MerchantOffer#copy only copies the result stack - the costs are still the live
     *   offer's ItemCost objects, so they're replaced here rather than displayed in place.
     *   Displaying them in place would write display lore into the trade the server
     *   matches against, on every open.
     */
    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundMerchantOffersPacket ?: return

        val offers = MerchantOffers()

        for (offer in packet.offers) {
            val new = offer.copy()

            new.baseCostA = new.baseCostA.displayed(event.player)
            new.costB = new.costB.map { it.displayed(event.player) }

            Display.render(new.getResult().asBukkitStack(), event.player)

            offers += new
        }

        field.set(packet, offers)
    }

    /**
     * The same cost, with its component predicate rebuilt from the displayed item.
     *
     * The client runs MerchantContainer#updateSellItem itself and fills its own result slot,
     * testing the items it holds - which eco has displayed - against this predicate. Only the
     * predicate crosses the wire (ItemCost's stream codec is item, count, predicate; its
     * ItemStack is rebuilt client-side), so a predicate taken from the undisplayed item never
     * matches a displayed one: the client shows an empty result slot for a trade the server is
     * happy to complete, for every item whose display touches a component. Sending the displayed
     * components has both sides testing the same thing.
     */
    private fun ItemCost.displayed(player: Player): ItemCost {
        val displayed = this.itemStack.copy()
        Display.render(displayed.asBukkitStack(), player)

        val components = PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, displayed.componentsPatch)

        return ItemCost(displayed.typeHolder(), this.count, DataComponentExactPredicate.allOf(components), displayed)
    }
}
