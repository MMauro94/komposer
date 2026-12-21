package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = PortExposure.Serializer::class)
@AutoDsl(DockerComposeDsl::class)
public data class PortExposure(
    val port: PortRange,
    val protocol: NetworkProtocol? = null,
) {

    internal object Serializer : KSerializerUnsupportedDeserialization<PortExposure> {
        override val descriptor = PrimitiveSerialDescriptor("PortExposure", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: PortExposure) {
            val encoded = buildString {
                append(value.port.toString())
                if (value.protocol != null) {
                    append('/')
                    append(value.protocol.name.lowercase())
                }
            }
            encoder.encodeString(encoded)
        }
    }
}

public fun ServiceBuilder.expose(port: UShort, protocol: NetworkProtocol? = null): PortExposure {
    return expose {
        this.port = PortRange(Port(port))
        this.protocol = protocol
    }
}
