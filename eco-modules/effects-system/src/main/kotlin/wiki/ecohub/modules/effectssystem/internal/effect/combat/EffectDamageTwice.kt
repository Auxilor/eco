package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.event.entity.EntityDamageByEntityEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Causes the victim to take the triggering hit's damage a second time.
 */
object EffectDamageTwice : Effect<NoCompileData>("damage_twice") {
    override val description = "Causes the victim to take the triggering hit's damage a second time."
    override val categories = setOf("combat")
    override val additionalInfo = listOf("Requires a trigger that provides VICTIM.")

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT
    )

    private const val META_KEY = "libreforge-damaged-twice"

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityDamageByEntityEvent ?: return false
        val victim = data.victim ?: return false

        if (victim.hasMetadata(META_KEY)) {
            victim.removePluginMetadata(META_KEY)
            return false
        }

        plugin.scheduler.onEntity(victim).run {
            victim.setPluginMetadata(META_KEY, true)
            victim.clearInvulnerability()
            victim.damage(event.damage, event.damager)
        }

        return true
    }
}
