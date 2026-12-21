package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable(with = NetworkModeSerializer::class)
public sealed interface NetworkMode {

    public data object None : NetworkMode

    public data object Host : NetworkMode

    public data class Service(val service: String) : NetworkMode {
        public constructor(service: ComposeService) : this(service.key)
    }

    public data class Container(val container: String) : NetworkMode
}

internal object NetworkModeSerializer : KSerializerUnsupportedDeserialization<NetworkMode> {
    override val descriptor = PrimitiveSerialDescriptor("NetworkMode", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: NetworkMode) {
        val encoded = when (value) {
            NetworkMode.None -> "none"
            NetworkMode.Host -> "host"
            is NetworkMode.Service -> "service:${value.service}"
            is NetworkMode.Container -> "container:${value.container}"
        }
        encoder.encodeString(encoded)
    }
}
