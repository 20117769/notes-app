package persistence

import tools.jackson.databind.ObjectMapper
import java.io.File

/**
 * A [Serializer] that stores objects as JSON, using Jackson.
 *
 * @property file the file that the JSON is written to and read from.
 */
class JSONSerializer(
    private val file: File,
) : Serializer {
    private val mapper = ObjectMapper()

    override fun write(obj: Any?) {
        mapper.writeValue(file, obj)
    }

    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
