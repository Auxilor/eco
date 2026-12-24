package com.willfp.eco.core;

import com.google.common.base.Preconditions;
import com.willfp.eco.core.actionbar.ActionBarProvider;
import com.willfp.eco.core.actionbar.PersistentActionBar;
import com.willfp.eco.core.bossbar.TemporaryBossBar;
import com.willfp.eco.core.command.CommandBase;
import com.willfp.eco.core.command.PluginCommandBase;
import com.willfp.eco.core.command.impl.PluginCommand;
import com.willfp.eco.core.config.ConfigType;
import com.willfp.eco.core.config.interfaces.Config;
import com.willfp.eco.core.config.interfaces.LoadableConfig;
import com.willfp.eco.core.config.updating.ConfigHandler;
import com.willfp.eco.core.data.ExtendedPersistentDataContainer;
import com.willfp.eco.core.data.PlayerProfile;
import com.willfp.eco.core.data.PlayerProfileResolver;
import com.willfp.eco.core.data.ServerProfile;
import com.willfp.eco.core.data.keys.PersistentDataKey;
import com.willfp.eco.core.datapack.DatapackContributor;
import com.willfp.eco.core.datapack.DatapackHandle;
import com.willfp.eco.core.datapack.InstallResult;
import com.willfp.eco.core.display.DisplayRecorder;
import com.willfp.eco.core.drops.DropQueue;
import com.willfp.eco.core.enchant.CustomEnchantment;
import com.willfp.eco.core.enchant.VanillaEnchantmentOverrides;
import com.willfp.eco.core.entities.ai.EntityController;
import com.willfp.eco.core.events.EventManager;
import com.willfp.eco.core.experience.ExperienceBar;
import com.willfp.eco.core.experience.ExperienceBarProvider;
import com.willfp.eco.core.extensions.ExtensionLoader;
import com.willfp.eco.core.factory.MetadataValueFactory;
import com.willfp.eco.core.factory.NamespacedKeyFactory;
import com.willfp.eco.core.factory.RunnableFactory;
import com.willfp.eco.core.fast.FastItemStack;
import com.willfp.eco.core.gui.menu.Menu;
import com.willfp.eco.core.gui.menu.MenuBuilder;
import com.willfp.eco.core.gui.menu.MenuType;
import com.willfp.eco.core.gui.slot.SlotBuilder;
import com.willfp.eco.core.gui.slot.functional.SlotProvider;
import com.willfp.eco.core.gui.view.LocationViewBuilder;
import com.willfp.eco.core.gui.view.MerchantViewBuilder;
import com.willfp.eco.core.gui.view.ViewBuilder;
import com.willfp.eco.core.integrations.hologram.Hologram;
import com.willfp.eco.core.integrations.hologram.HologramOptions;
import com.willfp.eco.core.items.ItemComponentResult;
import com.willfp.eco.core.items.TestableItem;
import com.willfp.eco.core.leaderboard.Leaderboard;
import com.willfp.eco.core.leaderboard.LeaderboardValueProvider;
import com.willfp.eco.core.leaderboard.PlayerbaseTally;
import com.willfp.eco.core.leaderboard.TallyProvider;
import com.willfp.eco.core.math.ExpressionEnvironment;
import com.willfp.eco.core.packet.Packet;
import com.willfp.eco.core.placeholder.context.PlaceholderContext;
import com.willfp.eco.core.proxy.ProxyFactory;
import com.willfp.eco.core.scheduling.Scheduler;
import com.willfp.eco.core.version.Version;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Holds the instance of eco for bridging between the frontend and backend.
 * <p>
 * <strong>Do not use this in your plugins!</strong> It can and will contain
 * breaking changes between minor versions and even patches, and you will create compatibility
 * issues by depending on it. All parts of this have been abstracted into logically named API
 * components that you can use instead.
 *
 * @see Eco#get()
 */
@ApiStatus.Internal
public interface Eco {

    /**
     * Create a scheduler.
     *
     * @param plugin The plugin.
     * @return The scheduler.
     */
    @NotNull
    Scheduler createScheduler(@NotNull EcoPlugin plugin);

    /**
     * Create an event manager.
     *
     * @param plugin The plugin.
     * @return The event manager.
     */
    @NotNull
    EventManager createEventManager(@NotNull EcoPlugin plugin);

    /**
     * Create a NamespacedKey factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    @NotNull
    NamespacedKeyFactory createNamespacedKeyFactory(@NotNull EcoPlugin plugin);

    /**
     * Create a MetadataValue factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    @NotNull
    MetadataValueFactory createMetadataValueFactory(@NotNull EcoPlugin plugin);

    /**
     * Create a Runnable factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    @NotNull
    RunnableFactory createRunnableFactory(@NotNull EcoPlugin plugin);

    /**
     * Create an ExtensionLoader.
     *
     * @param plugin The plugin.
     * @return The extension loader.
     */
    @NotNull
    ExtensionLoader createExtensionLoader(@NotNull EcoPlugin plugin);

    /**
     * Create a config handler.
     *
     * @param plugin The plugin.
     * @return The handler.
     */
    @NotNull
    ConfigHandler createConfigHandler(@NotNull EcoPlugin plugin);

    /**
     * Create a logger.
     *
     * @param plugin The plugin.
     * @return The logger.
     */
    @NotNull
    Logger createLogger(@NotNull EcoPlugin plugin);

    /**
     * Get NOOP logger.
     *
     * @return The logger.
     */
    @NotNull
    Logger getNOOPLogger();

    /**
     * Create a PAPI integration.
     *
     * @param plugin The plugin.
     */
    void createPAPIIntegration(@NotNull EcoPlugin plugin);

    /**
     * Create a proxy factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    @NotNull
    ProxyFactory createProxyFactory(@NotNull EcoPlugin plugin);

    /**
     * Get eco Spigot plugin.
     *
     * @return The plugin.
     */
    @NotNull
    EcoPlugin getEcoPlugin();

    /**
     * Create PluginCommandBase implementation of {@link PluginCommand}.
     *
     * @param parentDelegate The enclosing class of this implementation.
     * @param plugin         The plugin.
     * @param name           The name of the command.
     * @param permission     The permission of the command.
     * @param playersOnly    If the command is players only.
     * @return The PluginCommandBase implementation.
     */
    @NotNull
    PluginCommandBase createPluginCommand(@NotNull PluginCommandBase parentDelegate,
                                          @NotNull EcoPlugin plugin,
                                          @NotNull String name,
                                          @NotNull String permission,
                                          boolean playersOnly);

    /**
     * Create CommandBase implementation of {@link com.willfp.eco.core.command.impl.Subcommand Subcommand}.
     *
     * @param parentDelegate The enclosing class of this implementation.
     * @param plugin         The plugin.
     * @param name           The name of the command.
     * @param permission     The permission of the command.
     * @param playersOnly    If the command is players only.
     * @return The CommandBase implementation.
     */
    @NotNull
    CommandBase createSubcommand(@NotNull CommandBase parentDelegate,
                                 @NotNull EcoPlugin plugin,
                                 @NotNull String name,
                                 @NotNull String permission,
                                 boolean playersOnly);

    /**
     * Updatable config.
     *
     * @param configName            The name of the config.
     * @param plugin                The plugin.
     * @param subDirectoryPath      The subdirectory path.
     * @param source                The class that owns the resource.
     * @param removeUnused          Whether keys not present in the default config should be removed on update.
     * @param type                  The config type.
     * @param updateBlacklist       Substring of keys to not add/remove keys for.
     * @param requiresChangesToSave If the config must be changed in order to save the config.
     * @return The config implementation.
     */
    @NotNull
    LoadableConfig createUpdatableConfig(@NotNull String configName,
                                         @NotNull PluginLike plugin,
                                         @NotNull String subDirectoryPath,
                                         @NotNull Class<?> source,
                                         boolean removeUnused,
                                         @NotNull ConfigType type,
                                         boolean requiresChangesToSave,
                                         @NotNull String... updateBlacklist);

    /**
     * Create the lang config for a plugin, selecting the language set in eco's config.yml.
     *
     * @param plugin The plugin.
     * @return The config implementation.
     */
    @NotNull
    LoadableConfig createLangConfig(@NotNull EcoPlugin plugin);

    /**
     * Loadable config.
     *
     * @param configName            The name of the config.
     * @param plugin                The plugin.
     * @param subDirectoryPath      The subdirectory path.
     * @param source                The class that owns the resource.
     * @param type                  The config type.
     * @param requiresChangesToSave If the config must be changed in order to save the config.
     * @return The config implementation.
     */
    @NotNull
    LoadableConfig createLoadableConfig(@NotNull String configName,
                                        @NotNull PluginLike plugin,
                                        @NotNull String subDirectoryPath,
                                        @NotNull Class<?> source,
                                        @NotNull ConfigType type,
                                        boolean requiresChangesToSave);

    /**
     * Create config.
     *
     * @param config The handle.
     * @return The config implementation.
     */
    @NotNull
    Config wrapConfigurationSection(@NotNull ConfigurationSection config);

    /**
     * Create config.
     *
     * @param values The values.
     * @param type   The config type.
     * @return The config implementation.
     */
    @NotNull
    Config createConfig(@NotNull Map<String, Object> values,
                        @NotNull ConfigType type);

    /**
     * Create config.
     *
     * @param contents The file contents.
     * @param type     The type.
     * @return The config implementation.
     */
    @NotNull
    Config createConfig(@NotNull String contents,
                        @NotNull ConfigType type);

    /**
     * Create a Drop Queue.
     *
     * @param player The player.
     * @return The drop queue.
     */
    @NotNull
    DropQueue createDropQueue(@NotNull Player player);

    /**
     * Create slot builder.
     *
     * @param provider The provider.
     * @return The builder.
     */
    @NotNull
    SlotBuilder createSlotBuilder(@NotNull SlotProvider provider);

    /**
     * Create menu builder.
     *
     * @param rows The amount of rows.
     * @param type The type.
     * @return The builder.
     */
    @NotNull
    MenuBuilder createMenuBuilder(int rows,
                                  @NotNull MenuType type);

    /**
     * Combine the state of two menus together.
     *
     * @param base       The base menu.
     * @param additional The additional state.
     * @return The menu.
     */
    @NotNull
    Menu blendMenuState(@NotNull Menu base,
                        @NotNull Menu additional);

    /**
     * Create a view builder.
     *
     * @param type The menu type.
     * @param <V>  The type of view created by the builder.
     * @return The builder.
     */
    @NotNull
    <V extends InventoryView> ViewBuilder<V> createViewBuilder(
            @NotNull org.bukkit.inventory.MenuType.Typed<V, ? extends InventoryViewBuilder<V>> type
    );

    /**
     * Create a view builder for a menu type backed by a block in the world.
     *
     * @param type The menu type.
     * @param <V>  The type of view created by the builder.
     * @return The builder.
     */
    @NotNull
    <V extends InventoryView> LocationViewBuilder<V> createLocationViewBuilder(
            @NotNull org.bukkit.inventory.MenuType.Typed<V, LocationInventoryViewBuilder<V>> type
    );

    /**
     * Create a view builder for the merchant (villager trading) menu type.
     *
     * @return The builder.
     */
    @NotNull
    MerchantViewBuilder<MerchantView> createMerchantViewBuilder();

    /**
     * Clean up ClassLoader (etc.) to allow PlugMan support.
     *
     * @param plugin The plugin to clean up.
     */
    void clean(@NotNull EcoPlugin plugin);

    /**
     * Add new plugin.
     *
     * @param plugin The plugin.
     */
    void addNewPlugin(@NotNull EcoPlugin plugin);

    /**
     * Register a plugin that failed to load because it requires a newer version of eco
     * than the one that is running.
     *
     * @param pluginName      The name of the plugin.
     * @param requiredVersion The version of eco that the plugin requires.
     */
    void registerOutdatedPlugin(@NotNull String pluginName,
                                @NotNull Version requiredVersion);

    /**
     * Get plugin by name.
     *
     * @param name The name.
     * @return The plugin.
     */
    @Nullable
    EcoPlugin getPluginByName(@NotNull String name);

    /**
     * Get all loaded eco plugins.
     *
     * @return A list of plugin names in lowercase.
     */
    @NotNull
    List<String> getLoadedPlugins();

    /**
     * Create a FastItemStack.
     *
     * @param itemStack The base ItemStack.
     * @return The FastItemStack.
     */
    @NotNull
    FastItemStack createFastItemStack(@NotNull ItemStack itemStack);

    /**
     * Get the display recorder.
     *
     * @return The recorder.
     */
    @NotNull
    DisplayRecorder getDisplayRecorder();

    /**
     * Send displayed items to players again, after a reload.
     */
    void requestDisplayRefresh();

    /**
     * Register bStats metrics.
     *
     * @param plugin The plugin.
     */
    void registerBStats(@NotNull EcoPlugin plugin);

    /**
     * Get Adventure audiences.
     *
     * @return The audiences.
     */
    @Nullable
    BukkitAudiences getAdventure();

    /**
     * Register a persistent data key to be stored.
     *
     * @param key The key.
     */
    void registerPersistentKey(@NotNull PersistentDataKey<?> key);

    /**
     * Get all registered keys.
     *
     * @return The keys.
     */
    @NotNull
    Set<PersistentDataKey<?>> getRegisteredPersistentDataKeys();

    /**
     * Load a player profile.
     *
     * @param uuid The UUID.
     * @return The profile.
     */
    @NotNull
    PlayerProfile loadPlayerProfile(@NotNull UUID uuid);

    /**
     * Load the server profile.
     *
     * @return The profile.
     */
    @NotNull
    ServerProfile getServerProfile();

    /**
     * Set the resolver used to decide which UUID a player's data is stored against.
     *
     * @param resolver The resolver, or null to store data against the player's own UUID.
     */
    void setPlayerProfileResolver(@Nullable PlayerProfileResolver resolver);

    /**
     * Get the resolver used to decide which UUID a player's data is stored against.
     *
     * @return The resolver, resolving to the player's own UUID if none has been set.
     */
    @NotNull
    PlayerProfileResolver getPlayerProfileResolver();

    /**
     * Get every UUID with saved profile data in the server's configured data handler.
     * <p>
     * This is a blocking operation and must not be called on the main thread.
     * <p>
     * The uuids come from the <b>default</b> handler only, never from the local one. A key
     * declared as saved locally is read from local storage, so a leaderboard over such a key on
     * a server with a remote default handler sees an incomplete playerbase: players who exist
     * only in local storage are never enumerated, and so are never ranked. Unioning both
     * handlers is deliberately not done, because it would make every refresh pay for two full
     * enumerations.
     *
     * @return The uuids.
     */
    @NotNull
    Set<UUID> getSavedProfileUUIDs();

    /**
     * Run an action that uses a player's profile, then drop the profile from the in-memory cache
     * once no other such action is using it and its writes are saved.
     * <p>
     * The profile is kept while the player is online.
     *
     * @param uuid   The player's UUID.
     * @param action The action.
     */
    void runWithTransientProfile(@NotNull UUID uuid,
                                 @NotNull Runnable action);

    /**
     * Read a key for many profiles at once, bypassing the in-memory profile cache.
     * <p>
     * This is a blocking operation and must not be called on the main thread. Unlike
     * {@link com.willfp.eco.core.data.Profile#read}, it does not load or retain a profile
     * object per uuid, so it is safe to call across the entire playerbase.
     *
     * @param uuids The uuids.
     * @param key   The key.
     * @param <T>   The type of the key.
     * @return The values, keyed by uuid; uuids with no stored value are omitted.
     */
    @NotNull
    <T> Map<UUID, T> readAllProfileValues(@NotNull Set<UUID> uuids,
                                          @NotNull PersistentDataKey<T> key);

    /**
     * Read several keys for many profiles at once, bypassing the in-memory profile cache.
     * <p>
     * Loads and retains nothing, exactly as
     * {@link #readAllProfileValues(Set, PersistentDataKey)} does, but reads every key stored in
     * the same table in one query rather than making a separate pass per key. This is a blocking
     * operation and must not be called on the main thread.
     *
     * @param uuids The uuids.
     * @param keys  The keys.
     * @return The values, keyed by key and then by uuid; uuids with no stored value are omitted.
     */
    @NotNull
    Map<PersistentDataKey<?>, Map<UUID, Object>> readAllProfileValuesForKeys(@NotNull Set<UUID> uuids,
                                                                             @NotNull Collection<PersistentDataKey<?>> keys);

    /**
     * Register a leaderboard.
     *
     * @param plugin   The plugin that owns the leaderboard.
     * @param id       The ID of the leaderboard, unique within the plugin.
     * @param provider The provider of the values to rank by.
     * @return The leaderboard.
     */
    @NotNull
    Leaderboard registerLeaderboard(@NotNull EcoPlugin plugin,
                                    @NotNull String id,
                                    @NotNull LeaderboardValueProvider provider);

    /**
     * Register a leaderboard ranking players by a numeric persistent data key.
     *
     * @param plugin The plugin that owns the leaderboard.
     * @param id     The ID of the leaderboard, unique within the plugin.
     * @param key    The key to rank by.
     * @return The leaderboard.
     * @throws IllegalArgumentException If the key is of a type that can never yield a number.
     */
    @NotNull
    Leaderboard registerKeyLeaderboard(@NotNull EcoPlugin plugin,
                                       @NotNull String id,
                                       @NotNull PersistentDataKey<?> key);

    /**
     * Get a leaderboard by its fully qualified ID.
     *
     * @param id The ID, as {@code plugin:id}.
     * @return The leaderboard, or null if none is registered under that ID.
     */
    @Nullable
    Leaderboard getLeaderboard(@NotNull String id);

    /**
     * Get every registered leaderboard.
     *
     * @return The leaderboards.
     */
    @NotNull
    Collection<Leaderboard> getLeaderboards();

    /**
     * Unregister every leaderboard owned by a plugin.
     *
     * @param plugin The plugin.
     */
    void unregisterLeaderboards(@NotNull EcoPlugin plugin);

    /**
     * Register a playerbase tally.
     *
     * @param plugin   The plugin that owns the tally.
     * @param id       The ID of the tally, unique within the plugin.
     * @param provider The provider of the bucket counts.
     * @return The tally.
     */
    @NotNull
    PlayerbaseTally registerTally(@NotNull EcoPlugin plugin,
                                  @NotNull String id,
                                  @NotNull TallyProvider provider);

    /**
     * Get a playerbase tally by its fully qualified ID.
     *
     * @param id The ID, as {@code plugin:id}.
     * @return The tally, or null if none is registered under that ID.
     */
    @Nullable
    PlayerbaseTally getTally(@NotNull String id);

    /**
     * Get every registered playerbase tally.
     *
     * @return The tallies.
     */
    @NotNull
    Collection<PlayerbaseTally> getTallies();

    /**
     * Register a persistent action bar.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    @NotNull
    PersistentActionBar registerPersistentActionBar(@NotNull EcoPlugin plugin,
                                                    @NotNull String id,
                                                    int priority,
                                                    @NotNull ActionBarProvider provider);

    /**
     * Render and send a player's persistent action bar on the next tick, even if unchanged.
     *
     * @param player The player.
     */
    void refreshPersistentActionBar(@NotNull Player player);

    /**
     * Register an experience bar.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    @NotNull
    ExperienceBar registerExperienceBar(@NotNull EcoPlugin plugin,
                                        @NotNull String id,
                                        int priority,
                                        @NotNull ExperienceBarProvider provider);

    /**
     * Render a player's experience bar now. Call this from the player's own thread.
     *
     * @param player The player.
     */
    void refreshExperienceBar(@NotNull Player player);

    /**
     * Show a temporary boss bar to a player.
     *
     * @param plugin The plugin that owns the bar.
     * @param player The player.
     * @param id     The ID of the bar, unique per player within the plugin.
     * @param bar    The bar.
     */
    void showTemporaryBossBar(@NotNull EcoPlugin plugin,
                              @NotNull Player player,
                              @NotNull String id,
                              @NotNull TemporaryBossBar bar);

    /**
     * Create dummy entity - never spawned, exists purely in code.
     * <p>
     * On Folia, the calling thread must own the region containing the location. Call this
     * from inside a task scheduled on that region.
     *
     * @param location The location.
     * @return The entity.
     */
    @NotNull
    Entity createDummyEntity(@NotNull Location location);

    /**
     * Create a hologram.
     * <p>
     * On Folia, the calling thread must own the region containing the location. Call this
     * from inside a task scheduled on that region.
     *
     * @param location The location.
     * @param options  The hologram options.
     * @return The hologram.
     */
    @NotNull
    Hologram createHologram(@NotNull Location location,
                            @NotNull HologramOptions options);

    /**
     * Create a {@link NamespacedKey} quickly.
     * <p>
     * Bypasses the constructor, allowing for the creation of invalid keys, therefore this is
     * considered unsafe and should only be called after the key has been confirmed to be valid.
     *
     * @param namespace The namespace.
     * @param key       The key.
     * @return The key.
     */
    @NotNull
    NamespacedKey createNamespacedKey(@NotNull String namespace,
                                      @NotNull String key);

    /**
     * Return or get props for a plugin.
     *
     * @param existing The existing constructor props.
     * @param plugin   The plugin.
     * @return The props.
     */
    @NotNull
    PluginProps getProps(@Nullable PluginProps existing,
                         @NotNull Class<? extends EcoPlugin> plugin);

    /**
     * Format a string with MiniMessage.
     *
     * @param message The message.
     * @return The formatted string.
     */
    @NotNull
    String formatMiniMessage(@NotNull String message);

    /**
     * Create controlled entity from a mob.
     * <p>
     * On Folia, the calling thread must own the region containing the entity, and so must
     * every later call on the returned controller: it mutates the entity's AI goals.
     *
     * @param mob The mob.
     * @param <T> The mob type.
     * @return The controlled entity.
     */
    @NotNull <T extends Mob> EntityController<T> createEntityController(@NotNull T mob);

    /**
     * Adapt base PDC to extended PDC.
     *
     * @param container The container.
     * @return The extended container.
     */
    @NotNull
    ExtendedPersistentDataContainer adaptPdc(@NotNull PersistentDataContainer container);

    /**
     * Create new PDC.
     *
     * @return The container.
     */
    @NotNull
    PersistentDataContainer newPdc();

    /**
     * Get item from SNBT.
     *
     * @param snbt The NBT string.
     * @return The ItemStack, or null if invalid.
     */
    @Nullable
    ItemStack fromSNBT(@NotNull String snbt);

    /**
     * Convert item to SNBT.
     *
     * @param itemStack The item.
     * @return The NBT string.
     */
    @NotNull
    String toSNBT(@NotNull ItemStack itemStack);

    /**
     * Make TestableItem from SNBT.
     *
     * @param snbt The NBT string.
     * @return The TestableItem.
     */
    @NotNull
    TestableItem testableItemFromSNBT(@NotNull String snbt);

    /**
     * Apply data components to an item.
     * <p>
     * Components use the same format as item components in commands, keyed by
     * component id (for example <code>minecraft:attribute_modifiers</code>) and
     * valued with plain objects: maps, lists, strings, numbers, and booleans.
     * <p>
     * Setting <code>minecraft:attribute_modifiers</code> merges with the base
     * item's own modifiers rather than replacing them outright: a configured
     * modifier replaces the default for the same attribute and slot, and any
     * default it says nothing about is kept. Every other component replaces the
     * item's value for that component.
     *
     * @param item       The item.
     * @param components The components to apply.
     * @return The result, holding the new item and any components that failed.
     */
    @NotNull
    ItemComponentResult withComponents(@NotNull ItemStack item,
                                       @NotNull Map<String, Object> components);

    /**
     * Get the data components on an item.
     *
     * @param item The item.
     * @return The components, keyed by component id.
     */
    @NotNull
    Map<String, Object> getComponents(@NotNull ItemStack item);

    /**
     * Get a data component on an item.
     *
     * @param item The item.
     * @param key  The component id, for example <code>minecraft:food</code>.
     * @return The component value, or null if the item does not have it.
     */
    @Nullable
    Object getComponent(@NotNull ItemStack item,
                        @NotNull String key);

    /**
     * Remove data components from an item.
     * <p>
     * Removing a component the item does not have does nothing, and unknown
     * component ids are skipped.
     *
     * @param item The item.
     * @param keys The component ids to remove.
     * @return A copy of the item without those components.
     */
    @NotNull
    ItemStack removeComponents(@NotNull ItemStack item,
                               @NotNull Collection<String> keys);

    /**
     * Get the texture of a skull.
     *
     * @param meta The skull meta.
     * @return The texture, or null if not found.
     */
    @Nullable
    String getSkullTexture(@NotNull SkullMeta meta);

    /**
     * Set the texture of a skull.
     *
     * @param meta   The skull meta.
     * @param base64 The texture.
     */
    void setSkullTexture(@NotNull SkullMeta meta,
                         @NotNull String base64);

    /**
     * Get the current server TPS.
     *
     * @return The TPS.
     */
    double getTPS();

    /**
     * Get if the thread calling this owns the region containing a location.
     * <p>
     * Always true off Folia, where there is one thread and it owns everything. On Folia,
     * a task may only read or write blocks and entities in a region it owns, so this is
     * how code decides whether it can act now or must be scheduled.
     *
     * @param location The location.
     * @return If the current thread owns the region.
     */
    boolean isOwnedByCurrentRegion(@NotNull Location location);

    /**
     * Get if the thread calling this owns the region containing an entity.
     *
     * @param entity The entity.
     * @return If the current thread owns the region.
     */
    boolean isOwnedByCurrentRegion(@NotNull Entity entity);

    /**
     * Evaluate an expression.
     *
     * @param expression The expression.
     * @param context    The context.
     * @return The value of the expression, or null if invalid.
     */
    @Nullable
    Double evaluate(@NotNull String expression,
                    @NotNull PlaceholderContext context);

    /**
     * Create a builder for a new expression environment.
     * <p>
     * Use this to compile an expression once and evaluate it many times over varying numeric
     * inputs, without routing through the placeholder pipeline.
     *
     * @return The builder.
     */
    @NotNull
    ExpressionEnvironment.Builder createExpressionEnvironmentBuilder();

    /**
     * Get the datapack handle belonging to a plugin.
     *
     * @param plugin The plugin.
     * @return The handle.
     */
    @NotNull
    DatapackHandle getDatapackHandle(@NotNull EcoPlugin plugin);

    /**
     * Register a datapack contributor for a plugin.
     *
     * @param plugin      The plugin.
     * @param contributor The contributor.
     * @return The outcome of the rebuild this registration triggered.
     */
    @NotNull
    InstallResult registerDatapackContributor(@NotNull EcoPlugin plugin,
                                              @NotNull DatapackContributor contributor);

    /**
     * If any plugin has written bootstrap-only datapack content that is not yet live.
     *
     * @return If a restart is pending.
     */
    boolean isDatapackRestartPending();

    /**
     * Get the menu a player currently has open.
     *
     * @param player The player.
     * @return The menu, or null if no menu open.
     */
    @Nullable
    Menu getOpenMenu(@NotNull Player player);

    /**
     * Register a bukkit recipe without resending the recipe packet.
     *
     * @param recipe The recipe.
     */
    void addBukkitRecipeNoResend(Recipe recipe);

    /**
     * Reload Bukkit recipes by resending the recipe packet to all players.
     */
    void reloadBukkitRecipes();


    /**
     * Remove a bukkit recipe without resending the recipe packet.
     *
     * @param key The recipe key.
     * @return If the recipe was successfully removed.
     */
    boolean removeBukkitRecipeNoResend(@NotNull NamespacedKey key);

    /**
     * Sync commands.
     */
    void syncCommands();

    /**
     * Begin a batch of command (un)registrations. While a batch is open,
     * {@link #syncCommands()} calls are deferred and coalesced into a single
     * sync when the batch closes.
     *
     * <p>Nestable — requires a matching {@link #endCommandBatch()} per call.
     * Must be called from the main thread.
     */
    void beginCommandBatch();

    /**
     * End a batch opened with {@link #beginCommandBatch()}. When the outermost
     * batch closes, a single {@link #syncCommands()} runs if any sync was
     * requested during the batch.
     */
    void endCommandBatch();

    /**
     * Unregister a command.
     *
     * @param command The command.
     */
    void unregisterCommand(@NotNull PluginCommandBase command);

    /**
     * Send a packet.
     *
     * @param player The player.
     * @param packet The packet.
     */
    void sendPacket(@NotNull Player player,
                    @NotNull Packet packet);

    /**
     * Show a waypoint to a player on their locator bar.
     *
     * @param viewer   The player to show it to.
     * @param id       The waypoint ID, used later to hide it.
     * @param location The waypoint location.
     * @param color    The packed RGB colour, or null for the default style colour.
     */
    void showWaypoint(@NotNull Player viewer,
                      @NotNull UUID id,
                      @NotNull Location location,
                      @Nullable Integer color);

    /**
     * Hide a waypoint previously shown to a player.
     *
     * @param viewer The player.
     * @param id     The waypoint ID.
     */
    void hideWaypoint(@NotNull Player viewer,
                      @NotNull UUID id);

    /**
     * Translate placeholders in a string.
     *
     * @param text    The text.
     * @param context The context.
     * @return The translated text.
     */
    @NotNull
    String translatePlaceholders(@NotNull String text,
                                 @NotNull PlaceholderContext context);

    /**
     * Evaluate the math and progress bar expressions in a string, leaving placeholders outside
     * them untranslated.
     *
     * @param text    The text.
     * @param context The context.
     * @return The text with its expressions evaluated.
     */
    @NotNull
    String translateExpressions(@NotNull String text,
                                @NotNull PlaceholderContext context);

    /**
     * Get the value of a placeholder.
     *
     * @param plugin  The plugin that owns the placeholder.
     * @param args    The placeholder arguments.
     * @param context The context.
     * @return The value, or null if invalid.
     */
    @Nullable
    String getPlaceholderValue(@Nullable EcoPlugin plugin,
                               @NotNull String args,
                               @NotNull PlaceholderContext context);

    /**
     * Set a client-side entity display name.
     *
     * @param entity  The entity.
     * @param player  The player.
     * @param name    The display name.
     * @param visible If the display name should be forcibly visible.
     */
    void setClientsideDisplayName(@NotNull LivingEntity entity,
                                  @NotNull Player player,
                                  @NotNull Component name,
                                  boolean visible);

    /**
     * Gives the player the amount of experience specified.
     *
     * @param player       The player.
     * @param amount       The amount.
     * @param applyMending Mend players items with mending, with same behavior as picking up orbs.
     */
    void giveExpAndApplyMending(@NotNull Player player, int amount, boolean applyMending);

    /**
     * Run the vanilla use of a held item against a block face, skipping the clicked block's own use.
     *
     * @param player          The player.
     * @param hand            The hand holding the item.
     * @param block           The clicked block.
     * @param face            The clicked face.
     * @param clickedPosition The clicked position relative to the block, or null for the face centre.
     * @return If the item use did something.
     */
    boolean useItemOn(@NotNull Player player,
                      @NotNull EquipmentSlot hand,
                      @NotNull Block block,
                      @NotNull BlockFace face,
                      @Nullable Vector clickedPosition);

    /**
     * Unfreeze the enchantment registry and route bukkit lookups through eco.
     */
    void unfreezeEnchantmentRegistry();

    /**
     * Freeze the enchantment registry.
     */
    void freezeEnchantmentRegistry();

    /**
     * Register a custom enchantment.
     *
     * @param enchantment The enchantment.
     * @return The bukkit enchantment.
     */
    @NotNull
    Enchantment registerCustomEnchantment(@NotNull CustomEnchantment enchantment);

    /**
     * Stop bukkit lookups resolving to a custom enchantment.
     *
     * @param enchantment The enchantment.
     */
    void unregisterCustomEnchantment(@NotNull CustomEnchantment enchantment);

    /**
     * Set the overrides for vanilla enchantments.
     *
     * @param overrides The overrides, or null to clear them.
     */
    void setVanillaEnchantmentOverrides(@Nullable VanillaEnchantmentOverrides overrides);

    /**
     * Get the custom enchantment behind a bukkit enchantment.
     *
     * @param enchantment The bukkit enchantment.
     * @return The custom enchantment, or null if it isn't one.
     */
    @Nullable
    CustomEnchantment getCustomEnchantment(@NotNull Enchantment enchantment);

    /**
     * Get the instance of eco; the bridge between the api frontend and the implementation backend.
     *
     * @return The instance of eco, or null if eco has not yet been initialized.
     */
    @ApiStatus.Internal
    static Eco get() {
        return Instance.get();
    }

    /**
     * Manages the internal frontend -> backend communication.
     */
    @ApiStatus.Internal
    final class Instance {

        /**
         * Instance of eco.
         */
        @ApiStatus.Internal
        private static Eco eco;

        /**
         * Initialize eco.
         * <p>
         * Can only be called once, by the eco implementation itself.
         *
         * @param eco The instance of eco.
         * @throws IllegalArgumentException If eco has already been initialized.
         */
        @ApiStatus.Internal
        static void set(@NotNull final Eco eco) {
            Preconditions.checkArgument(Instance.eco == null, "Already initialized!");

            Instance.eco = eco;
        }

        /**
         * Get eco.
         *
         * @return The instance of eco, or null if it has not been set yet.
         */
        static Eco get() {
            return eco;
        }

        /**
         * Utility class, cannot be instantiated.
         */
        private Instance() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }
    }
}
