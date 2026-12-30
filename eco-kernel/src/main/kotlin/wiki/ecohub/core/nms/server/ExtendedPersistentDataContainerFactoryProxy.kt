package wiki.ecohub.core.nms.server

import org.bukkit.persistence.PersistentDataContainer
import wiki.ecohub.data.pdc.ExtendedPersistentDataContainer

/**
 * Proxy for creating extended persistent data containers.
 */
interface ExtendedPersistentDataContainerFactoryProxy {
    /**
     * Wrap a persistent data container.
     *
     * @param pdc The container.
     * @return The extended container.
     */
    fun adapt(pdc: PersistentDataContainer): ExtendedPersistentDataContainer
    /**
     * Create a new empty persistent data container.
     *
     * @return The container.
     */
    fun newPdc(): PersistentDataContainer
}
