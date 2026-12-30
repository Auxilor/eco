package wiki.ecohub.plugin

import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.core.Eco
import wiki.ecohub.core.EcoItemApi
import wiki.ecohub.core.nms.item.FastItemStackFactoryProxy
import wiki.ecohub.core.nms.item.ItemComponentsProxy
import wiki.ecohub.core.nms.item.SNBTConverterProxy
import wiki.ecohub.core.nms.item.SkullProxy

/**
 * Reads and writes item data through the NMS proxies.
 */
internal object SpigotItems : EcoItemApi {
    private val ecoPlugin
        get() = Eco.get().getEcoPlugin()

    override fun createFastItemStack(itemStack: ItemStack) =
        ecoPlugin.getProxy(FastItemStackFactoryProxy::class.java).create(itemStack)

    override fun fromSNBT(snbt: String) =
        ecoPlugin.getProxy(SNBTConverterProxy::class.java).fromSNBT(snbt)

    override fun toSNBT(itemStack: ItemStack) =
        ecoPlugin.getProxy(SNBTConverterProxy::class.java).toSNBT(itemStack)

    override fun testableItemFromSNBT(snbt: String) =
        ecoPlugin.getProxy(SNBTConverterProxy::class.java).makeSNBTTestable(snbt)

    override fun withComponents(item: ItemStack, components: Map<String, Any>) =
        ecoPlugin.getProxy(ItemComponentsProxy::class.java).withComponents(item, components)

    override fun getComponents(item: ItemStack) =
        ecoPlugin.getProxy(ItemComponentsProxy::class.java).getComponents(item)

    override fun getComponent(item: ItemStack, key: String) =
        ecoPlugin.getProxy(ItemComponentsProxy::class.java).getComponent(item, key)

    override fun removeComponents(item: ItemStack, keys: Collection<String>) =
        ecoPlugin.getProxy(ItemComponentsProxy::class.java).removeComponents(item, keys)

    override fun getSkullTexture(meta: SkullMeta): String? =
        ecoPlugin.getProxy(SkullProxy::class.java).getSkullTexture(meta)

    override fun setSkullTexture(meta: SkullMeta, base64: String) {
        ecoPlugin.getProxy(SkullProxy::class.java).setSkullTexture(meta, base64)
    }
}
