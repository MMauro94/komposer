package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable(with = NetworkMode.Serializer::class)
sealed interface NetworkMode {

    data object None : NetworkMode

    data object Host : NetworkMode

    data class Service(val service: String) : NetworkMode {
        constructor(service: ComposeService) : this(service.key)
    }

    data class Container(val container: String) : NetworkMode

    object Serializer : KSerializerUnsupportedDeserialization<NetworkMode> {
        override val descriptor = PrimitiveSerialDescriptor("NetworkMode", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: NetworkMode) {
            val encoded = when (value) {
                None -> "none"
                Host -> "host"
                is Service -> "service:${value.service}"
                is Container -> "container:${value.container}"
            }
            encoder.encodeString(encoded)
        }
    }
}
