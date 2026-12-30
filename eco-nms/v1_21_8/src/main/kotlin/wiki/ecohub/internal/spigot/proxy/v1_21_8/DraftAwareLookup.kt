package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import wiki.ecohub.core.nms.PendingContent
import java.util.Optional

/**
 * Wraps the live registry lookup so that references to content the same publish is writing
 * resolve to a placeholder instead of an error.
 *
 * @property delegate The live registry lookup.
 * @property pending The content being written.
 */
internal class DraftAwareLookup(
    val delegate: RegistryOps.RegistryInfoLookup,
    val pending: PendingContent
) : RegistryOps.RegistryInfoLookup {
    override fun <T> lookup(
        registryKey: ResourceKey<out Registry<out T>>
    ): Optional<RegistryOps.RegistryInfo<T>> {
        val info = delegate.lookup(registryKey)

        if (info.isEmpty) {
            return info
        }

        val dir = Registries.elementsDirPath(registryKey)
        val elements = pending.elementsIn(dir)
        val tags = pending.tagsIn(dir)

        if (elements.isEmpty() && tags.isEmpty()) {
            return info
        }

        return info.map { registry ->
            RegistryOps.RegistryInfo(
                registry.owner(),
                DatapackCodec.DraftAwareGetter(registry.owner(), registry.getter(), elements, tags),
                registry.elementsLifecycle()
            )
        }
    }

    // Present on the interface since 1.21.8 and unchanged at 26.2; nothing about pending
    // content applies to it, so it delegates untouched.
    override fun lookupForValueCopyViaBuilders(): HolderLookup.Provider =
        delegate.lookupForValueCopyViaBuilders()
}
