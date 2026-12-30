@file:Suppress("DEPRECATION")
@file:JvmName("EntityExtensions")

package wiki.ecohub.game.entity

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.entity.Boss
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.EvokerFangs
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.game.entity.lookup.EmptyTestableEntity
import wiki.ecohub.game.entity.lookup.EntityArgParser
import wiki.ecohub.game.entity.lookup.EntityTag
import wiki.ecohub.game.entity.lookup.GroupedTestableEntities
import wiki.ecohub.game.entity.lookup.ModifiedTestableEntity
import wiki.ecohub.game.entity.lookup.SimpleTestableEntity
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.entity.lookup.VanillaEntityTag
import wiki.ecohub.game.lookup.TestableRegistry
import wiki.ecohub.game.lookup.vanillaTags
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.EntityDispatcher
import wiki.ecohub.core.plugin as eco
import java.util.logging.Level

/**
 * Class to manage all custom and vanilla entities.
 */
object Entities : TestableRegistry<Entity, TestableEntity, EntityTag, EntityArgParser>(
    { it is EmptyTestableEntity },
    { EmptyTestableEntity() },
    { GroupedTestableEntities(it) }
) {
    /**
     * This is the backbone of the entire eco entity system.
     *
     * You can look up a TestableEntity for any type or custom entity,
     * and it will return it with any modifiers passed as parameters.
     *
     * If you want to get an Entity instance from this, then just call
     * [TestableEntity.spawn].
     *
     * The advantages of the testable entity system are that there is the inbuilt
     * [TestableEntity.matches] - this allows to check if any entity
     * is that testable entity; which may sound negligible, but actually it allows for
     * much more power and flexibility. For example, you can have an entity with an
     * extra metadata tag, extra lore lines, different display name - and it
     * will still work as long as the test passes.
     *
     * @param key The lookup string.
     * @return The testable entity, or an empty testable entity if not found.
     */
    override fun lookup(key: String): TestableEntity = super.lookup(key)

    override fun parse(args: Array<String>): TestableEntity {
        val split = args.firstOrNull().orEmpty().lowercase()
            .split(":")
            .dropLastWhile { it.isEmpty() }

        if (split.isEmpty()) {
            return EmptyTestableEntity()
        }

        val entity: TestableEntity = if (split[0].startsWith("#")) {
            tagged(args[0].substring(1)) ?: return EmptyTestableEntity()
        } else if (split.size == 1) {
            val type = try {
                EntityType.valueOf(args[0].uppercase())
            } catch (_: IllegalArgumentException) {
                return EmptyTestableEntity()
            }

            if (type.entityClass == null) {
                return EmptyTestableEntity()
            }

            SimpleTestableEntity(type.key.toString())
        } else {
            custom(namespace = split[0], id = split[1]) ?: return EmptyTestableEntity()
        }

        val modifierArgs = args.copyOfRange(fromIndex = 1, toIndex = args.size)
        val parseResults = argParsers.mapNotNull { it.parseArguments(modifierArgs) }

        if (parseResults.isEmpty()) {
            return entity
        }

        return ModifiedTestableEntity(
            entity,
            { test -> parseResults.all { it.test.test(test) } },
            { location ->
                val spawned = entity.spawn(location)

                for (parseResult in parseResults) {
                    parseResult.modifier.accept(spawned)
                }

                spawned
            }
        )
    }

    /**
     * Get a [TestableEntity] from an [Entity].
     *
     * Will search for registered entity first. If there are no matches in the registry,
     * then it will return a [SimpleTestableEntity] matching the entity type.
     *
     * If the entity is null, or is not custom and has an unknown type, this will return null.
     *
     * @param entity The entity, which may be null.
     * @return The found testable entity, or null if none could be created.
     */
    @JvmStatic
    fun getEntity(entity: Entity?): TestableEntity? {
        if (entity == null) {
            return null
        }

        customs.values.firstOrNull { it.matches(entity) }?.let { return it }

        if (entity.typeKey == "minecraft:unknown") {
            return null
        }

        return SimpleTestableEntity(entity.typeKey)
    }

    /**
     * Get if an entity is a registered custom entity.
     *
     * @param entity The entity to check.
     * @return If the entity matches any registered custom entity.
     */
    @JvmStatic
    fun isCustomEntity(entity: Entity): Boolean = customs.values.matches(entity)

    /**
     * Get all registered custom entities.
     *
     * @return A set of all registered custom entities.
     */
    @JvmStatic
    fun getCustomEntities(): Set<TestableEntity> = HashSet(customs.values)

    /**
     * Register every vanilla entity type tag as an entity tag.
     */
    @JvmStatic
    fun registerVanillaTags() {
        for ((name, tag) in vanillaTags(EntityType::class)) {
            registerTag(VanillaEntityTag(name, tag))
        }
    }
}

/**
 * Check if the entity matches any [TestableEntity] in this collection.
 *
 * @see TestableEntity.matches
 */
fun Collection<TestableEntity>.matches(entity: Entity): Boolean =
    this.any { it.matches(entity) }

/**
 * The key of the entity type [name], such as `zombie`, `ZOMBIE` or `minecraft:zombie`, or null if there is none.
 */
fun entityTypeOrNull(name: String): String? =
    NamespacedKey.fromString(name.lowercase())?.takeIf { Registry.ENTITY_TYPE.get(it) != null }?.run { toString() }

/**
 * The namespaced id of this entity's type, such as `minecraft:zombie`.
 */
val Entity.typeKey: String
    get() = type.key.toString()

/**
 * If this entity is a boss: an ender dragon, wither, elder guardian or warden.
 */
val Entity.isBoss: Boolean
    get() = this is Boss

/**
 * If this entity was spawned by a mob spawner.
 */
val Entity.isFromMobSpawner: Boolean
    get() = if (Platform.current.isPaper) {
        fromMobSpawner()
    } else {
        SpawnerMobListener.isFromMobSpawner(this)
    }

/**
 * Convert an entity to a dispatcher.
 */
fun Entity.toDispatcher(): Dispatcher<Entity> = EntityDispatcher(this)

/**
 * If this is a real (non-NPC) player.
 */
val Entity.isRealPlayer: Boolean
    get() = this is Player && !this.hasMetadata("NPC")

/**
 * Attempts to cast the current entity to a LivingEntity.
 * If the entity is already a LivingEntity, it will be returned as is.
 * If the entity is a Projectile, its shooter will be cast to a LivingEntity, if possible.
 * If the entity is EvokerFangs, its owner will be cast to a LivingEntity, if possible.
 * Otherwise, returns null.
 *
 * @return The entity as a LivingEntity, or null if it cannot be cast to one.
 */
fun Entity.tryAsLivingEntity(): LivingEntity? = when (this) {
    is LivingEntity -> this
    is Projectile -> this.shooter as? LivingEntity
    is EvokerFangs -> this.owner
    else -> null
}

/**
 * If the current thread may touch this entity.
 *
 * Off Folia this is the main thread, not eco's `isOwnedByCurrentRegion`, which is `true`
 * on async threads too. Use this to decide between a live read and a cached one.
 */
fun Entity.isOwned(): Boolean =
    if (Platform.current.isFolia) {
        Bukkit.getServer().isOwnedByCurrentRegion(this)
    } else {
        Bukkit.getServer().ownsGlobal()
    }

/**
 * If this entity can be touched from here. Always `true` off Folia.
 */
fun Entity.isReachable(): Boolean =
    !Platform.current.isFolia || Eco.get().isOwnedByCurrentRegion(this)

/**
 * If this entity can be touched from here, logging once that [feature] is unsupported on Folia
 * if it cannot. For actions that can be refused, such as a menu click on an entity in another
 * region.
 */
fun Entity.isReachableOrWarn(feature: String): Boolean =
    isReachable() || !FoliaSupport.isUnsupported("$feature from outside its region")

/**
 * Run [block] on the region owning this entity: now if this thread owns it, otherwise on the
 * entity's next tick, as a task of [plugin]. Always inline off Folia.
 */
inline fun Entity.runOwned(plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    if (isReachable()) {
        block()
    } else {
        plugin.scheduler.onEntity(this).run { block() }
    }
}

/**
 * Run [block] on the region owning this entity, as a task of [plugin], or [onRetired] if the
 * entity is removed or unloaded before the task runs. Always inline off Folia.
 */
inline fun Entity.runOwned(
    plugin: EcoPlugin = eco,
    crossinline onRetired: () -> Unit,
    crossinline block: () -> Unit
) {
    if (isReachable()) {
        block()
    } else {
        plugin.scheduler.onEntity(this).onRetired { onRetired() }.run { block() }
    }
}

/**
 * Teleport this entity. Folia has no synchronous teleport, so it moves on a later tick there
 * and this returns `true` once scheduled.
 *
 * Not named `teleport`, as the member `Entity.teleport(Location)` would always win over it.
 */
// Folia takes the asynchronous branch, and the caller is only told the teleport has started.
@Suppress("F004")
fun Entity.teleportRegionAware(location: Location): Boolean {
    if (Platform.current.isFolia) {
        teleportAsync(location).exceptionally { failure ->
            eco.logger.log(Level.WARNING, "Failed to teleport $type", failure)
            false
        }

        return true
    }

    return teleport(location)
}
