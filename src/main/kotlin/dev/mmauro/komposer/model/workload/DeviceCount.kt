package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = DeviceCountSerializer::class)
public sealed interface DeviceCount {
    public data object All : DeviceCount

    public data class Exactly(val value: Int) : DeviceCount {
        init {
            require(value >= 0) { "count must not be negative" }
        }
    }
}

internal object DeviceCountSerializer : KSerializerUnsupportedDeserialization<DeviceCount> {
    override val descriptor = PrimitiveSerialDescriptor("DeviceCount", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: DeviceCount) {
        when (value) {
            DeviceCount.All -> encoder.encodeString("all")
            is DeviceCount.Exactly -> encoder.encodeInt(value.value)
        }
    }
}
