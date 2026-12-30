package wiki.ecohub.ui.display

/**
 * The registered display modules, ordered by weight.
 *
 * Displays run on netty threads while modules are registered on the main thread, so the list is
 * replaced rather than modified, and readers always see a complete snapshot.
 */
internal class DisplayModuleRegistry {
    /**
     * The current snapshot.
     */
    @Volatile
    private var modules: List<DisplayModule> = emptyList()

    /**
     * Register a module.
     *
     * @param module The module.
     */
    @Synchronized
    fun register(module: DisplayModule) {
        val updated = ArrayList(this.modules)
        updated.add(module)
        updated.sortWith(Comparator.comparingInt(DisplayModule::getWeight))
        this.modules = updated.toList()
    }

    /**
     * Unregister a module.
     *
     * @param module The module.
     */
    @Synchronized
    fun unregister(module: DisplayModule) {
        val updated = ArrayList(this.modules)
        updated.remove(module)
        this.modules = updated.toList()
    }

    /**
     * The modules, lowest weight first.
     *
     * @return The modules.
     */
    fun getModules(): List<DisplayModule> = this.modules
}
