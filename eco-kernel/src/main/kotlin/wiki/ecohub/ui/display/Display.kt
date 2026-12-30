package wiki.ecohub.ui.display

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.jetbrains.annotations.ApiStatus
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.isEmptyStack
import wiki.ecohub.provider.ui.ExternalMenuService
import wiki.ecohub.ui.display.Display.PREFIX
import wiki.ecohub.ui.display.Display.revert
import wiki.ecohub.ui.display.lore.DisplayLines
import wiki.ecohub.ui.display.lore.DisplayLore
import wiki.ecohub.ui.display.lore.DisplayLoreBuilder
import wiki.ecohub.ui.display.lore.LegacyDisplayModules
import wiki.ecohub.ui.display.lore.LegacyLoreMatcher
import java.util.IdentityHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.Predicate

/**
 * Utility class to manage client-side item display.
 *
 * Packet display is not done on the main thread, so make sure
 * all your modules are thread-safe.
 */
object Display {
    /**
     * The prefix for client-side lore lines.
     */
    @Deprecated("Add display lines through DisplayLore from DisplayModule.display(DisplayContext), which marks them without text. eco still recognises lines starting with this prefix on stored items. Scheduled for removal in 2027.39.")
    @ApiStatus.ScheduledForRemoval(inVersion = "2027.39")
    const val PREFIX: String = DisplayLines.LEGACY_PREFIX

    /**
     * All registered modules.
     */
    private val REGISTRY = DisplayModuleRegistry()

    /**
     * Increases whenever displayed items may have changed, such as on reload.
     */
    private val GENERATION = AtomicInteger()

    /**
     * The persistent data key used to mark an item as finalized.
     */
    private val FINALIZE_KEY: NamespacedKey = NamespacedKeyUtils.createEcoKey("finalized")

    /**
     * Display on ItemStacks, with no player context.
     *
     * @param itemStack The item.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun render(itemStack: ItemStack): ItemStack = render(itemStack, null)

    /**
     * Display on ItemStacks.
     *
     * Restores an item that was already displayed, generates varargs from every registered
     * module, reverts the item, then runs every module's display in ascending weight order, with
     * modules adding lore through [DisplayLore]. Air is returned unchanged, and a stack with an
     * amount of zero or less is returned unchanged after reverting.
     *
     * If display changed anything, a record of it is written onto the item, so that
     * [revert] restores it exactly.
     *
     * @param itemStack The item.
     * @param player    The player to display for, or null for no player context.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun render(
        itemStack: ItemStack,
        player: Player?
    ): ItemStack = render(itemStack, player, null)

    /**
     * Display on ItemStacks, with a faster check for whether the item is in the open inventory.
     *
     * @param itemStack        The item.
     * @param player           The player to display for, or null for no player context.
     * @param inInventoryCheck Checks if the item is in the player's open inventory, or null to
     *                         search the inventory.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    @ApiStatus.Internal
    @Suppress("DEPRECATION")
    fun render(
        itemStack: ItemStack,
        player: Player?,
        inInventoryCheck: Predicate<ItemStack>?
    ): ItemStack {
        if (itemStack.type.isAir) {
            return itemStack
        }

        val recorder = Eco.get().getDisplayRecorder()
        val displayed = recorder.mirror(itemStack)
        displayMirror(displayed, player, inInventoryCheck, recorder)

        if (displayed !== itemStack) {
            if (itemStack.type != displayed.type) {
                itemStack.type = displayed.type
            }

            itemStack.amount = displayed.amount
            itemStack.itemMeta = displayed.itemMeta
        }

        return itemStack
    }

    @Suppress("DEPRECATION")
    private fun displayMirror(
        itemStack: ItemStack,
        player: Player?,
        inInventoryCheck: Predicate<ItemStack>?,
        recorder: DisplayRecorder
    ) {
        val modules = REGISTRY.getModules()
        recorder.restore(itemStack)
        val snapshot = itemStack.clone()
        val moduleVarArgs = IdentityHashMap<DisplayModule, Array<Any>>()

        for (module in modules) {
            moduleVarArgs[module] = module.generateVarArgs(itemStack)
        }

        revert(itemStack)

        if (itemStack.isEmptyStack) {
            return
        }

        val original = itemStack.clone()

        val properties = DisplayProperties(
            inInventory = isInInventory(original, player, inInventoryCheck),
            inGui = player != null && ExternalMenuService.hasOpenMenu(player),
            originalItem = original
        )

        val sync = LoreSync(
            recorder,
            itemStack,
            Eco.get().getEcoPlugin().configYml.getBool("display-legacy-prefix-marker")
        )
        var lore = DisplayLoreBuilder.ofForeign { sync.getLore() }

        for (module in modules) {
            val varargs = moduleVarArgs[module] ?: continue

            module.display(EcoDisplayContext(itemStack, player, properties, varargs, lore))

            if (LegacyDisplayModules.overridesLegacyDisplay(module)) {
                sync.syncLore(lore)

                module.display(itemStack, varargs)

                if (player != null) {
                    module.display(itemStack, player = player, args = varargs)
                    module.display(itemStack, player = player, properties = properties, args = varargs)
                }

                lore = sync.readBack(lore)
            }
        }

        lore.removeStaleLines()
        sync.finish(lore)

        recorder.record(itemStack, snapshot, lore.getDisplayIndices())
    }

    private fun isInInventory(
        original: ItemStack,
        player: Player?,
        inInventoryCheck: Predicate<ItemStack>?
    ): Boolean {
        if (player == null) {
            return false
        }

        if (inInventoryCheck != null) {
            return inInventoryCheck.test(original)
        }

        val inventory = player.openInventory.topInventory

        return inventory != null && inventory.contains(original)
    }

    /**
     * Display on ItemStacks and then finalize, with no player context.
     *
     * @param itemStack The item.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun displayAndFinalize(itemStack: ItemStack): ItemStack = finalize(render(itemStack, null))

    /**
     * Display on ItemStacks and then finalize.
     *
     * @param itemStack The item.
     * @param player    The player to display for, or null for no player context.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun displayAndFinalize(
        itemStack: ItemStack,
        player: Player?
    ): ItemStack = finalize(render(itemStack, player))

    /**
     * Revert on ItemStacks.
     *
     * Unfinalizes the item, strips the display lore, and then runs every registered module's
     * revert.
     *
     * An item carrying a display record is restored exactly from it instead, and module reverts
     * do not run. A record that is not valid, such as one not written by this server, is
     * removed and the item is reverted as if it had none.
     *
     * Display lines are identified on the components themselves, by the shape eco writes them
     * in - see [DisplayLines.isDisplayLine]. Lore added by other plugins is
     * left exactly as it was, including lines that happen to start with [PREFIX].
     *
     * With `use-legacy-lore-revert` enabled in eco's config, every line starting with
     * [PREFIX] is stripped instead, and the lore is round-tripped through legacy
     * strings, which discards anything legacy text can't represent (translatable lines, fonts,
     * hover and click events, sprites). This is how eco used to work.
     *
     * @param itemStack The item.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    @Suppress("DEPRECATION")
    fun revert(itemStack: ItemStack): ItemStack {
        val recorder = Eco.get().getDisplayRecorder()
        val restored = recorder.restore(itemStack)
        val fast = FastItemStack.wrap(itemStack)
        val container = fast.getPersistentDataContainer()

        if (container.has(FINALIZE_KEY, PersistentDataType.INTEGER)) {
            container.remove(FINALIZE_KEY)
        }

        if (restored) {
            return itemStack
        }

        if (Eco.get().getEcoPlugin().configYml.getBool("use-legacy-lore-revert")) {
            val lore = ArrayList(fast.getLore())
            if (lore.isNotEmpty() && lore.removeIf { it.startsWith(DisplayLines.LEGACY_PREFIX) }) {
                fast.setLore(lore)
            }
        } else if (recorder.mayHaveDisplayLines(itemStack)) {
            val lore = ArrayList(fast.getLoreComponents())
            if (lore.isNotEmpty() && lore.removeIf { DisplayLines.isDisplayLine(it) }) {
                fast.setLoreComponents(lore)
            }
        }

        for (module in REGISTRY.getModules()) {
            module.revert(itemStack)
        }

        return itemStack
    }

    /**
     * Finalize an ItemStack, marking it as not needing display again.
     *
     * Stackable items (max stack size greater than one) are returned unchanged, as the
     * finalize marker would prevent them from stacking.
     *
     * @param itemStack The item.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun finalize(itemStack: ItemStack): ItemStack {
        if (itemStack.type.maxStackSize > 1) {
            return itemStack
        }

        FastItemStack.wrap(itemStack)
            .getPersistentDataContainer()
            .set(FINALIZE_KEY, PersistentDataType.INTEGER, 1)

        return itemStack
    }

    /**
     * Unfinalize an ItemStack, removing the finalize marker.
     *
     * @param itemStack The item.
     * @return The same ItemStack, modified in place.
     */
    @JvmStatic
    fun unfinalize(itemStack: ItemStack): ItemStack {
        FastItemStack.wrap(itemStack)
            .getPersistentDataContainer()
            .remove(FINALIZE_KEY)

        return itemStack
    }

    /**
     * If an item is finalized.
     *
     * @param itemStack The item.
     * @return If finalized.
     */
    @JvmStatic
    fun isFinalized(itemStack: ItemStack): Boolean {
        return FastItemStack.wrap(itemStack)
            .getPersistentDataContainer()
            .has(FINALIZE_KEY, PersistentDataType.INTEGER)
    }

    /**
     * Register a new display module.
     *
     * Modules are ordered by [DisplayModule.getWeight], lowest first.
     *
     * @param module The module.
     */
    @JvmStatic
    fun registerDisplayModule(module: DisplayModule) {
        REGISTRY.register(module)
    }

    /**
     * Unregister a display module.
     *
     * @param module The module.
     */
    @JvmStatic
    fun unregisterDisplayModule(module: DisplayModule) {
        REGISTRY.unregister(module)
    }

    /**
     * If a lore line was added by eco's display.
     *
     * @param line The lore line.
     * @return If the line is a display line.
     */
    @JvmStatic
    fun isDisplayLine(line: Component): Boolean = DisplayLines.isDisplayLine(line)

    /**
     * The content of a lore line without eco's marker or [PREFIX].
     *
     * Use this when copying lore from a stored item, which may start with the prefix, into
     * [DisplayLore].
     *
     * @param line The lore line.
     * @return The content.
     */
    @JvmStatic
    fun stripDisplayMarker(line: Component): Component = DisplayLines.withoutPrefix(line)

    /**
     * The current display generation.
     *
     * @return The generation.
     */
    @JvmStatic
    @ApiStatus.Internal
    fun getGeneration(): Int = GENERATION.get()

    /**
     * Mark every cached display as out of date.
     */
    @JvmStatic
    @ApiStatus.Internal
    fun invalidate() {
        GENERATION.incrementAndGet()
    }

    /**
     * Keeps the lore on an item in step with the lore display modules build, so that it is only
     * written when modules changed it, and only read back when a legacy module changed it. Lore
     * that legacy modules changed is rendered once, after all modules.
     *
     * Converting lore to components is slow, so it is left until something asks for the lines.
     * Most items pass through display without any module looking at their lore.
     *
     * @param recorder     The display recorder.
     * @param itemStack    The item.
     * @param legacyPrefix If display lines get the legacy prefix.
     */
    private class LoreSync(
        /**
         * The display recorder.
         */
        private val recorder: DisplayRecorder,

        /**
         * The item.
         */
        private val itemStack: ItemStack,

        /**
         * If display lines get the legacy prefix.
         */
        private val legacyPrefix: Boolean
    ) {
        /**
         * The lore last read from or written to the item, or null if the lore in [loreState] has
         * not been needed yet.
         */
        private var lore: List<Component>? = null

        /**
         * The lore state of the item when the lore was last read or written.
         */
        private var loreState: Any? = recorder.getLoreState(itemStack)

        /**
         * If no legacy module changed the lore since it was last rendered.
         */
        private var rendered = true

        /**
         * Get the lore last read from or written to the item.
         *
         * @return The lore.
         */
        fun getLore(): List<Component> =
            this.lore ?: this.recorder.getLore(this.loreState).also { this.lore = it }

        /**
         * Write the built lore to the item, if it changed since it was last read or written.
         *
         * @param builder The lore builder.
         */
        fun syncLore(builder: DisplayLoreBuilder) {
            if (builder.isSynced() && !this.changedOnItem()) {
                return
            }

            this.render(builder)
        }

        /**
         * Write the built lore to the item after all modules, if it changed or a legacy module
         * changed it since it was last rendered.
         *
         * @param builder The lore builder.
         */
        fun finish(builder: DisplayLoreBuilder) {
            if (this.rendered) {
                this.syncLore(builder)
            } else {
                this.render(builder)
            }
        }

        private fun render(builder: DisplayLoreBuilder) {
            val renderedLore = builder.render(this.legacyPrefix)
            this.lore = renderedLore
            this.recorder.setLore(this.itemStack, renderedLore)
            this.loreState = this.recorder.getLoreState(this.itemStack)
            this.rendered = true
            builder.markSynced()
        }

        /**
         * Read back lore that a legacy module set on the item.
         *
         * @param builder The lore builder.
         * @return A builder matching the lore on the item.
         */
        fun readBack(builder: DisplayLoreBuilder): DisplayLoreBuilder {
            if (!this.changedOnItem()) {
                return builder
            }

            val itemLore = FastItemStack.wrap(this.itemStack).getLoreComponents()
            val matched = DisplayLoreBuilder(
                LegacyLoreMatcher.match(input = builder.getNodes(), renderedInput = this.getLore(), output = itemLore)
            )
            this.lore = itemLore
            this.loreState = this.recorder.getLoreState(this.itemStack)
            this.rendered = false
            matched.markSynced()

            return matched
        }

        private fun changedOnItem(): Boolean = this.recorder.getLoreState(this.itemStack) !== this.loreState
    }
}
