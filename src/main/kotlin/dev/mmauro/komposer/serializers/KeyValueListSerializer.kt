package dev.mmauro.komposer.serializers

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encoding.Encoder

/**
 * Writes a map as a list of `key=value`, one entry per value, or just `key` for a null value. Unlike the map form, it
 * can hold keys starting with `x-`, which compose would read as extensions.
 */
internal open class KeyValueListSerializer<V>(
    private val values: (V) -> List<Any?>,
) : KSerializerUnsupportedDeserialization<Map<String, V>> {
    private val delegate = ListSerializer(String.serializer())
    override val descriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: Map<String, V>) {
        val entries = value.flatMap { [key, entry] -> values(entry).map { if (it == null) key else "$key=$it" } }
        encoder.encodeSerializableValue(delegate, entries)
    }
}

internal object StringKeyValueListSerializer : KeyValueListSerializer<String>({ listOf(it) })

internal object NullableStringKeyValueListSerializer : KeyValueListSerializer<String?>({ listOf(it) })
