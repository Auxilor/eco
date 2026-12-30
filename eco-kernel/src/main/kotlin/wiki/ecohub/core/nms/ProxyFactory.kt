package wiki.ecohub.core.nms

/**
 * Factory to make proxies.
 *
 * Each plugin that declares a proxy package gets its own factory, which resolves proxy
 * interfaces to the implementation for the running server version.
 */
interface ProxyFactory {
    /**
     * Get the proxy implementation.
     *
     * @param T          The proxy type.
     * @param proxyClass The proxy class.
     * @return The proxy implementation.
     */
    fun <T : Any> getProxy(proxyClass: Class<T>): T
}
