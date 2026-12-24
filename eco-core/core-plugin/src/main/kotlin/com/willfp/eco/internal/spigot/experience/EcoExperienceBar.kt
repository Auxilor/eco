package com.willfp.eco.internal.spigot.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.experience.ExperienceBar
import com.willfp.eco.core.experience.ExperienceBarProvider
import org.bukkit.NamespacedKey

class EcoExperienceBar(
    private val key: NamespacedKey,
    private val plugin: EcoPlugin,
    private val priority: Int,
    val provider: ExperienceBarProvider,
    val registrationOrder: Long,
    private val service: ExperienceBarService
) : ExperienceBar {
    override fun getKey() = key

    override fun getPlugin() = plugin

    override fun getPriority() = priority

    override fun unregister() {
        service.unregister(this)
    }
}
