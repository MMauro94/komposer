package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = PortBinding.Serializer::class)
@AutoDsl(DockerComposeDsl::class)
public data class PortBinding(
    val hostIp: IpAddress<*, *>? = null,
    val hostPort: PortRange? = null,
    val containerPort: PortRange,
    val protocol: NetworkProtocol? = null,
) {
    init {
        require(hostIp == null || hostPort != null) { "host IP requires a host port" }
        require(hostPort == null || hostPort.size == containerPort.size || containerPort.size == 1u) {
            "host and container port ranges must have the same size, or the container port must be a single port"
        }
    }

    internal object Serializer : KSerializerUnsupportedDeserialization<PortBinding> {
        override val descriptor = PrimitiveSerialDescriptor("PortBinding", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: PortBinding) {
            val encoded = buildString {
                if (value.hostPort != null) {
                    when (value.hostIp) {
                        is IpAddress.V6 -> append("[${value.hostIp}]:")
                        is IpAddress.V4 -> append("${value.hostIp}:")
                        else -> Unit
                    }
                    append(value.hostPort.toString())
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
