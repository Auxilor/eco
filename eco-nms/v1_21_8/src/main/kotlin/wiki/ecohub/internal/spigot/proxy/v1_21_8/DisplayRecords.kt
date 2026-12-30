package wiki.ecohub.internal.spigot.proxy.v1_21_8

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import io.papermc.paper.adventure.AdventureComponent
import net.kyori.adventure.text.Component
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtIo
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.contents.PlainTextContents
import net.minecraft.resources.RegistryOps
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco
import wiki.ecohub.core.nms.server.DisplayRecordsProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import wiki.ecohub.internal.spigot.proxy.common.item.unstyled
import wiki.ecohub.internal.spigot.proxy.common.mergeIfNeeded
import wiki.ecohub.internal.spigot.proxy.common.toAdventure
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.ui.display.Display
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.BitSet
import java.util.Optional
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.item.ItemStack as NMSItemStack

private const val RECORD_KEY = "eco_display"
private const val DATA_KEY = "data"
private const val SIGNATURE_KEY = "signature"
private const val SIGNATURE_ALGORITHM = "HmacSHA256"
private const val CIPHER_ALGORITHM = "AES/CTR/NoPadding"
private const val CIPHER_IV_LENGTH = 16
private const val KEY_LENGTH = 32
private const val KEY_FILE_NAME = "display-keys.dat"
private const val MAX_RECORD_SIZE = 8192
private const val SEALED_CACHE_SIZE = 10_000L
private const val LINES_KEY = "lines"
private const val RESTORE_KEY = "restore"
private const val PLAIN_LORE_KEY = "plain_lore"

/**
 * The insertion on display lines, which must match the one eco-kernel marks them with.
 */
private const val DISPLAY_MARKER = "eco:display"

/**
 * The legacy display line prefix, which must match the one eco-kernel recognises.
 */
private const val LEGACY_PREFIX = "§z"

private class RecordKeys(
    val signing: SecretKeySpec,
    val cipher: SecretKeySpec
)

private enum class KeptLore {
    STYLED,
    PLAIN
}

/**
 * This version's [DisplayRecordsProxy], storing a signed and encrypted record of display changes on items so they can be reverted.
 *
 * @param keyFile The file the signing and cipher keys are kept in.
 * @param registryOps Supplier of the registry ops used to encode components.
 */
class DisplayRecords(
    // Implementation notes:
    // - `customData.keyNames().remove(RECORD_KEY)`: CompoundTag#remove returns a Tag from 26.1, so calling it can't link on every version.
    private val keyFile: File = File(Eco.get().getEcoPlugin().dataFolder, KEY_FILE_NAME),
    registryOps: () -> RegistryOps<Tag> = {
        (Bukkit.getServer() as CraftServer).server.registryAccess().createSerializationContext(NbtOps.INSTANCE)
    }
) : DisplayRecordsProxy {
    private val registryOps by lazy(registryOps)

    private val keys by lazy { loadKeys() }

    private val signers = ThreadLocal.withInitial {
        Mac.getInstance(SIGNATURE_ALGORITHM).apply { init(keys.signing) }
    }

    private val ciphers = ThreadLocal.withInitial {
        Cipher.getInstance(CIPHER_ALGORITHM)
    }

    private val sealedRecords: Cache<CompoundTag, Optional<CompoundTag>> = Caffeine.newBuilder()
        .maximumSize(SEALED_CACHE_SIZE)
        .build()

    override fun mirror(itemStack: ItemStack): ItemStack =
        itemStack as? CraftItemStack ?: itemStack.asNMSStack().asBukkitStack()

    override fun getLoreState(itemStack: ItemStack): Any? =
        itemStack.asNMSStack().get(DataComponents.LORE)

    override fun getLore(loreState: Any?): List<Component> =
        (loreState as? ItemLore)?.run { lines.map { it.toAdventure() } }.orEmpty()

    override fun mayHaveDisplayLines(itemStack: ItemStack): Boolean =
        itemStack.asNMSStack().get(DataComponents.LORE)?.run { lines.any { it.mayBeDisplayLine() } } == true

    /**
     * If a server component may be a display line. Adventure drops empty children on conversion,
     * so the shape of the server component can't tell which part ends up owning the line. A wrong
     * true only costs the conversion, but a wrong false would leave display lines on the item.
     *
     * Paper's Adventure-backed components are checked directly, as reading their style would
     * convert them.
     */
    private fun NMSComponent.mayBeDisplayLine(): Boolean =
        if (Platform.current.isPaper && this is AdventureComponent) {
            Display.isDisplayLine(this.toAdventure())
        } else {
            this.hasDisplayMark()
        }

    private fun NMSComponent.hasDisplayMark(): Boolean =
        style.insertion == DISPLAY_MARKER
                || (contents as? PlainTextContents)?.run { text().contains(LEGACY_PREFIX) } == true
                || siblings.any { it.hasDisplayMark() }

    override fun setLore(itemStack: ItemStack, lore: List<Component>) {
        val handle = itemStack.asNMSStack()
        handle.set(
            DataComponents.LORE,
            ItemLore(lore.map { line -> (if (Display.isDisplayLine(line)) line.unstyled() else line).toNMS() })
        )
        itemStack.mergeIfNeeded(handle)
    }

    override fun record(itemStack: ItemStack, snapshot: ItemStack, displayLines: IntArray) {
        val handle = itemStack.asNMSStack()
        val snapshotHandle = snapshot.asNMSStack()

        if (handle.item != snapshotHandle.item || handle.count != snapshotHandle.count) {
            return
        }

        val beforePatch = snapshotHandle.componentsPatch
        val afterPatch = handle.componentsPatch

        if (displayLines.isEmpty() && beforePatch == afterPatch) {
            return
        }

        val before = snapshotHandle.components
        val after = handle.components
        val keptLore = if (displayLines.isEmpty()) null else keptLore(before, after, displayLines)
        val restore = DataComponentPatch.builder()

        (beforePatch.changedTypes() + afterPatch.changedTypes())
            .filterNot { it == DataComponents.LORE && keptLore != null }
            .filter { before.get(it) != after.get(it) }
            .forEach { restoreTo(restore, it, before) }

        val sealed = sealRestore(restore.build(), displayLines, keptLore) ?: return

        handle.set(
            DataComponents.CUSTOM_DATA,
            handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).update {
                it.put(RECORD_KEY, sealed)
            }
        )

        itemStack.mergeIfNeeded(handle)
    }

    private fun sealRestore(restore: DataComponentPatch, displayLines: IntArray, keptLore: KeptLore?): CompoundTag? {
        if (displayLines.isEmpty() && restore.isEmpty) {
            return null
        }

        val encoded = DataComponentPatch.CODEC.encodeStart(registryOps, restore).result().orElse(null) ?: return null

        return seal(CompoundTag().apply {
            putIntArray(LINES_KEY, displayLines)
            put(RESTORE_KEY, encoded)

            if (keptLore == KeptLore.PLAIN) {
                putBoolean(PLAIN_LORE_KEY, true)
            }
        })
    }

    override fun restore(itemStack: ItemStack): Boolean {
        var restored = false

        while (restoreOnce(itemStack)) {
            restored = true
        }

        return restored
    }

    /**
     * Paper can check for the key without copying the tag; Spigot cannot.
     */
    private fun restoreOnce(itemStack: ItemStack): Boolean {
        val handle = itemStack.asNMSStack()
        val data = handle.get(DataComponents.CUSTOM_DATA) ?: return false
        if (Platform.current.isPaper && !data.contains(RECORD_KEY)) {
            return false
        }
        val customData = data.copyTag().takeIf { it.contains(RECORD_KEY) } ?: return false
        val record = customData.compoundOrNull(RECORD_KEY)?.let { open(it).orElse(null) }
        customData.keyNames().remove(RECORD_KEY)

        if (customData.isEmpty) {
            handle.remove(DataComponents.CUSTOM_DATA)
        } else {
            handle.set(DataComponents.CUSTOM_DATA, CustomData.of(customData))
        }

        val restored = record != null && restoreFrom(handle, record)
        itemStack.mergeIfNeeded(handle)

        return restored
    }

    private fun restoreFrom(handle: NMSItemStack, record: CompoundTag): Boolean {
        val displayLines = record.intArrayOrNull(LINES_KEY) ?: IntArray(0)
        val restore = record.get(RESTORE_KEY)
            ?.let { DataComponentPatch.CODEC.parse(registryOps, it).result().orElse(null) }
            ?: return false
        val lore = handle.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines

        if (!isStrictlyIncreasingWithin(displayLines, lore.size)
            || displayLines.any { !Display.isDisplayLine(lore[it].toAdventure()) }
        ) {
            return false
        }

        if (displayLines.isNotEmpty()) {
            val displayed = displayLines.toBitSet()
            val kept = lore.filterIndexed { index, _ -> !displayed[index] }
            handle.set(
                DataComponents.LORE,
                if (record.booleanOr(PLAIN_LORE_KEY, false)) ItemLore(kept, kept) else ItemLore(kept)
            )
        }

        handle.applyComponents(restore)

        return true
    }

    private fun seal(record: CompoundTag): CompoundTag? =
        sealedRecords.get(record) { encrypt(it) }.map { it.copy() }.orElse(null)

    private fun encrypt(record: CompoundTag): Optional<CompoundTag> {
        val data = ByteArrayOutputStream().also { DataOutputStream(it).use { output -> NbtIo.write(record, output) } }.toByteArray()

        if (data.size > MAX_RECORD_SIZE) {
            return Optional.empty()
        }

        val signature = signers.get().doFinal(data)

        return Optional.of(CompoundTag().apply {
            putByteArray(DATA_KEY, crypt(signature, data))
            putByteArray(SIGNATURE_KEY, signature)
        })
    }

    private fun open(sealed: CompoundTag): Optional<CompoundTag> {
        val encrypted = sealed.byteArrayOrNull(DATA_KEY) ?: return Optional.empty()
        val signature = sealed.byteArrayOrNull(SIGNATURE_KEY) ?: return Optional.empty()

        if (signature.size < CIPHER_IV_LENGTH || encrypted.size > MAX_RECORD_SIZE) {
            return Optional.empty()
        }

        val data = crypt(signature, encrypted)

        if (!MessageDigest.isEqual(signature, signers.get().doFinal(data))) {
            return Optional.empty()
        }

        return runCatching { DataInputStream(ByteArrayInputStream(data)).use { NbtIo.read(it) } }
            .map { Optional.of(it) }
            .getOrDefault(Optional.empty())
    }

    private fun crypt(signature: ByteArray, data: ByteArray): ByteArray =
        ciphers.get().run {
            init(Cipher.ENCRYPT_MODE, keys.cipher, IvParameterSpec(signature, 0, CIPHER_IV_LENGTH))
            doFinal(data)
        }

    private fun loadKeys(): RecordKeys {
        val bytes = keyFile.takeIf { it.isFile && it.length() == KEY_LENGTH * 2L }?.readBytes()
            ?: ByteArray(KEY_LENGTH * 2).also { byteArray ->
                SecureRandom().nextBytes(byteArray)
                keyFile.parentFile?.mkdirs()
                keyFile.writeBytes(byteArray)
            }

        return RecordKeys(
            signing = SecretKeySpec(bytes, 0, KEY_LENGTH, SIGNATURE_ALGORITHM),
            cipher = SecretKeySpec(bytes, KEY_LENGTH, KEY_LENGTH, "AES")
        )
    }

    private fun isStrictlyIncreasingWithin(values: IntArray, size: Int): Boolean =
        values.size <= size && values.indices.all { index ->
            values[index] in 0 until size && (index == 0 || values[index] > values[index - 1])
        }

    private fun IntArray.toBitSet(): BitSet =
        BitSet().also { bits -> this.forEach { bits.set(it) } }

    private fun keptLore(before: DataComponentMap, after: DataComponentMap, displayLines: IntArray): KeptLore? {
        val beforeLore = before.get(DataComponents.LORE) ?: ItemLore.EMPTY
        val afterLines = (after.get(DataComponents.LORE) ?: ItemLore.EMPTY).lines

        val displayed = displayLines.toBitSet()

        if (afterLines.filterIndexed { index, _ -> !displayed[index] } != beforeLore.lines) {
            return null
        }

        return when (beforeLore) {
            ItemLore(beforeLore.lines) -> KeptLore.STYLED
            ItemLore(beforeLore.lines, beforeLore.lines) -> KeptLore.PLAIN
            else -> null
        }
    }

    private fun DataComponentPatch.changedTypes(): Set<DataComponentType<*>> =
        split().let { it.added().keySet() + it.removed() }

    @Suppress("UNCHECKED_CAST")
    private fun restoreTo(
        builder: DataComponentPatch.Builder,
        type: DataComponentType<*>,
        before: DataComponentMap
    ) {
        val typed = type as DataComponentType<Any>
        val value = before.get(typed)

        if (value == null) {
            builder.remove(typed)
        } else {
            builder.set(typed, value)
        }
    }
}
