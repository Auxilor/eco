package wiki.ecohub.data.profile

import org.bukkit.Bukkit
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.Configs
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.ServerLocking
import wiki.ecohub.data.Bookkeeping
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.getBool
import wiki.ecohub.data.has
import wiki.ecohub.data.profile.migration.BACKFILL_SOURCE_KEY
import wiki.ecohub.data.profile.migration.DataYml
import wiki.ecohub.data.profile.migration.DataYmlBackup
import wiki.ecohub.data.profile.migration.DataYmlProfileStore
import wiki.ecohub.data.profile.migration.LiveProfileMigration
import wiki.ecohub.data.profile.migration.MigrationKind
import wiki.ecohub.data.profile.migration.backfillProfiles
import wiki.ecohub.data.profile.migration.decideMigration
import wiki.ecohub.data.profile.migration.deleteDataYml
import wiki.ecohub.data.profile.migration.holdsProfiles
import wiki.ecohub.data.profile.migration.importBookkeeping
import wiki.ecohub.data.profile.migration.migrateProfiles
import wiki.ecohub.data.profile.migration.retireDataYmlProfiles
import wiki.ecohub.data.setBool
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.PersistentDataHandlerFactory
import wiki.ecohub.data.storage.PersistentDataHandlers
import wiki.ecohub.data.storage.RedisPersistentDataHandler
import wiki.ecohub.data.storage.YamlPersistentDataHandler
import wiki.ecohub.data.storage.handlersToShutdown
import wiki.ecohub.data.storage.resolveHandlerId
import wiki.ecohub.data.storage.sql.DatabasePersistentDataHandler
import wiki.ecohub.data.storage.sql.LegacyMySQLPersistentDataHandler
import wiki.ecohub.data.storage.sql.MySQLPersistentDataHandler
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import wiki.ecohub.data.storage.sqliteHandlerFor
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val REFRESH_DELAY_TICKS = 5L
private const val MAX_REPORTED_KEYS = 10

/** The bookkeeping flag set once legacy MySQL data has been migrated. */
const val LEGACY_MIGRATED_KEY = "legacy-data-migrated"
/** The bookkeeping flag set once local keys have been migrated out of data.yml. */
const val LOCAL_MIGRATED_KEY = "local-handler-migrated"

// The handler whose store the profiles were last in, and so what a boot migrates out of.
/** The bookkeeping key holding the id of the handler the profiles were last in. */
const val PREVIOUS_HANDLER_KEY = "previous-handler"

// The keys data.yml has already given up, so a key is only ever backfilled once.
/** The bookkeeping key holding the keys already backfilled from data.yml. */
const val BACKFILLED_KEYS_KEY = "backfilled-keys"

// How long a transient profile with writes still being saved waits before it is released again.
private const val RELEASE_RETRY_TICKS = 20L

/**
 * Loads, caches and migrates profiles, and owns the data handlers they are stored in.
 *
 * @param plugin The plugin, eco itself.
 * @param lazyDataYml The plugin's data.yml, loaded only if needed.
 */
class ProfileHandler(
    private val plugin: EcoPlugin,
    private val lazyDataYml: Lazy<DataYml>
) {
    // Lazy, because constructing the config recreates data.yml from the jar
    /**
     * The plugin's data.yml.
     */
    val dataYml by lazyDataYml

    private val handlerId = resolveHandlerId(plugin.configYml.getString("data-handler"))

    /**
     * The handler configured by `data-handler` in config.yml.
     *
     * @throws IllegalArgumentException If the configured handler id is not registered.
     */
    val defaultHandler = PersistentDataHandlers[handlerId]?.create(plugin, lazyDataYml)
        ?: throw IllegalArgumentException("Invalid data handler ($handlerId)")

    // Two Hikari pools over one sqlite file serialize against each other, so a server whose
    // configured handler is already sqlite shares the instance rather than opening a second pool.
    /**
     * The SQLite handler for keys saved locally; the same instance as [defaultHandler] when that is already SQLite.
     */
    val localHandler = if (defaultHandler is SQLitePersistentDataHandler) {
        defaultHandler
    } else {
        sqliteHandlerFor(plugin)
    }

    /**
     * eco's own bookkeeping, kept in the local database rather than in data.yml.
     *
     * On the local handler because it is the one store every server has, whatever it has
     * configured: a server on MySQL still keeps its own migration flags locally, where they
     * belong, rather than in a database it may share with other servers.
     */
    val bookkeeping: Bookkeeping = localHandler.bookkeeping

    /**
     * Batches profile writes and passes them to the data handlers.
     */
    val profileWriter = ProfileWriter(plugin, this)

    /**
     * The migration carrying profiles out of data.yml, or null when none is running.
     *
     * Read by the writer, which dual-writes for a profile being copied, and by the leaderboard
     * service, which ranks nobody until the sweep is done rather than ranking half a playerbase.
     */
    @Volatile
    var liveMigration: LiveProfileMigration? = null
        private set

    /**
     * Called once the live migration has carried every profile across, or null if nothing cares.
     */
    @Volatile
    var onLiveMigrationComplete: (() -> Unit)? = null

    /**
     * Writes into data.yml for a profile that is part-way through being carried out of it.
     */
    val dataYmlStore by lazy { DataYmlProfileStore(dataYml) }

    /**
     * data.yml, which exists only until a migration has finished with it.
     *
     * Reached through this rather than through the plugin directly, because the config recreates
     * the file from the jar the moment it is constructed -- so a server that has retired data.yml
     * would grow an empty one back on the next boot that so much as looked at it.
     */
    private val dataYmlFile = File(plugin.dataFolder, "data.yml")

    private val loaded = ConcurrentHashMap<UUID, EcoProfile>()
    private val resolvedProfiles = ConcurrentHashMap<UUID, MutableSet<UUID>>()
    private val transientUses = ConcurrentHashMap<UUID, Int>()

    /**
     * Get the loaded profile for a player, loading it if needed.
     *
     * @param uuid The player's uuid.
     * @return The profile.
     */
    fun getPlayerProfile(uuid: UUID): EcoPlayerProfile {
        return loaded.computeIfAbsent(uuid) {
            EcoPlayerProfile(it, this)
        } as EcoPlayerProfile
    }

    /**
     * Get the server profile, loading it if needed.
     *
     * @return The profile.
     */
    fun getServerProfile(): EcoServerProfile {
        return loaded.computeIfAbsent(serverProfileUUID) {
            EcoServerProfile(this)
        } as EcoServerProfile
    }

    /**
     * Drop a profile from the loaded cache, without waiting for pending writes.
     *
     * @param uuid The profile uuid.
     */
    fun unloadProfile(uuid: UUID) {
        loaded.remove(uuid)
    }

    /**
     * Run [action], then unload the player's profile once no other transient use holds it.
     */
    fun runWithTransientProfile(uuid: UUID, action: Runnable) {
        transientUses.merge(uuid, 1) { first, second -> first + second }

        try {
            action.run()
        } finally {
            transientUses.computeIfPresent(uuid) { _, uses -> (uses - 1).takeIf { it > 0 } }
            plugin.scheduler.global().run { releaseProfile(uuid) }
        }
    }

    private fun releaseProfile(uuid: UUID) {
        if (Bukkit.getServer().getPlayer(uuid) != null) {
            return
        }

        transientUses.compute(uuid) { _, uses ->
            if (uses == null) {
                if (hasUnsavedWrites(uuid)) {
                    plugin.scheduler.global().runLater(RELEASE_RETRY_TICKS) { releaseProfile(uuid) }
                } else {
                    loaded.remove(uuid)
                }
            }

            uses
        }
    }

    private fun hasUnsavedWrites(uuid: UUID): Boolean =
        profileWriter.hasPending(uuid) ||
            localHandler.hasWritesInFlight(uuid) ||
            defaultHandler.hasWritesInFlight(uuid)

    /**
     * Record that a player's data resolved to [profile], so it can be unloaded when they leave.
     *
     * A player can resolve to several profiles over a session, and only the last one is reachable
     * through the resolver by the time they quit - so the rest have to be remembered here or they
     * stay in [loaded] for the lifetime of the server.
     */
    fun trackResolvedProfile(player: UUID, profile: UUID) {
        if (player == profile) {
            return
        }

        resolvedProfiles.computeIfAbsent(player) { ConcurrentHashMap.newKeySet() }.add(profile)
    }

    /**
     * Unload a player's own profile along with every profile they resolved to.
     */
    fun unloadPlayer(player: UUID) {
        loaded.remove(player)
        resolvedProfiles.remove(player)?.forEach { loaded.remove(it) }
    }

    /**
     * Cross-server sync, or null when it is off.
     */
    private var sync: RedisProfileSync? = null

    /**
     * Start cross-server sync, if it is turned on and the configured handler is Redis.
     */
    fun startSyncIfEnabled() {
        if (!plugin.configYml.getBool("redis.sync")) {
            return
        }

        val redis = defaultHandler as? RedisPersistentDataHandler

        if (redis == null) {
            plugin.logger.warning("redis.sync is enabled, but data-handler is not redis; sync will not run")
            return
        }

        val profiles = object : SyncedProfiles {
            override fun invalidate(uuid: UUID, key: PersistentDataKey<*>) {
                loaded[uuid]?.invalidate(key)
            }

            override fun invalidateAllShared() {
                loaded.values.forEach { it.invalidateShared() }
            }

            override fun isPending(uuid: UUID, key: PersistentDataKey<*>) =
                profileWriter.isPending(uuid, key)

            override fun onRemoteWrite(uuid: UUID, key: PersistentDataKey<*>, value: Any) {
                profileWriter.onWrite?.invoke(uuid, key, value)
            }
        }

        sync = RedisProfileSync(redis, getServerProfile().getLocalServerID(), profiles, plugin.logger).apply { start() }
    }

    /**
     * Pass on every value the writer still holds, then shut down the handlers.
     *
     * The timer that drains the writer has already stopped by the time this runs, so the values
     * written in the last interval - and every value written as players are kicked - are only
     * saved because of the flush here. So is data.yml, which the flush writes to mid-migration
     * after its autosave timer has stopped too.
     *
     * The pools close last, and are skipped if a shutdown throws, so one is never closed under a
     * write. Closing the last sqlite connection is what checkpoints and removes its -wal and -shm.
     *
     * Implementation notes:
     * - `sync?.stopListening()`: Before the handler is shut down, so the subscriber's connection is returned to a live pool.
     */
    fun save() {
        try {
            profileWriter.close()

            if (liveMigration != null) {
                dataYml.save()
            }
        } finally {
            sync?.stopListening()

            val handlers = handlersToShutdown(localHandler, defaultHandler)

            for (handler in handlers) {
                handler.shutdown()
            }

            sync?.stop()

            handlers.filterIsInstance<DatabasePersistentDataHandler>().forEach { it.closePool() }
        }
    }

    /**
     * Implementation notes:
     * - `importDataYmlBookkeeping()`: Before anything reads a flag: on the first boot after the store moved, the flags are
     *   still in data.yml and the bookkeeping is empty.
     * - `if (plugin.configYml.getBool("perform-data-migration") && !bookkeeping...`: First install
     * - `retireIfNecessary()`: Nothing to carry, but a server migrated by a version that left the profiles in
     *   data.yml is still carrying the whole file into every reload.
     * - `if (fromFactory == YamlPersistentDataHandler.Factory)`: data.yml is the one source that can be read while the server runs: it is a file eco owns
     *   and nothing else writes to. Migrating out of it happens live, profile by profile, with no
     *   lock and no restart. The legacy databases keep the locked copy.
     * - `return false`: The server runs normally either way: the migration needs the writer ticking to
     *   dual-write, and a migration that could not start has touched nothing.
     */
    fun migrateIfNecessary(): Boolean {
        importDataYmlBookkeeping()

        if (plugin.configYml.getBool("perform-data-migration") && !bookkeeping.has(PREVIOUS_HANDLER_KEY)) {
            bookkeeping.set(key = PREVIOUS_HANDLER_KEY, value = defaultHandler.getID())
            bookkeeping.setBool(LEGACY_MIGRATED_KEY, true)
            bookkeeping.setBool(LOCAL_MIGRATED_KEY, true)
            return false
        }

        val decision = decideMigration(
            migrationEnabled = plugin.configYml.getBool("perform-data-migration"),
            hasPreviousHandler = bookkeeping.has(PREVIOUS_HANDLER_KEY),
            previousHandlerId = bookkeeping.get(PREVIOUS_HANDLER_KEY)?.lowercase(),
            defaultHandlerId = defaultHandler.getID(),
            defaultIsMySQL = defaultHandler is MySQLPersistentDataHandler,
            legacyMigrated = bookkeeping.getBool(LEGACY_MIGRATED_KEY),
            localMigrated = bookkeeping.getBool(LOCAL_MIGRATED_KEY),
            hasStoredProfiles = dataYmlFile.isFile && holdsProfiles(dataYml)
        )

        val fromFactory = when (decision.kind) {
            MigrationKind.NONE -> {
                retireIfNecessary()
                return false
            }
            MigrationKind.LEGACY_MYSQL -> {
                plugin.logger.info("eco has detected a legacy MySQL database. Migrating to new MySQL database...")
                LegacyMySQLPersistentDataHandler.Factory
            }
            MigrationKind.DEFAULT_HANDLER, MigrationKind.LOCAL_HANDLER -> {
                factoryFor(decision.fromHandlerId) ?: return false
            }
        }

        if (fromFactory == YamlPersistentDataHandler.Factory) {
            startLiveMigration(decision.kind)

            return false
        }

        scheduleMigration(fromFactory, decision.kind)
        return true
    }

    /**
     * Carry profiles out of data.yml one at a time, while the server runs.
     *
     * A profile is copied the first time anything asks for it - on login, or when the background
     * sweep reaches it - and the target holding a row for a profile is what marks it as done. See
     * [LiveProfileMigration].
     *
     * Implementation notes:
     * - `val backup = DataYmlBackup.backup(plugin.dataFolder)`: No backup, no migration: the copy leaves data.yml intact, but it is the only copy of the
     *   data until the sweep finishes, and a profile part-way across is written to in both.
     * - `val throttleMillis = plugin.configYml.getInt("migration-throttle-ms")....`: The sweep runs off the main thread and nothing waits on it, so it is free to take its
     *   time rather than spend the whole migration hammering the database players are using.
     * - Read per profile rather than captured, so a key registered by a plugin that enables
     *   late is carried for every profile migrated after it registers.
     * - `plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS)`: Run after 5 ticks to allow plugins to load their data keys, then off the main thread:
     *   the sweep is a pass over every profile the server has ever seen.
     * - `val repaired = migration.verify()`: Before the flags that end the migration are written: once data.yml is marked
     *   done, nothing reads it again, so anything a half-finished copy left in it has
     *   to be carried now or not at all.
     */
    private fun startLiveMigration(kind: MigrationKind) {
        val backup = DataYmlBackup.backup(plugin.dataFolder)

        if (backup == null) {
            plugin.logger.severe("Could not back up data.yml, so the migration has been postponed.")
            plugin.logger.severe("Fix the file permissions and restart. No data has been touched.")
            return
        }

        plugin.logger.info("eco is migrating player data out of data.yml")
        plugin.logger.info("Players can join throughout: profiles are carried across as they are needed.")

        val source = YamlPersistentDataHandler.Factory.create(plugin, lazyDataYml)

        val throttleMillis = plugin.configYml.getInt("migration-throttle-ms").toLong()
        val throttle: () -> Unit = if (throttleMillis > 0) {
            { Thread.sleep(throttleMillis) }
        } else {
            { }
        }

        val migration = LiveProfileMigration(
            source,
            {
                KeyRegistry.getRegisteredKeys().let { registeredKeys ->
                    if (kind == MigrationKind.LOCAL_HANDLER) {
                        registeredKeys.filterTo(mutableSetOf()) { key -> key.isSavedLocally }
                    } else {
                        registeredKeys
                    }
                }
            },
            { if (it.isSavedLocally) localHandler else defaultHandler },
            plugin.logger::info,
            throttle
        )

        liveMigration = migration

        plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS) {
            plugin.scheduler.async().run {
                migration.sweep()

                val repaired = migration.verify()

                if (repaired > 0) {
                    plugin.logger.info("Carried across $repaired values the migration had missed")
                }

                warnOfUnreadableKeys(source, kind, backup.name)
                finishLiveMigration(backup.name)
            }
        }
    }

    /**
     * Report what `migrate-all-keys` asks for and data.yml cannot give, as it does not record types.
     *
     * A local migration only carries local keys, so it has nothing to report.
     */
    private fun warnOfUnreadableKeys(source: YamlPersistentDataHandler, kind: MigrationKind, backupName: String) {
        if (kind == MigrationKind.LOCAL_HANDLER) {
            return
        }

        val unreadable = source.getUnreadableKeys(namespacesMigratingAllKeys(), KeyRegistry.getRegisteredKeys())

        if (unreadable.isEmpty()) {
            return
        }

        val examples = unreadable.take(MAX_REPORTED_KEYS).joinToString(", ")
        val more = if (unreadable.size > MAX_REPORTED_KEYS) ", ..." else ""

        plugin.logger.warning("${unreadable.size} keys in data.yml are not registered, so their values were not migrated:")
        plugin.logger.warning("$examples$more")
        plugin.logger.warning("They are kept in $backupName, and are carried across if a plugin registers them later.")
    }

    // Implementation notes:
    // - `awaitSubmittedWrites()`: Once liveMigration is null nothing waits for the copy's last writes, and data.yml is
    //   about to be deleted, so they have to be stored first.
    // - `bookkeeping.setList(BACKFILLED_KEYS_KEY, KeyRegistry.getRegisteredKeys...`: Everything carried here is done with data.yml, so the backfill never sweeps it again.
    // - `retireDataYmlProfiles(bookkeeping, backupName)`: The profiles live in the database now, and the backup is what the backfill reads.
    // - `deleteDataYml(plugin.dataFolder)`: Nothing reads data.yml from here on, and nothing writes it either: every value it held
    //   is in the database above, and the profiles are in $backupName.
    private fun finishLiveMigration(backupName: String) {
        localHandler.awaitSubmittedWrites()
        defaultHandler.awaitSubmittedWrites()

        liveMigration = null

        bookkeeping.set(key = PREVIOUS_HANDLER_KEY, value = defaultHandler.getID())
        bookkeeping.setBool(LEGACY_MIGRATED_KEY, true)
        bookkeeping.setBool(LOCAL_MIGRATED_KEY, true)
        bookkeeping.setList(BACKFILLED_KEYS_KEY, KeyRegistry.getRegisteredKeys().map { it.key.toString() })
        retireDataYmlProfiles(bookkeeping, backupName)

        deleteDataYml(plugin.dataFolder)

        plugin.logger.info("Player data migration complete. data.yml has been removed; $backupName keeps a copy.")

        onLiveMigrationComplete?.invoke()
    }

    /**
     * Carry [uuid] out of data.yml if a migration is running and has not reached it yet.
     *
     * Blocks for the length of one profile copy, so callers on the main thread should expect it to
     * do nothing at all - which is the case for every profile once the sweep has finished.
     */
    fun ensureMigrated(uuid: UUID) {
        liveMigration?.ensureMigrated(uuid)
    }

    /**
     * Replace the stored value of [key] in one step, only if it is still [expected].
     *
     * Goes through the migration out of data.yml while one is running, so that the profile is
     * carried across first and the copy does not overwrite the new value.
     */
    fun replace(uuid: UUID, key: PersistentDataKey<String>, expected: String?, value: String?): Boolean {
        val migration = liveMigration

        if (migration != null) {
            return migration.replace(uuid, key, expected, value)
        }

        val handler = if (key.isSavedLocally) localHandler else defaultHandler
        return handler.replace(uuid, key, expected, value)
    }

    /**
     * Carry the data of any key data.yml still holds and the migration never took.
     *
     * The migration takes the keys that are registered at the moment it runs, and a key registers
     * when something first constructs it - so a plugin that enables late, or is installed after the
     * migration, leaves its data behind in data.yml. This picks such a key up the first boot it is
     * registered on, rather than losing it with the plugin that was missing on migration day.
     *
     * Implementation notes:
     * - `if (!hasBackfillSource())`: No source, nothing to backfill: a server whose migration predates the backup being
     *   recorded reads data.yml itself, and one that never had profiles in yaml reads nothing.
     * - `if (liveMigration != null)`: A live migration is already carrying whole profiles across, key by key as they are
     *   registered; sweeping the same file at the same time would fight it for no gain.
     * - `plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS)`: Run after 5 ticks to allow plugins to load their data keys, as the migration does, and
     *   off the main thread because every key means a pass over data.yml and the database.
     */
    fun backfillIfNecessary() {
        if (!plugin.configYml.getBool("perform-data-migration")) {
            return
        }

        if (!hasBackfillSource()) {
            return
        }

        if (liveMigration != null) {
            return
        }

        plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS) {
            plugin.scheduler.async().run {
                doBackfill()
            }
        }
    }

    // Implementation notes:
    // - `val source = backfillSource() ?: return`: Loaded here rather than on the main thread: the backup is the whole playerbase as yaml,
    //   and parsing it is the reason the profiles were taken out of data.yml in the first place.
    // - `val throttleMillis = plugin.configYml.getInt("migration-throttle-ms")....`: Runs off the main thread with nothing waiting on it, as the migration's sweep does, so
    //   it is free to take its time rather than hammer the database players are using.
    // - `bookkeeping.setList(BACKFILLED_KEYS_KEY, (alreadyBackfilled + keys.map...`: Recorded whether or not anything was written: a key with nothing left for it in data.yml
    //   has nothing to gain from being swept again next boot.
    private fun doBackfill() {
        val alreadyBackfilled = bookkeeping.getList(BACKFILLED_KEYS_KEY).toSet()

        val keys = KeyRegistry.getRegisteredKeys()
            .filterNot { it.key.toString() in alreadyBackfilled }

        if (keys.isEmpty()) {
            return
        }

        val source = backfillSource() ?: return

        val throttleMillis = plugin.configYml.getInt("migration-throttle-ms").toLong()
        val throttle: () -> Unit = if (throttleMillis > 0) {
            { Thread.sleep(throttleMillis) }
        } else {
            { }
        }

        val written = keys.groupBy { it.isSavedLocally }.entries.sumOf { (isLocal, group) ->
            backfillProfiles(
                from = source,
                to = if (isLocal) localHandler else defaultHandler,
                keys = group.toSet(),
                log = plugin.logger::info,
                pause = throttle
            )
        }

        bookkeeping.setList(BACKFILLED_KEYS_KEY, (alreadyBackfilled + keys.map { it.key.toString() }).toList())

        if (written > 0) {
            plugin.logger.info("Backfilled $written values from data.yml for ${keys.size} keys")
        }
    }

    /**
     * Carry eco's own bookkeeping out of data.yml, on the first boot after the store moved.
     *
     * Reading data.yml is what constructs it, and constructing it is what recreates the file, so
     * this is skipped entirely once the file is gone -- which is the state every server ends up in.
     */
    private fun importDataYmlBookkeeping() {
        if (!dataYmlFile.isFile) {
            return
        }

        if (importBookkeeping(dataYml, bookkeeping)) {
            plugin.logger.info("Moved eco's bookkeeping out of data.yml and into ${localHandler.getID()}")
        }
    }

    /**
     * Retire a data.yml the migration has already finished with.
     *
     * A server migrated by a version that left the profiles there loads, walks and rewrites the
     * whole playerbase as yaml on every boot, reload and autosave -- for data nothing reads. This
     * is the one-off that ends that: the profiles are backed up as a migration backs them up, and
     * then the file goes, because everything else it held now lives in [bookkeeping].
     *
     * Implementation notes:
     * - `val migrated = bookkeeping.get(PREVIOUS_HANDLER_KEY)?.lowercase() == d...`: Only a data.yml the migration is done with. Anything else is still the live store, and
     *   a migration that has not run yet is what reads it.
     * - `val backup = recordedBackfillSource() ?: DataYmlBackup.backup(plugin.d...`: The migration's own backup already holds these profiles, so a second copy is only
     *   taken when the recorded one is gone -- or was never recorded, which is the case this
     *   exists for.
     */
    private fun retireIfNecessary() {
        if (!dataYmlFile.isFile) {
            return
        }

        val migrated = bookkeeping.get(PREVIOUS_HANDLER_KEY)?.lowercase() == defaultHandler.getID() &&
                bookkeeping.getBool(LEGACY_MIGRATED_KEY) &&
                bookkeeping.getBool(LOCAL_MIGRATED_KEY)

        if (!migrated) {
            return
        }

        if (holdsProfiles(dataYml)) {
            val backup = recordedBackfillSource() ?: DataYmlBackup.backup(plugin.dataFolder)

            if (backup == null) {
                plugin.logger.severe("Could not back up data.yml, so it was left in place.")
                return
            }

            retireDataYmlProfiles(bookkeeping, backup.name)
        }

        if (deleteDataYml(plugin.dataFolder)) {
            plugin.logger.info("Removed data.yml. eco keeps its data in ${localHandler.getID()} now.")
        }
    }

    /**
     * The backup recorded as holding the profiles data.yml used to, or null if there is none.
     */
    private fun recordedBackfillSource(): File? =
        bookkeeping.get(BACKFILL_SOURCE_KEY)?.let { name -> File(plugin.dataFolder, name).takeIf { it.isFile } }

    /**
     * Whether there is anything for the backfill to read, without reading it.
     */
    private fun hasBackfillSource(): Boolean =
        recordedBackfillSource() != null || dataYmlFile.isFile && holdsProfiles(dataYml)

    /**
     * The store the backfill reads a late-registered key's data out of.
     *
     * The migration's backup, once there is one: data.yml keeps only eco's own bookkeeping after a
     * migration, and the backup is the copy of the playerbase it took before it ran. A server that
     * migrated before backups were recorded still has the profiles in data.yml, and reads those.
     *
     * Implementation notes:
     * - `return YamlPersistentDataHandler(Configs.fromFile(recorded, ConfigType...`: The type is passed rather than inferred: the backup's extension is .bak, and the
     *   inferring overload answers with an empty config for an extension it does not know.
     */
    private fun backfillSource(): PersistentDataHandler? {
        val recorded = recordedBackfillSource()

        if (recorded == null) {
            return if (dataYmlFile.isFile && holdsProfiles(dataYml)) {
                YamlPersistentDataHandler(dataYml)
            } else {
                null
            }
        }

        return YamlPersistentDataHandler(Configs.fromFile(recorded, ConfigType.YAML))
    }

    // Implementation notes:
    // - `"yaml" -> YamlPersistentDataHandler.Factory`: yaml is no longer registered, so the migration reaches its read-only factory directly.
    private fun factoryFor(handlerId: String?): PersistentDataHandlerFactory? = when (handlerId) {
        null -> null
        "yaml" -> YamlPersistentDataHandler.Factory
        else -> PersistentDataHandlers[handlerId]
    }

    /** The namespaces of the plugins that set `migrate-all-keys` in their eco.yml. */
    private fun namespacesMigratingAllKeys(): Set<String> =
        EcoPlugin.getPluginNames()
            .mapNotNull { EcoPlugin.getPlugin(it) }
            .filter { it.props.migratesAllKeys }
            .mapTo(mutableSetOf()) { it.getID() }

    // Implementation notes:
    // - `plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS)`: Run after 5 ticks to allow plugins to load their data keys
    private fun scheduleMigration(fromFactory: PersistentDataHandlerFactory, kind: MigrationKind) {
        ServerLocking.lock("Migrating player data! Check console for more information.")

        plugin.scheduler.global().runLater(REFRESH_DELAY_TICKS) {
            doMigrate(fromFactory, kind)
        }
    }

    // Implementation notes:
    // - `val readsDataYml = fromFactory == YamlPersistentDataHandler.Factory`: No backup, no migration: this is the one operation that rewrites every profile at once,
    //   and the server stays locked rather than proceeding without a way back.
    //
    //   Only for a migration that reads data.yml, though. Every other source has its own store,
    //   and on a server that has already retired data.yml there is no file to copy -- so
    //   demanding one would lock a server that had nothing at risk.
    // - `val toHandler = if (kind == MigrationKind.LOCAL_HANDLER) localHandler ...`: The local handler is the target only when the configured handler is already migrated and
    //   the local keys are what is left behind in data.yml.
    // - `if (kind == MigrationKind.LOCAL_HANDLER) it.filterTo(mutableSetOf()) {...`: A local migration carries only the keys that route locally; the rest already live in
    //   the configured handler. Every other migration carries the whole registry, which on a
    //   sqlite server is also how the local keys get carried.
    // - `fromHandler.shutdown()`: The source handler is only ever built for this migration, and its pool holds fixed
    //   threads that would otherwise keep the JVM alive.
    // - `bookkeeping.setBool(LOCAL_MIGRATED_KEY, true)`: A default-handler migration on a sqlite server carried the local keys in the same pass,
    //   so the local flag is set alongside it rather than firing a second migration next boot.
    // - `bookkeeping.setList(BACKFILLED_KEYS_KEY, keys.map { it.key.toString() ...`: Everything carried here is done with data.yml, so the backfill never sweeps it again.
    // - `if (backup != null)`: Only for a migration that read data.yml: another handler's profiles were never in it.
    // - `deleteDataYml(plugin.dataFolder)`: The bookkeeping lives in the database now, so the file has nothing left to hold.
    private fun doMigrate(fromFactory: PersistentDataHandlerFactory, kind: MigrationKind) {
        val readsDataYml = fromFactory == YamlPersistentDataHandler.Factory
        val backup = if (readsDataYml) DataYmlBackup.backup(plugin.dataFolder) else null

        if (readsDataYml && backup == null) {
            plugin.logger.severe("Could not back up data.yml, so the migration has been aborted.")
            plugin.logger.severe("The server will stay locked. Fix the file permissions and restart.")
            return
        }

        val toHandler = if (kind == MigrationKind.LOCAL_HANDLER) localHandler else defaultHandler

        plugin.logger.info("eco is migrating player data")
        plugin.logger.info("${fromFactory.id} --> ${toHandler.getID()}")
        plugin.logger.info("This will take a while! Players will not be able to join during this time.")

        val keys = KeyRegistry.getRegisteredKeys().let {
            if (kind == MigrationKind.LOCAL_HANDLER) it.filterTo(mutableSetOf()) { key -> key.isSavedLocally } else it
        }

        val allKeysNamespaces = if (kind == MigrationKind.LOCAL_HANDLER) emptySet() else namespacesMigratingAllKeys()

        val fromHandler = fromFactory.create(plugin, lazyDataYml)

        migrateProfiles(from = fromHandler, to = toHandler, keys, allKeysNamespaces, log = plugin.logger::info)

        plugin.logger.info("Profile writes submitted! Waiting for completion...")
        toHandler.shutdown()

        fromHandler.shutdown()
        (fromHandler as? DatabasePersistentDataHandler)?.closePool()

        plugin.logger.info("Updating previous handler...")
        bookkeeping.set(key = PREVIOUS_HANDLER_KEY, value = defaultHandler.getID())
        bookkeeping.setBool(LEGACY_MIGRATED_KEY, true)
        bookkeeping.setBool(LOCAL_MIGRATED_KEY, true)
        bookkeeping.setList(BACKFILLED_KEYS_KEY, keys.map { it.key.toString() })

        if (backup != null) {
            retireDataYmlProfiles(bookkeeping, backup.name)

            deleteDataYml(plugin.dataFolder)
        }

        plugin.logger.info("The server will now automatically be restarted...")

        plugin.server.shutdown()
    }
}
