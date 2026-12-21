package dev.mmauro.komposer.model.network

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = NetworkDriver.Serializer::class)
sealed interface NetworkDriver {

    data object Bridge : NetworkDriver {
        override fun toString() = "bridge"
    }

    data object Host : NetworkDriver {
        override fun toString() = "host"
    }

    data object None : NetworkDriver {
        override fun toString() = "none"
    }

    data object Overlay : NetworkDriver {
        override fun toString() = "overlay"
    }

    data object Macvlan : NetworkDriver {
        override fun toString() = "macvlan"
    }

    data object Ipvlan : NetworkDriver {
        override fun toString() = "ipvlan"
    }

    data class Plugin(val name: String) : NetworkDriver {
        override fun toString() = name
    }

    object Serializer : KSerializerUnsupportedDeserialization<NetworkDriver> {
        override val descriptor = PrimitiveSerialDescriptor("NetworkDriver", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: NetworkDriver) {
            encoder.encodeString(value.toString())
        }
    }
}
