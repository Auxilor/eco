package wiki.ecohub.modules.effectssystem.external.skinsrestorer

import net.skinsrestorer.api.event.SkinApplyEvent
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrHasCape
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrHasSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrSkinIs
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrSkinTextureHashIs
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrSkinTypeIs
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrSkinUrlMatches
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.ConditionSrSkinVariantIs
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrCancelSkinApply
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrClearSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrCopySkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrGenerateSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrRefreshSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrSetAppliedSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrSetSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrSetSkinFromTexture
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrStealSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.EffectSrUpdateSkinData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.FilterSrHasCape
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.FilterSrSkinName
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.FilterSrSkinTextureHash
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.FilterSrSkinType
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.FilterSrSkinVariant
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.MutatorSrSkinHashToText
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.MutatorSrSkinNameToText
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.MutatorSrSkinUrlToText
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.MutatorSrVictimSkinHashToText
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl.TriggerSrApplySkin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.holder.updateEffects
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the SkinsRestorer effects, triggers, filters, conditions and mutators.
 *
 * On load, subscribes to SkinsRestorer skin apply events so the skin cache is cleared and
 * player effects are refreshed whenever a new skin is applied.
 */
class SkinsRestorerProvider : EffectsSystemProvider {
    private var isSubscribed = false

    override fun getEffects(): List<Effect<*>> = listOf(
        EffectSrSetSkin,
        EffectSrSetSkinFromTexture,
        EffectSrClearSkin,
        EffectSrRefreshSkin,
        EffectSrCopySkin,
        EffectSrStealSkin,
        EffectSrUpdateSkinData,
        EffectSrGenerateSkin,
        EffectSrCancelSkinApply,
        EffectSrSetAppliedSkin
    )

    override fun getTriggers(): List<Trigger> = listOf(TriggerSrApplySkin)

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterSrSkinType,
        FilterSrSkinVariant,
        FilterSrSkinTextureHash,
        FilterSrSkinName,
        FilterSrHasCape
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionSrHasSkin,
        ConditionSrSkinIs,
        ConditionSrSkinTypeIs,
        ConditionSrSkinVariantIs,
        ConditionSrSkinTextureHashIs,
        ConditionSrSkinUrlMatches,
        ConditionSrHasCape
    )

    override fun getMutators(): List<Mutator<*>> = listOf(
        MutatorSrSkinHashToText,
        MutatorSrSkinUrlToText,
        MutatorSrSkinNameToText,
        MutatorSrVictimSkinHashToText
    )

    override fun onLoad(plugin: BaseEcoPlugin) {
        super.onLoad(plugin)

        subscribeToSkinChanges(plugin as EcoPlugin)
    }

    /*

    The sr_* conditions read the player's stored skin, so holders have to be
    refreshed whenever SkinsRestorer applies a new one. SkinApplyEvent isn't a
    bukkit event, so this can't be a listener on the conditions themselves.

     */

    private fun subscribeToSkinChanges(plugin: EcoPlugin) {
        if (isSubscribed) {
            return
        }

        val api = skinsRestorer ?: return

        isSubscribed = true

        api.eventBus.subscribe(plugin, SkinApplyEvent::class.java) { event ->
            val player = runCatching { event.getPlayer(Player::class.java) }.getOrNull()

            player?.let { handleSkinChange(plugin, it) }
        }
    }

    private fun handleSkinChange(plugin: EcoPlugin, player: Player) {
        invalidateSkinCache(player.uniqueId)

        plugin.scheduler.global().run {
            invalidateSkinCache(player.uniqueId)
            player.toDispatcher().updateEffects()
        }
    }
}
