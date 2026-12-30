package wiki.ecohub.modules.effectssystem.external.luckperms

import net.luckperms.api.LuckPerms
import net.luckperms.api.event.EventBus
import net.luckperms.api.event.LuckPermsEvent
import net.luckperms.api.event.context.ContextUpdateEvent
import net.luckperms.api.event.group.GroupCreateEvent
import net.luckperms.api.event.group.GroupDeleteEvent
import net.luckperms.api.event.log.LogNotifyEvent
import net.luckperms.api.event.messaging.CustomMessageReceiveEvent
import net.luckperms.api.event.node.NodeAddEvent
import net.luckperms.api.event.node.NodeClearEvent
import net.luckperms.api.event.node.NodeMutateEvent
import net.luckperms.api.event.node.NodeRemoveEvent
import net.luckperms.api.event.sync.ConfigReloadEvent
import net.luckperms.api.event.sync.PostSyncEvent
import net.luckperms.api.event.track.mutate.TrackAddGroupEvent
import net.luckperms.api.event.track.mutate.TrackRemoveGroupEvent
import net.luckperms.api.event.user.UserDataRecalculateEvent
import net.luckperms.api.event.user.UserFirstLoginEvent
import net.luckperms.api.event.user.UserLoadEvent
import net.luckperms.api.event.user.track.UserDemoteEvent
import net.luckperms.api.event.user.track.UserPromoteEvent
import net.luckperms.api.model.user.User
import net.luckperms.api.node.types.ChatMetaNode
import net.luckperms.api.node.Node
import net.luckperms.api.node.NodeType
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.EcoPlugin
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
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.PermissionCache
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.holder.updateEffects
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import java.util.UUID

/**
 * LuckPerms events are dispatched through its own event bus rather than through Bukkit,
 * so they cannot be listened to with @EventHandler on the triggers themselves. Instead,
 * everything is subscribed to here and fanned out to the triggers.
 *
 * The LuckPerms event bus fires asynchronously, so every dispatch is passed to the main
 * thread first, as effects are not thread-safe.
 */
internal object LuckPermsEventListener {
    /**
     * How long to wait for a first-time player to finish joining, in ticks.
     */
    private const val FIRST_LOGIN_DELAY = 20L

    /**
     * Implementation notes:
     * - `bus.subscribe(ecoPlugin, UserFirstLoginEvent::class.java) { event ->`: LuckPerms fires this while the player is still logging in, so it has to wait
     *   for them to actually be online before the trigger can be dispatched.
     * - `bus.subscribe(ecoPlugin, UserDataRecalculateEvent::class.java) { event...`: Conditions read from the LuckPerms cache, so effects have to be recalculated
     *   whenever that cache changes. This is not exposed as a trigger, as it fires
     *   far too often to be useful as one.
     */
    fun register(luckPerms: LuckPerms, ecoPlugin: EcoPlugin) {
        val bus = luckPerms.eventBus

        registerUserEvents(bus, ecoPlugin)
        registerLoginEvents(bus, ecoPlugin)
        registerGlobalEvents(bus, ecoPlugin)

        PermissionCache.enable()
    }

    private fun registerUserEvents(bus: EventBus, ecoPlugin: EcoPlugin) {
        bus.subscribe(ecoPlugin, UserPromoteEvent::class.java) { event ->
            dispatchForUser(event.user, event, TriggerLpPromote, text = event.groupTo.orElse(null))
        }

        bus.subscribe(ecoPlugin, UserDemoteEvent::class.java) { event ->
            dispatchForUser(event.user, event, TriggerLpDemote, text = event.groupTo.orElse(null))
        }

        bus.subscribe(ecoPlugin, NodeAddEvent::class.java) { event ->
            handleNodeMutate(event, event.node, isAdd = true)
        }

        bus.subscribe(ecoPlugin, NodeRemoveEvent::class.java) { event ->
            handleNodeMutate(event, event.node, isAdd = false)
        }

        bus.subscribe(ecoPlugin, NodeClearEvent::class.java) { event ->
            (event.target as? User)?.let { user ->
                dispatchForUser(user, event, TriggerLpNodeClear, value = event.nodes.size.toDouble())
            }
        }
    }

    private fun registerLoginEvents(bus: EventBus, ecoPlugin: EcoPlugin) {
        bus.subscribe(ecoPlugin, UserLoadEvent::class.java) { event ->
            dispatchForUser(event.user, event, TriggerLpUserLoad, text = event.user.username)
        }

        bus.subscribe(ecoPlugin, UserFirstLoginEvent::class.java) { event ->
            plugin.scheduler.global().runLater(FIRST_LOGIN_DELAY) {
                dispatchForUuid(event.uniqueId, event, TriggerLpFirstLogin, text = event.username)
            }
        }

        bus.subscribe(ecoPlugin, ContextUpdateEvent::class.java) { event ->
            event.getSubject(Player::class.java).ifPresent { player ->
                PermissionCache.invalidate(player.uniqueId)
                dispatchForUuid(player.uniqueId, event, TriggerLpContextUpdate)
            }
        }

        bus.subscribe(ecoPlugin, UserDataRecalculateEvent::class.java) { event ->
            PermissionCache.invalidate(event.user.uniqueId)

            Bukkit.getServer().getPlayer(event.user.uniqueId)?.let { player ->
                plugin.scheduler.onEntity(player).run { player.toDispatcher().updateEffects() }
            }
        }
    }

    private fun registerGlobalEvents(bus: EventBus, ecoPlugin: EcoPlugin) {
        bus.subscribe(ecoPlugin, CustomMessageReceiveEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpCustomMessage, text = event.payload)
        }

        bus.subscribe(ecoPlugin, GroupCreateEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpGroupCreate, text = event.group.name)
        }

        bus.subscribe(ecoPlugin, GroupDeleteEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpGroupDelete, text = event.groupName)
        }

        bus.subscribe(ecoPlugin, TrackAddGroupEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpTrackAddGroup, text = event.group)
        }

        bus.subscribe(ecoPlugin, TrackRemoveGroupEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpTrackRemoveGroup, text = event.group)
        }

        bus.subscribe(ecoPlugin, ConfigReloadEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpConfigReload)
        }

        bus.subscribe(ecoPlugin, PostSyncEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpPostSync)
        }

        bus.subscribe(ecoPlugin, LogNotifyEvent::class.java) { event ->
            dispatchGlobal(event, TriggerLpLogNotify, text = event.entry.description)
        }
    }

    private fun handleNodeMutate(event: NodeMutateEvent, node: Node, isAdd: Boolean) {
        val user = event.target as? User ?: return

        dispatchForUser(
            user,
            event,
            if (isAdd) TriggerLpNodeAdd else TriggerLpNodeRemove,
            text = node.key
        )

        when {
            NodeType.INHERITANCE.matches(node) -> dispatchForUser(
                user,
                event,
                if (isAdd) TriggerLpGroupAdd else TriggerLpGroupRemove,
                text = NodeType.INHERITANCE.cast(node).groupName
            )

            NodeType.PERMISSION.matches(node) -> dispatchForUser(
                user,
                event,
                if (isAdd) TriggerLpPermissionAdd else TriggerLpPermissionRemove,
                text = NodeType.PERMISSION.cast(node).permission
            )

            NodeType.META.matches(node) -> dispatchForUser(
                user,
                event,
                TriggerLpMetaChange,
                text = NodeType.META.cast(node).metaKey
            )

            NodeType.PREFIX.matches(node) -> dispatchChatMeta(user, event, TriggerLpPrefixChange, NodeType.PREFIX.cast(node))

            NodeType.SUFFIX.matches(node) -> dispatchChatMeta(user, event, TriggerLpSuffixChange, NodeType.SUFFIX.cast(node))
        }
    }

    private fun dispatchChatMeta(user: User, event: LuckPermsEvent, trigger: Trigger, node: ChatMetaNode<*, *>) {
        dispatchForUser(user, event, trigger, node.metaValue, node.priority.toDouble())
    }

    private fun dispatchForUser(
        user: User,
        event: LuckPermsEvent,
        trigger: Trigger,
        text: String? = null,
        value: Double = 1.0
    ) = dispatchForUuid(user.uniqueId, event, trigger, text, value)

    private fun dispatchForUuid(
        uuid: UUID,
        event: LuckPermsEvent,
        trigger: Trigger,
        text: String? = null,
        value: Double = 1.0
    ) {
        val player = Bukkit.getServer().getPlayer(uuid) ?: return

        plugin.scheduler.onEntity(player).run {
            trigger.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    location = player.location,
                    event = LuckPermsEventWrapper(event),
                    text = text,
                    value = value
                )
            )
        }
    }

    private fun dispatchGlobal(
        event: LuckPermsEvent,
        trigger: Trigger,
        text: String? = null,
        value: Double = 1.0
    ) {
        plugin.scheduler.global().run {
            trigger.dispatch(
                GlobalDispatcher,
                TriggerData(
                    dispatcher = GlobalDispatcher,
                    event = LuckPermsEventWrapper(event),
                    text = text,
                    value = value
                )
            )
        }
    }
}
