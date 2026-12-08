package com.willfp.eco.internal.spigot.proxy.common.item

import net.minecraft.world.item.component.TooltipDisplay

/**
 * Builds [TooltipDisplay] values whose constructor differs between versions.
 */
object TooltipDisplays {
    fun withHideTooltip(tooltip: TooltipDisplay, hideTooltip: Boolean): TooltipDisplay =
        TooltipDisplay(hideTooltip, tooltip.hiddenComponents)
}
