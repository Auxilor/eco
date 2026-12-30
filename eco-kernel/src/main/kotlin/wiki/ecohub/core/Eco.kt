package wiki.ecohub.core

import com.google.common.base.Preconditions
import org.jetbrains.annotations.ApiStatus

/**
 * Holds the instance of eco for bridging between the frontend and backend.
 *
 * **Do not use this in your plugins!** It can and will contain
 * breaking changes between minor versions and even patches, and you will create compatibility
 * issues by depending on it. All parts of this have been abstracted into logically named API
 * components that you can use instead.
 *
 * @see Eco.get
 */
@ApiStatus.Internal
interface Eco :
    EcoFactoryApi,
    EcoConfigApi,
    EcoPluginApi,
    EcoProfileApi,
    EcoProfileStorageApi,
    EcoDisplayApi,
    EcoExperienceBarApi,
    EcoItemApi,
    EcoEntityApi,
    EcoExpressionApi,
    EcoServerApi,
    EcoEnchantmentApi {
    /**
     * Static members of [Eco].
     */
    companion object {
        /**
         * Get the instance of eco; the bridge between the api frontend and the implementation backend.
         *
         * @return The instance of eco.
         * @throws NullPointerException If eco has not yet been initialized.
         */
        @ApiStatus.Internal
        @JvmStatic
        fun get(): Eco = checkNotNull(Instance.get())
    }

    /**
     * Manages the internal frontend -> backend communication.
     */
    @ApiStatus.Internal
    object Instance {
        /**
         * Instance of eco.
         */
        @ApiStatus.Internal
        private var eco: Eco? = null

        /**
         * Initialize eco.
         *
         * Can only be called once, by the eco implementation itself.
         *
         * @param eco The instance of eco.
         * @throws IllegalArgumentException If eco has already been initialized.
         */
        @ApiStatus.Internal
        internal fun set(eco: Eco) {
            Preconditions.checkArgument(Instance.eco == null, "Already initialized!")

            Instance.eco = eco
        }

        /**
         * Get eco.
         *
         * @return The instance of eco, or null if it has not been set yet.
         */
        internal fun get(): Eco? = eco
    }
}
