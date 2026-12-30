package wiki.ecohub.internal.spigot.proxy.v1_21_8

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderOwner
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryDataLoader
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.CraftServer
import wiki.ecohub.core.nms.PendingContent
import wiki.ecohub.core.nms.server.DatapackCodecProxy
import wiki.ecohub.util.attempt
import java.util.Optional

/**
 * Codec-level datapack validation.
 *
 * JSON syntax and path shape checks pass a bad enum value or a missing required field straight
 * through to a server that then refuses to boot. This decodes the entry through the server's own
 * codec: the same one that would reject it at startup.
 *
 * Only two symbols are needed, and both are stable across every supported version:
 * `RegistryData.key()` and `RegistryData.elementCodec()`. `requiredNonEmpty()`, which became
 * `validator()` at 26.1.2, is deliberately not touched, and neither is `ResourceLocation`, which
 * became `Identifier` at 1.21.11. That is what lets one implementation serve all versions.
 */
class DatapackCodec : DatapackCodecProxy {
    private val registries: Map<String, RegistryDataLoader.RegistryData<*>> by lazy {
        (RegistryDataLoader.WORLDGEN_REGISTRIES + RegistryDataLoader.DIMENSION_REGISTRIES)
            .associateBy { Registries.elementsDirPath(it.key()) }
    }

    override fun validatableRegistries(): Set<String> = registries.keys

    /**
     * Implementation notes:
     * - `val ops = registryOps(pending) ?: return null`: Registry-aware ops, so that fields referencing other registry entries resolve instead of
     *   failing as "can't parse without registry ops".
     * - `if (pending.isEmpty())`: A placeholder holder for pending content is unbound: a codec that dereferences one
     *   during decode, rather than merely resolving it, throws. With nothing pending there is
     *   no placeholder to blame, so the throw is the answer and the entry is refused.
     *
     *   With content pending the entry keeps only its syntax and path checks, because refusing
     *   it would fail exactly the publishes this exists to support. That is weaker than a real
     *   decode, so it is logged: the alternative is a decode bug that never surfaces.
     */
    override fun validate(registryDirPath: String, json: String, pending: PendingContent): String? {
        val data = registries[registryDirPath] ?: return null

        val ops = registryOps(pending) ?: return null

        val element = attempt {
            JsonParser.parseString(json)
        }.getOrElse { e ->
            return e.message ?: "malformed JSON"
        }

        return runCatching {
            data.elementCodec()
                .parse(ops, element)
                .error()
                .map { it.message() }
                .orElse(null)
        }.getOrElse { e ->
            if (pending.isEmpty()) {
                "codec validation threw (${e.message.orEmpty()})"
            } else {
                Bukkit.getLogger().warning(
                    "[eco] $registryDirPath entry fell back to syntax and path checks only: codec " +
                        "decode threw while resolving content this publish is writing ($e)"
                )

                null
            }
        }
    }

    private fun registryOps(pending: PendingContent): DynamicOps<JsonElement>? = runCatching {
        val live = (Bukkit.getServer() as CraftServer).server
            .registryAccess()
            .createSerializationContext(JsonOps.INSTANCE)

        if (pending.isEmpty()) {
            live
        } else {
            RegistryOps.create(JsonOps.INSTANCE, DraftAwareLookup(live.lookupProvider, pending))
        }
    }.getOrNull()

    /**
     * Wraps a live registry getter so that [elements] and [tags] the same publish is writing
     * resolve to stand-in references instead of nothing.
     */
    internal class DraftAwareGetter<T>(
        private val owner: HolderOwner<T>,
        private val live: HolderGetter<T>,
        private val elements: Set<String>,
        private val tags: Set<String>
    ) : HolderGetter<T> {
        override fun get(key: ResourceKey<T>): Optional<Holder.Reference<T>> {
            val found = live.get(key)

            if (found.isPresent || idOf(key) !in elements) {
                return found
            }

            return Optional.of(Holder.Reference.createStandAlone(owner, key))
        }

        override fun get(key: TagKey<T>): Optional<HolderSet.Named<T>> {
            val found = live.get(key)

            if (found.isPresent || idOf(key) !in tags) {
                return found
            }

            return Optional.of(HolderSet.emptyNamed(owner, key))
        }
    }

    private companion object {
        /**
         * The ID part of a `ResourceKey` or `TagKey`, read out of `toString()`.
         *
         * Deliberately not `location()`: that accessor returns `ResourceLocation` at 1.21.8 and
         * `Identifier` at 1.21.11, and it was renamed to `identifier()` along the way, so calling
         * it would break the one-implementation-serves-all-versions property this class depends on.
         * `toString()` is declared on classes whose own names never moved.
         *
         * `ResourceKey[minecraft:worldgen/biome / ns:key]` and
         * `TagKey[registry=minecraft:worldgen/biome, location=ns:key]` both end with the ID. If a
         * future format change breaks the parse, the miss is a no-match, which leaves validation
         * exactly as strict as it was before this existed.
         */
        fun idOf(key: Any): String {
            val text = key.toString().removeSuffix("]")

            return text.substringAfterLast(" / ")
                .substringAfterLast('=')
                .trim()
        }
    }
}
