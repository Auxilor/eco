package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import wiki.ecohub.modules.menus.slot.captive.CaptiveFilter
import wiki.ecohub.modules.menus.slot.captive.EcoCaptiveSlot
import java.util.Collections
import java.util.function.Predicate

/**
 * The default [SlotBuilder], building an [EcoSlot], or an [EcoCaptiveSlot] when captive.
 *
 * @param provider Provides the base item for each player.
 */
class EcoSlotBuilder(private val provider: SlotProvider) : SlotBuilder {
    private var captive = false
    private var captiveFromEmpty = false
    private var updater: SlotUpdater = SlotUpdater { player, menu, _ -> provider.provide(player, menu) }

    private val handlers: MutableMap<ClickType, MutableList<SlotHandler>> = Collections.synchronizedMap(mutableMapOf())

    private var captiveFilter =
        CaptiveFilter { _, _, _ -> true }
    private var notCaptiveFor: (Player) -> Boolean = { _ -> false}

    override fun onClick(type: ClickType, action: SlotHandler): SlotBuilder {
        handlers.getOrPut(type) { mutableListOf() }.add(action)
        return this
    }

    override fun notCaptiveFor(predicate: Predicate<Player>): SlotBuilder {
        notCaptiveFor = { player -> predicate.test(player) }
        return this
    }

    override fun setCaptiveFilter(filter: CaptiveFilter): SlotBuilder {
        captiveFilter = filter
        return this
    }

    override fun setCaptive(fromEmpty: Boolean): SlotBuilder {
        captive = true
        captiveFromEmpty = fromEmpty
        return this
    }

    override fun setUpdater(updater: SlotUpdater): SlotBuilder {
        this.updater = updater
        return this
    }

    override fun build(): Slot {
        return if (captive) {
            EcoCaptiveSlot(
                provider,
                captiveFromEmpty,
                notCaptiveFor,
                captiveFilter
            )
        } else {
            EcoSlot(
                provider,
                handlers,
                updater
            )
        }
    }
}
