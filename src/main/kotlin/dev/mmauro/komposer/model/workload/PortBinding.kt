package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = PortBinding.Serializer::class)
@AutoDsl(KomposerDsl::class)
public data class PortBinding(
    val hostIp: IpAddress<*, *>? = null,
    val hostPort: PortRange? = null,
    val containerPort: PortRange,
    val protocol: NetworkProtocol? = null,
) {
    init {
        require(hostPort == null || hostPort.size == containerPort.size || containerPort.size == 1u) {
            "host and container port ranges must have the same size, or the container port must be a single port"
        }
    }

    internal object Serializer : KSerializerUnsupportedDeserialization<PortBinding> {
        override val descriptor = PrimitiveSerialDescriptor("PortBinding", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: PortBinding) {
            val encoded = buildString {
                if (value.hostIp != null || value.hostPort != null) {
                    when (value.hostIp) {
                        is IpAddress.V6 -> append("[${value.hostIp}]:")
                        is IpAddress.V4 -> append("${value.hostIp}:")
                        else -> Unit
                    }
                    value.hostPort?.let { append(it.toString()) }
                    append(':')
                }
                append(value.containerPort.toString())
                if (value.protocol != null) {
                    append('/')
                    append(value.protocol.name.lowercase())
                }
            }
            encoder.encodeString(encoded)
        }
    }
}

public fun ServiceBuilder.port(
    hostPort: UShort,
    containerPort: UShort,
    initializer: PortBindingBuilder.() -> Unit = {},
): PortBinding {
    return port {
        this.hostPort = PortRange(Port(hostPort))
        this.containerPort = PortRange(Port(containerPort))
        initializer()
    }
}
