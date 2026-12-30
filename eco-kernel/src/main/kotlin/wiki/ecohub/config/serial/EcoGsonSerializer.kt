package wiki.ecohub.config.serial

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import wiki.ecohub.config.Config
import java.lang.reflect.Type

/**
 * Serializes a [Config] to JSON as its map of values.
 */
object EcoGsonSerializer : JsonSerializer<Config> {
    /**
     * The Gson instance, with pretty printing and every [Config] serialized by this.
     */
    val gson = GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        // By hierarchy, not by exact type: a nested section reaches gson as a value in a
        // Map<String, Any?>, so it is serialized by its runtime type. An exact-type adapter never
        // fires there, and the section is written out as its own fields rather than its contents.
        .registerTypeHierarchyAdapter(Config::class.java, this)
        .create()!!

    override fun serialize(src: Config, typeOfSrc: Type, context: JsonSerializationContext): JsonElement = gson.toJsonTree(src.toMap())
}
