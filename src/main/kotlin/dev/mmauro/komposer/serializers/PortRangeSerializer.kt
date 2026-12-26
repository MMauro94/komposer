package dev.mmauro.komposer.serializers

import dev.mmauro.komposer.model.workload.PortRange
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

internal object PortRangeSerializer : KSerializerUnsupportedDeserialization<PortRange> {
    override val descriptor = PrimitiveSerialDescriptor("PortRange", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: PortRange) {
        encoder.encodeString(value.toString())
    }
}
