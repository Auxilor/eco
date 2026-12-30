package wiki.ecohub.config.serial

import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.nodes.Node
import org.yaml.snakeyaml.representer.Represent
import org.yaml.snakeyaml.representer.Representer
import wiki.ecohub.config.Config

/**
 * A YAML representer that writes a [Config] as its map of values.
 */
class EcoRepresenter : Representer(DumperOptions()) {
    init {
        multiRepresenters[Config::class.java] = RepresentConfig(checkNotNull(multiRepresenters[Map::class.java]))
    }

    private class RepresentConfig(
        val handle: Represent
    ) : Represent {
        override fun representData(data: Any): Node {
            data as Config
            return handle.representData(data.toMap())
        }
    }
}
