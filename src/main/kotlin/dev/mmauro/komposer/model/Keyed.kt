package dev.mmauro.komposer.model

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.CompositeEncoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.serializer

public interface Keyed {
    public val key: String
}

/** Writes a list of [Keyed] items as a map from each key to the item without its `key` field. */
internal open class KeyedListSerializer<T : Keyed>(
    valueSerializer: KSerializer<T>,
) : KSerializerUnsupportedDeserialization<List<T>> {

    private val mapSerializer = MapSerializer(String.serializer(), WithoutKeySerializer(valueSerializer))

    override val descriptor = mapSerializer.descriptor

    override fun serialize(encoder: Encoder, value: List<T>) {
        encoder.encodeSerializableValue(mapSerializer, value.associateBy { it.key })
    }
}

private class WithoutKeySerializer<T>(private val delegate: KSerializer<T>) : KSerializerUnsupportedDeserialization<T> {
    override val descriptor = delegate.descriptor
    private val keyIndex = descriptor.getElementIndex("key")

    override fun serialize(encoder: Encoder, value: T) {
        delegate.serialize(SkipKeyEncoder(encoder, keyIndex), value)
    }
}

private class SkipKeyEncoder(private val encoder: Encoder, private val keyIndex: Int) : Encoder by encoder {
    override fun beginStructure(descriptor: SerialDescriptor): CompositeEncoder {
        return SkipKeyCompositeEncoder(encoder.beginStructure(descriptor), keyIndex)
    }

    override fun <T> encodeSerializableValue(serializer: SerializationStrategy<T>, value: T) {
        serializer.serialize(this, value)
    }
}

private class SkipKeyCompositeEncoder(
    private val encoder: CompositeEncoder,
    private val keyIndex: Int,
) : CompositeEncoder by encoder {
    override fun encodeStringElement(descriptor: SerialDescriptor, index: Int, value: String) {
        if (index != keyIndex) encoder.encodeStringElement(descriptor, index, value)
    }
}
