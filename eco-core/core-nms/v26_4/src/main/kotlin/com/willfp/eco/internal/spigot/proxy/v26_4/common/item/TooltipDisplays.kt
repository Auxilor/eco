package com.willfp.eco.internal.spigot.proxy.v26_4.common.item

import net.minecraft.world.item.component.TooltipDisplay

/**
 * Same as the common implementation, except 26.4 added `splitLines` to [TooltipDisplay].
 */
object TooltipDisplays {
    fun withHideTooltip(tooltip: TooltipDisplay, hideTooltip: Boolean): TooltipDisplay =
        TooltipDisplay(tooltip.splitLines, hideTooltip, tooltip.hiddenComponents)
}
