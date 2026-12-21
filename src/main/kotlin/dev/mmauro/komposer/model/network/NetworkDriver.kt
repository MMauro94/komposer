package dev.mmauro.komposer.model.network

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = NetworkDriverSerializer::class)
public sealed interface NetworkDriver {

    public data object Bridge : NetworkDriver {
        override fun toString(): String = "bridge"
    }

    public data object Host : NetworkDriver {
        override fun toString(): String = "host"
    }

    public data object None : NetworkDriver {
        override fun toString(): String = "none"
    }

    public data object Overlay : NetworkDriver {
        override fun toString(): String = "overlay"
    }

    public data object Macvlan : NetworkDriver {
        override fun toString(): String = "macvlan"
    }

    public data object Ipvlan : NetworkDriver {
        override fun toString(): String = "ipvlan"
    }

    public data class Plugin(val name: String) : NetworkDriver {
        override fun toString(): String = name
    }
}

internal object NetworkDriverSerializer : KSerializerUnsupportedDeserialization<NetworkDriver> {
    override val descriptor = PrimitiveSerialDescriptor("NetworkDriver", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: NetworkDriver) {
        encoder.encodeString(value.toString())
    }
}
