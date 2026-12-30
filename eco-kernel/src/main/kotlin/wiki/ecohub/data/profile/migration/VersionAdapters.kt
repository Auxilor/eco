package wiki.ecohub.data.profile.migration

import wiki.ecohub.core.Version
import wiki.ecohub.data.ExternalDataStoreObjectAdapter

/**
 * Stores eco [Version] objects as strings in the external data store.
 */
object VersionToStringAdapter: ExternalDataStoreObjectAdapter<Version, String>(
    Version::class.java,
    String::class.java
) {
    override fun toAccessedObject(obj: String): Version = Version(obj)

    override fun toStoredObject(obj: Version): String = obj.toString()
}

/**
 * Stores objects of a version class as strings, building them with its single string constructor.
 *
 * @param className The fully qualified name of the version class.
 */
class MavenVersionToStringAdapter(
    className: String
): ExternalDataStoreObjectAdapter<Any, String>(
    Class.forName(className),
    String::class.java
) {
    private val constructor = Class.forName(className)
        .getConstructor(String::class.java)

    override fun toAccessedObject(obj: String): Any = constructor.newInstance(obj)

    override fun toStoredObject(obj: Any): String = obj.toString()
}
