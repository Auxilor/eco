package com.willfp.eco.core.items;

import com.willfp.eco.core.EcoPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Class to give thrown tridents a custom model.
 * <p>
 * The client always draws a thrown trident with the vanilla trident model. When a provider returns
 * an item model for the item a trident was thrown from, players are shown that model in place of
 * the trident while it flies and while it is stuck in the ground. The trident itself is unchanged
 * on the server, so hits, loyalty and pickup work as normal.
 * <p>
 * The model is drawn upright along the direction of travel: the model's top points forwards.
 * <p>
 * Requires Paper; on other servers thrown tridents keep the vanilla model.
 */
public final class ThrownTridents {
    /**
     * The registered providers, by plugin.
     */
    private static final Map<EcoPlugin, Function<ItemStack, NamespacedKey>> PROVIDERS = new ConcurrentHashMap<>();

    /**
     * Register a provider of thrown trident models.
     * <p>
     * Registering again for the same plugin replaces its provider.
     *
     * @param plugin   The plugin that owns the provider.
     * @param provider The provider, returning the item model for a thrown item, or null to leave it alone.
     */
    public static void registerModelProvider(@NotNull final EcoPlugin plugin,
                                             @NotNull final Function<@NotNull ItemStack, @Nullable NamespacedKey> provider) {
        PROVIDERS.put(plugin, provider);
    }

    /**
     * Remove the provider of thrown trident models registered by a plugin.
     *
     * @param plugin The plugin that owns the provider.
     */
    public static void unregisterModelProvider(@NotNull final EcoPlugin plugin) {
        PROVIDERS.remove(plugin);
    }

    /**
     * Get the item model a thrown trident should be shown with.
     *
     * @param itemStack The item the trident was thrown from.
     * @return The item model, or null to show the vanilla trident.
     */
    @Nullable
    public static NamespacedKey getThrownModel(@NotNull final ItemStack itemStack) {
        return PROVIDERS.values().stream()
                .map(provider -> provider.apply(itemStack))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private ThrownTridents() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
