package wiki.ecohub.modules.effectssystem.external.luckperms

import org.bukkit.event.Listener
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpCanDemote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpCanPromote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpGroupCountAbove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpGroupWeightAbove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpHasContext
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpHasMeta
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpHasPermission
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpHasTemporaryNode
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpInGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpInTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpMetaAbove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpMetaBelow
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpMetaEquals
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpNodeExpiresWithin
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpPermissionTristate
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpPrefixIs
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpSuffixIs
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpTrackPositionAbove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpTrackPositionBelow
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpWeightAbove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpWeightBelow
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.ConditionLpWeightEquals
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpAddGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpAddPermission
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpClearNodes
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpDemote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpGivePermission
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpLogAction
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpPromote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpPushUserUpdate
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpRemoveGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpRemoveMeta
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpRemovePermission
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpSendCustomMessage
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpSetMeta
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpSetPrefix
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpSetPrimaryGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.EffectLpSetSuffix
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpCause
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpChannel
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpContext
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpDataType
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpIsNegated
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpIsTemporary
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpNodeType
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpPermission
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpSourceType
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.FilterLpTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToGroupDisplayName
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToMeta
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToPrefix
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToPrimaryGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToSuffix
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToTrackNextGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpTextToTrackPreviousGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpValueToGroupCount
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpValueToMeta
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpValueToTrackPosition
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.MutatorLpValueToWeight
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpConfigReload
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpContextUpdate
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpCustomMessage
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpDemote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpFirstLogin
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpGroupAdd
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpGroupCreate
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpGroupDelete
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpGroupRemove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpLogNotify
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpMetaChange
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpNodeAdd
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpNodeClear
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpNodeRemove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpPermissionAdd
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpPermissionRemove
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpPostSync
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpPrefixChange
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpPromote
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpSuffixChange
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpTrackAddGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpTrackRemoveGroup
import wiki.ecohub.modules.effectssystem.external.luckperms.impl.TriggerLpUserLoad
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the LuckPerms effects, triggers, filters, conditions and mutators.
 *
 * On load, subscribes [LuckPermsEventListener] to the LuckPerms event bus so the LuckPerms triggers can fire.
 */
class LuckPermsProvider : EffectsSystemProvider {
    private val enableListener = LuckPermsEnableListener(plugin)

    override fun getListeners(): Collection<Listener> = listOf(enableListener)

    override fun getEffects(): List<Effect<*>> = listOf(
        EffectLpAddGroup,
        EffectLpRemoveGroup,
        EffectLpSetPrimaryGroup,
        EffectLpAddPermission,
        EffectLpRemovePermission,
        EffectLpGivePermission,
        EffectLpClearNodes,
        EffectLpSetMeta,
        EffectLpRemoveMeta,
        EffectLpSetPrefix,
        EffectLpSetSuffix,
        EffectLpPromote,
        EffectLpDemote,
        EffectLpSendCustomMessage,
        EffectLpPushUserUpdate,
        EffectLpLogAction
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerLpPromote,
        TriggerLpDemote,
        TriggerLpGroupAdd,
        TriggerLpGroupRemove,
        TriggerLpPermissionAdd,
        TriggerLpPermissionRemove,
        TriggerLpMetaChange,
        TriggerLpPrefixChange,
        TriggerLpSuffixChange,
        TriggerLpNodeAdd,
        TriggerLpNodeRemove,
        TriggerLpNodeClear,
        TriggerLpFirstLogin,
        TriggerLpUserLoad,
        TriggerLpContextUpdate,
        TriggerLpCustomMessage,
        TriggerLpGroupCreate,
        TriggerLpGroupDelete,
        TriggerLpTrackAddGroup,
        TriggerLpTrackRemoveGroup,
        TriggerLpConfigReload,
        TriggerLpPostSync,
        TriggerLpLogNotify
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterLpGroup,
        FilterLpTrack,
        FilterLpNodeType,
        FilterLpPermission,
        FilterLpContext,
        FilterLpCause,
        FilterLpSourceType,
        FilterLpChannel,
        FilterLpDataType,
        FilterLpIsTemporary,
        FilterLpIsNegated
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionLpInGroup,
        ConditionLpGroupCountAbove,
        ConditionLpPermissionTristate,
        ConditionLpHasPermission,
        ConditionLpHasMeta,
        ConditionLpMetaEquals,
        ConditionLpMetaAbove,
        ConditionLpMetaBelow,
        ConditionLpPrefixIs,
        ConditionLpSuffixIs,
        ConditionLpWeightAbove,
        ConditionLpWeightBelow,
        ConditionLpWeightEquals,
        ConditionLpGroupWeightAbove,
        ConditionLpInTrack,
        ConditionLpTrackPositionAbove,
        ConditionLpTrackPositionBelow,
        ConditionLpCanPromote,
        ConditionLpCanDemote,
        ConditionLpHasContext,
        ConditionLpHasTemporaryNode,
        ConditionLpNodeExpiresWithin
    )

    override fun getMutators(): List<Mutator<*>> = listOf(
        MutatorLpTextToPrefix,
        MutatorLpTextToSuffix,
        MutatorLpTextToPrimaryGroup,
        MutatorLpTextToGroupDisplayName,
        MutatorLpTextToMeta,
        MutatorLpValueToMeta,
        MutatorLpValueToWeight,
        MutatorLpValueToGroupCount,
        MutatorLpValueToTrackPosition,
        MutatorLpTextToTrackNextGroup,
        MutatorLpTextToTrackPreviousGroup
    )

    override fun onLoad(plugin: BaseEcoPlugin) {
        super.onLoad(plugin)

        enableListener.subscribe()
    }
}
