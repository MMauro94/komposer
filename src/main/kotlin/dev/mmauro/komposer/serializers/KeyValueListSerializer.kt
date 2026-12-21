package dev.mmauro.komposer.serializers

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encoding.Encoder

/**
 * Writes a map as a list of `key=value`. Unlike the map form, it can hold keys starting with `x-`, which compose would
 * read as extensions.
 */
object KeyValueListSerializer : KSerializerUnsupportedDeserialization<Map<String, String>> {
    private val delegate = ListSerializer(String.serializer())
    override val descriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: Map<String, String>) {
        encoder.encodeSerializableValue(delegate, value.map { (key, entry) -> "$key=$entry" })
    }
}
