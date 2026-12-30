package wiki.ecohub.rules.holder

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.entity.isReachable
import wiki.ecohub.game.entity.isRealPlayer
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.world.isOwned
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.runOwned
import wiki.ecohub.provider.protection.ExternalAFKService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.HolderStates.markAllProviders
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import wiki.ecohub.util.attempt
import java.util.Collections
import java.util.IdentityHashMap
import java.util.UUID

/**
 * The registry of [HolderState]s, and the flush that applies everything marked on them.
 *
 * The registry is only touched on the engine thread (the main thread, or the global region on
 * Folia); marks from other threads are queued. A state itself is only touched on the thread that
 * owns its dispatcher, which off Folia is the main thread too, so the flush hands each state's work
 * to its owner. Everything marked during a tick is applied at the start of the next one, after the
 * event that caused it.
 */
object HolderStates {
    private const val NPC_SWEEP_INTERVAL = 200

    // Classloaders of eco-based plugins disabled at runtime; their code must not run again.
    @Volatile
    private var unloadedClassLoaders: Set<ClassLoader> = emptySet()

    // In creation order, which a reset follows. Written only on the engine thread, read from owners.
    private val states: MutableMap<UUID, HolderState> = Collections.synchronizedMap(LinkedHashMap())

    private val dirty: MutableSet<HolderState> = Collections.synchronizedSet(LinkedHashSet())

    private val marks = HolderMarks()

    private val buckets = HolderBuckets()

    private val published = HolderReads.published

    private val admission = HolderAdmission(
        marks,
        admitted = { state ->
            state.admitted = true
            markDirty(state)
        },
        rejected = { remove(it) }
    )

    private val retrack: MutableSet<UUID> = Collections.synchronizedSet(LinkedHashSet())

    @Volatile
    private var resetRequested = false

    private var task: EcoTask? = null

    @Volatile
    private var shutdownSweepDone = false

    /**
     * The flush counter, used as the tick clock for ages.
     */
    @Volatile
    var tick = 0
        private set

    /** The settings in use, read again by [reloadSettings]. */
    @Volatile
    internal var settings = HolderSettings.DEFAULT
        private set

    /**
     * Read settings from config. Called on every reload.
     */
    fun reloadSettings() {
        val config = plugin.configYml
        val interval = config.getInt("refresh.entities.interval").coerceAtLeast(1)

        settings = HolderSettings.read(config)

        if (interval != HolderPolling.entityInterval || buckets.entityInterval != interval) {
            HolderPolling.entityInterval = interval
            buckets.resizeEntities(interval, states.values)
        }
    }

    /**
     * Start (or restart, after a reload cancelled it) the flush task, and track what exists.
     */
    fun start() {
        if (shutdownSweepDone) {
            return
        }

        task?.cancel()
        task = plugin.scheduler.global().runTimer(1, 1) { flush() }

        if (!states.containsKey(GlobalDispatcher.uuid)) {
            create(GlobalDispatcher, StateKind.GLOBAL)
        }

        for (player in Bukkit.getServer().onlinePlayers) {
            trackPlayer(player)
        }

        if (Platform.current.isFolia) {
            return
        }

        for (world in Bukkit.getServer().worlds) {
            for (entity in world.livingEntities) {
                trackEntity(entity)
            }
        }
    }

    /**
     * Run [action] on the thread that owns [state]'s dispatcher: now off Folia.
     */
    private inline fun onOwner(state: HolderState, crossinline action: () -> Unit) =
        state.dispatcher.runOwned { action() }

    /** The state of the dispatcher with [uuid], or null if it is not tracked. */
    internal fun stateOf(uuid: UUID): HolderState? = states[uuid]

    private inline fun withState(dispatcher: Dispatcher<*>, crossinline action: (HolderState) -> Unit) {
        marks.mark {
            val state = stateFor(dispatcher)
            if (state != null) {
                onOwner(state) {
                    action(state)
                    markDirty(state)
                }
            }
        }
    }

    /**
     * The state of [dispatcher], created on demand for a custom dispatcher that is not an entity.
     *
     * Implementation notes:
     * - `if (existing != null)`: A new object behind the same custom dispatcher, e.g. a re-placed minion.
     */
    private fun stateFor(dispatcher: Dispatcher<*>): HolderState? {
        val existing = states[dispatcher.uuid]

        if (existing != null && (existing.kind != StateKind.CUSTOM || existing.dispatcher.dispatcher === dispatcher.dispatcher)) {
            return existing
        }

        if (shutdownSweepDone || dispatcher.dispatcher is Entity || dispatcher === GlobalDispatcher) {
            return existing
        }

        if (existing != null) {
            remove(existing)
        }

        return create(dispatcher, StateKind.CUSTOM)
    }

    /** Queues [state] for the next flush, if it is admitted and still tracked. */
    internal fun markDirty(state: HolderState) = marks.onFlushThread {
        if (state.admitted && states[state.uuid] === state) {
            dirty += state
        }
    }

    /**
     * Mark a provider to be asked again for a dispatcher in the next flush.
     *
     * Does nothing if the provider is not registered or the dispatcher is not tracked.
     *
     * @param dispatcher The dispatcher.
     * @param provider The provider.
     * @param scope What the change touched, or null for everything.
     */
    fun markProvider(dispatcher: Dispatcher<*>, provider: HolderProvider, scope: SignalScope? = null) {
        withState(dispatcher) { state ->
            if (provider in registeredHolderProviders) {
                state.markProvider(provider, scope)
            }
        }
    }

    /**
     * Mark a provider to be asked again for every tracked dispatcher in the next flush.
     *
     * @param provider The provider.
     */
    fun markProviderEverywhere(provider: HolderProvider) {
        marks.mark {
            if (provider in registeredHolderProviders) {
                for (state in states.values) {
                    onOwner(state) {
                        state.markProvider(provider)
                        markDirty(state)
                    }
                }
            }
        }
    }

    /**
     * Mark [provider] on the dispatchers within [radius] of [location], on [owner], and on every
     * dispatcher it currently provides [holder] to.
     */
    fun markProviderNear(provider: HolderProvider, holder: Holder, owner: UUID, location: Location?, radius: Double) {
        marks.mark {
            val world = location?.world

            if (provider in registeredHolderProviders) {
                if (location == null || world == null) {
                    markNear(provider, holder, hashSetOf(owner))
                } else {
                    location.runOwned {
                        val nearby = hashSetOf(owner)
                        if (location.isReachable(radius)) {
                            world.getNearbyEntities(location, radius, radius, radius).mapTo(nearby) { it.uniqueId }
                        }

                        marks.onFlushThread { markNear(provider, holder, nearby) }
                    }
                }
            }
        }
    }

    private fun markNear(provider: HolderProvider, holder: Holder, nearby: Set<UUID>) {
        for (state in states.values) {
            onOwner(state) {
                if (state.uuid in nearby || state.provides(provider, holder)) {
                    state.markProvider(provider)
                    markDirty(state)
                }
            }
        }
    }

    /**
     * Mark every provider to be asked again for a dispatcher in the next flush.
     *
     * @param dispatcher The dispatcher.
     */
    fun markAllProviders(dispatcher: Dispatcher<*>) {
        withState(dispatcher) { it.markProviders(registeredHolderProviders) }
    }

    /**
     * As [markAllProviders], but not delayed by `refresh.cooldown`.
     */
    fun forceMarkAllProviders(dispatcher: Dispatcher<*>) {
        withState(dispatcher) { element ->
            element.markProviders(registeredHolderProviders)
            element.bypassCooldown = true
        }
    }

    /**
     * If [code] belongs to an eco-based plugin that was disabled at runtime.
     */
    fun isUnloaded(code: Any): Boolean {
        val loaders = unloadedClassLoaders
        return loaders.isNotEmpty() && code.javaClass.classLoader in loaders
    }

    /**
     * Mark every condition of a dispatcher to be checked again in the next flush.
     *
     * @param dispatcher The dispatcher.
     */
    fun markConditionsAll(dispatcher: Dispatcher<*>) {
        withState(dispatcher) { it.conditionDirtyAll = true }
    }

    /**
     * Mark the holders using a condition to be checked again for a dispatcher in the next flush.
     *
     * @param dispatcher The dispatcher.
     * @param condition The condition.
     * @param scope What the change touched, or null for everything.
     */
    fun markCondition(dispatcher: Dispatcher<*>, condition: Condition<*>, scope: SignalScope? = null) {
        withState(dispatcher) { it.markConditionHolders(setOf(condition), scope) }
    }

    /**
     * Signal a built-in [change] on a [dispatcher], touching only [scope], or everything if null.
     */
    fun signal(dispatcher: Dispatcher<*>, change: HolderChange, scope: SignalScope? = null) {
        withState(dispatcher) { element ->
            element.applySignal(change, scope)
            if (change == HolderChange.Respawn || change == HolderChange.WorldChange) {
                element.reloadAll = true
            }
        }
    }

    /**
     * Signal an inventory click touching [scope], or everything if null, rate limited by
     * `refresh.inventory-click.timeout`.
     */
    fun signalInventoryClick(dispatcher: Dispatcher<*>, scope: SignalScope? = null) {
        withState(dispatcher) { it.addPendingClick(scope) }
    }

    /**
     * Disable and re-enable every active effect from the current configuration, once, in the next
     * flush however many times it is requested.
     */
    fun resetAllStates() {
        marks.mark {
            resetRequested = true
        }
    }

    /**
     * Start tracking a real player, so their effects are enabled in the next flush.
     *
     * Does nothing for NPCs, already tracked players, or after the shutdown sweep.
     *
     * @param player The player.
     */
    fun trackPlayer(player: Player) {
        marks.onFlushThread {
            if (!shutdownSweepDone && player.isRealPlayer && !states.containsKey(player.uniqueId)) {
                create(player.toDispatcher(), StateKind.PLAYER)
            }
        }
    }

    /**
     * Track a mob or NPC player, stripping stale attribute modifiers before its effects are enabled.
     *
     * Implementation notes:
     * - `if (entity.isDead)`: Spawn events fire before the entity is in the world, so validity is checked on admission.
     * - `remove(existing)`: A new entity object with the same UUID, e.g. after a dimension change.
     */
    fun trackEntity(entity: LivingEntity, isNPC: Boolean = false) {
        marks.onFlushThread {
            val existing = states[entity.uniqueId]

            if (canTrack(entity, isNPC) && (existing == null || existing.dispatcher.dispatcher !== entity)) {
                existing?.let { remove(it) }

                create(entity.toDispatcher(), StateKind.ENTITY).needsCleanup = true
            }
        }
    }

    private fun canTrack(entity: LivingEntity, isNPC: Boolean): Boolean =
        !shutdownSweepDone && settings.entitiesEnabled && !entity.isDead && (isNPC || !entity.isRealPlayer)

    /**
     * Stop tracking [entity], disabling its active effects.
     */
    fun untrackEntity(entity: LivingEntity, isNPC: Boolean = false) {
        if (!isNPC && entity.isRealPlayer) {
            return
        }

        disableNowIfOwned(entity)

        marks.onFlushThread {
            val state = states[entity.uniqueId]
            if (state != null && state.dispatcher.dispatcher === entity) {
                remove(state)
            }
        }
    }

    /**
     * Stop tracking a player, disabling its active effects.
     */
    fun untrackPlayer(player: Player) {
        disableNowIfOwned(player)

        marks.onFlushThread {
            states[player.uniqueId]?.let { remove(it) }
        }
    }

    /**
     * On Folia, removal events fire on the entity's region, before the queued untrack reaches the
     * engine and while the entity can still be touched, so its effects are disabled there and then.
     */
    private fun disableNowIfOwned(entity: Entity) {
        if (marks.isFlushThread || !entity.isOwned()) {
            return
        }

        val state = states[entity.uniqueId] ?: return
        if (state.dispatcher.dispatcher !== entity || state.isRemoved) {
            return
        }

        state.isRemoved = true
        guarded("disable effects for ${state.uuid}") { state.disableAll() }
    }

    /**
     * Re-track an entity by UUID in the next flush.
     */
    fun retrack(uuid: UUID) {
        marks.onFlushThread {
            retrack += uuid
        }
    }

    // Implementation notes:
    // - `state.conditionsCheckedAt = tick`: Holders are evaluated when first provided, and effects were just enabled.
    // - `StateKind.CUSTOM ->`: Custom dispatchers are never polled, only updated when marked.
    private fun create(dispatcher: Dispatcher<*>, kind: StateKind): HolderState {
        val state = HolderState(dispatcher, kind)
        states[state.uuid] = state

        state.conditionsCheckedAt = tick
        state.repairedAt = tick
        state.reloadedAt = tick

        state.markProviders(registeredHolderProviders)

        when (kind) {
            StateKind.ENTITY -> {
                buckets.addEntity(state)
                admission.add(state)
            }

            StateKind.CUSTOM -> {
                state.admitted = true
                markDirty(state)
            }

            StateKind.PLAYER, StateKind.GLOBAL -> {
                buckets.addPlayer(state)
                state.admitted = true
                markDirty(state)
            }
        }

        return state
    }

    private fun remove(state: HolderState) {
        state.isRemoved = true

        if (states[state.uuid] === state) {
            states.remove(state.uuid)
        }

        dirty.remove(state)
        buckets.remove(state)

        disableOnOwner(state)

        if (!states.containsKey(state.uuid)) {
            published.remove(state.uuid)
        }
    }

    /**
     * Disable [state]'s effects on its owner, or, if a Folia entity is gone before that runs, where it
     * was removed, so per-dispatcher state held by effects is still released.
     */
    private fun disableOnOwner(state: HolderState) {
        val entity = state.dispatcher.dispatcher as? Entity
        if (entity == null || entity.isReachable()) {
            onOwner(state) { state.disableAll() }
            return
        }

        val disable = Runnable { guarded("disable effects for ${state.uuid}") { state.disableAll() } }
        plugin.scheduler.onEntity(entity).onRetired(disable).run(disable)
    }

    private fun flush() {
        if (shutdownSweepDone) {
            return
        }

        tick++

        marks.applyAll()

        marks.flush {
            if (resetRequested) {
                resetRequested = false
                beginReset()
            }

            retrackEntities()

            if (tick % NPC_SWEEP_INTERVAL == 0 && !HolderLifecycle.hasEntityAddEvent) {
                sweepNPCs()
            }

            visitBuckets()
            admitNewStates()
            processDirty()
        }
    }

    // Implementation notes:
    // - `StateKind.ENTITY -> if (state.admitted)`: Spread large mob counts over ticks, in the same budget as new states.
    // Players and the global dispatcher are reset when their bucket is next visited.
    private fun beginReset() {
        if (!settings.entitiesEnabled) {
            for (state in states.values.filter { it.kind == StateKind.ENTITY }) {
                remove(state)
            }
        }

        for (state in states.values.toList()) {
            onOwner(state) { state.resetPending = true }

            if (state.kind == StateKind.CUSTOM) {
                markDirty(state)
            } else if (state.kind == StateKind.ENTITY && state.admitted) {
                state.admitted = false
                dirty.remove(state)
                admission.add(state)
            }
        }
    }

    private fun retrackEntities() {
        if (retrack.isEmpty()) {
            return
        }

        val uuids = retrack.toList()
        retrack.clear()

        for (uuid in uuids) {
            val entity = Bukkit.getServer().getEntity(uuid) as? LivingEntity ?: continue
            trackEntity(entity)
        }
    }

    private fun sweepNPCs() {
        if (!settings.entitiesEnabled) {
            return
        }

        for (world in Bukkit.getServer().worlds) {
            for (entity in world.entities) {
                if (entity is Player && !entity.isRealPlayer && !states.containsKey(entity.uniqueId)) {
                    trackEntity(entity)
                }
            }
        }
    }

    private fun visitBuckets() {
        for (state in buckets.playersAt(tick)) {
            onOwner(state) {
                if (!isSkippedAsAfk(state)) {
                    visit(state)
                }
            }
        }

        for (state in buckets.entitiesAt(tick)) {
            if (state.admitted) {
                onOwner(state) { visitEntity(state) }
            }
        }
    }

    private fun isSkippedAsAfk(state: HolderState): Boolean {
        if (state.kind != StateKind.PLAYER || !settings.skipAFKPlayers || state.resetPending) {
            return false
        }

        val player = state.dispatcher.dispatcher as? Player ?: return false

        return ExternalAFKService.isAfk(player)
    }

    private fun visitEntity(state: HolderState) {
        val entity = state.dispatcher.dispatcher as? LivingEntity

        if (entity != null && entity.isValid) {
            visit(state)
        } else {
            marks.onFlushThread { remove(state) }
        }
    }

    private fun visit(state: HolderState) {
        if (state.isRemoved) {
            return
        }

        guarded("visit holders for ${state.uuid}") { state.visit(tick, settings) }
        if (state.hasWork) {
            markDirty(state)
        }
    }

    private fun admitNewStates() {
        var admitted = 0
        var remaining = admission.size

        while (admitted < settings.maxNewStatesPerTick && remaining-- > 0) {
            val state = admission.next() ?: break

            if (states[state.uuid] === state && !state.admitted) {
                onOwner(state) {
                    if (admission.admit(state)) {
                        admitted++
                    }
                }
            }
        }
    }

    private fun takeDirty(): List<HolderState> = synchronized(dirty) {
        dirty.toList().also { dirty.clear() }
    }

    private fun processDirty() {
        if (dirty.isEmpty()) {
            return
        }

        val batch = takeDirty()

        val now = System.currentTimeMillis()

        for (state in batch) {
            onOwner(state) { update(state, now) }
        }
    }

    private fun update(state: HolderState, now: Long) {
        if (state.isRemoved || states[state.uuid] !== state || !state.admitted) {
            return
        }

        var heldBack = false
        guarded("update holders for ${state.uuid}") {
            heldBack = state.update(tick, now, settings)
        }

        if (heldBack) {
            marks.onFlushThread { dirty += state }
        } else if (state.kind == StateKind.CUSTOM && state.isIdle) {
            marks.onFlushThread {
                if (states[state.uuid] === state) {
                    remove(state)
                }
            }
        }
    }

    /**
     * Apply what is marked on [dispatcher] now rather than in the next tick. Does nothing off the
     * main thread or during a holder update, where the changes are applied in the next tick.
     */
    fun flushNow(dispatcher: Dispatcher<*>) {
        if (!marks.isFlushThread || marks.isFlushing || !dispatcher.isOwned()) {
            return
        }

        val state = states[dispatcher.uuid] ?: return
        if (!dirty.remove(state)) {
            return
        }

        marks.flush { update(state, System.currentTimeMillis()) }
    }

    /** Publishes [state]'s applied holders and provider answers for reads from other threads. */
    internal fun publishHolders(state: HolderState) {
        if (states[state.uuid] === state) {
            published.publishHolders(state)
        }
    }

    /** Publishes [state]'s active effect blocks for reads from other threads. */
    internal fun publishActiveEffects(state: HolderState) {
        if (states[state.uuid] === state) {
            published.publishActiveEffects(state)
        }
    }

    /**
     * Disable every active effect and drop every state. Idempotent.
     *
     * Implementation notes:
     * - `} catch (_: Exception)`: The scheduler may already refuse.
     */
    fun shutdownSweep() {
        if (shutdownSweepDone) {
            return
        }

        shutdownSweepDone = true
        HolderLifecycle.isSweeping = true

        try {
            try {
                task?.cancel()
            } catch (_: Exception) {
            }
            task = null

            for (state in synchronized(states) { states.values.toList() }) {
                if (!canTouchNow(state)) {
                    continue
                }

                attempt {
                    state.disableAll()
                }.onFailure { e ->
                    e.printStackTrace()
                }
            }

            states.clear()
            dirty.clear()
            admission.clear()
            retrack.clear()
            marks.clear()
            published.clear()
        } finally {
            HolderLifecycle.isSweeping = false
        }
    }

    private fun canTouchNow(state: HolderState): Boolean {
        val target = state.dispatcher.dispatcher
        if (target is Entity) {
            return target.isReachable()
        }

        return state.dispatcher.location?.isReachable() != false
    }

    /**
     * Handle an eco-based [disabledPlugin] being disabled: the shutdown sweep while the server is
     * stopping, otherwise only that plugin's effects and providers are removed.
     */
    fun onPluginDisable(disabledPlugin: EcoPlugin) {
        if (shutdownSweepDone) {
            return
        }

        if (HolderLifecycle.isStopping()) {
            shutdownSweep()
            return
        }

        val classLoader = disabledPlugin.javaClass.classLoader
        unloadedClassLoaders = Collections.newSetFromMap(IdentityHashMap<ClassLoader, Boolean>()).apply {
            addAll(unloadedClassLoaders)
            add(classLoader)
        }
        val removed = unregisterHolderProviders { ownerClass(it).classLoader === classLoader }
        HolderSignals.unregisterOwnedBy(classLoader, removed)
        unregisterHolderFunctions(classLoader)

        for (state in synchronized(states) { states.values.toList() }) {
            onOwner(state) { state.disableOwnedBy(classLoader, removed) }
        }

        plugin.logger.warning(
            "${disabledPlugin.name} was disabled while the server is running; its effects have been disabled. " +
                    "A restart is required to use it again."
        )
    }

    /**
     * The class that owns [provider], used to find the plugin that registered it.
     */
    private fun ownerClass(provider: HolderProvider): Class<*> = when (provider) {
        is GenericHolderProvider -> provider.function.javaClass
        is ItemHolderFinder<*>.ItemHolderFinderProvider -> provider.finderClass
        else -> provider.javaClass
    }
}
