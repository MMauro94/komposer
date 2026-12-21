package dev.mmauro.komposer.model.network

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = IpamDriverSerializer::class)
public sealed interface IpamDriver {

    public data object Default : IpamDriver {
        override fun toString(): String = "default"
    }

    public data class Plugin(val name: String) : IpamDriver {
        override fun toString(): String = name
    }
}

internal object IpamDriverSerializer : KSerializerUnsupportedDeserialization<IpamDriver> {
    override val descriptor = PrimitiveSerialDescriptor("IpamDriver", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpamDriver) {
        encoder.encodeString(value.toString())
    }
}
