package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.PortRangeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class PortBinding(
    @Serializable(with = IpAddressSerializer::class)
    val hostIp: IpAddress<*, *>? = null,
    @SerialName("published")
    @Serializable(with = PortRangeSerializer::class)
    val hostPort: PortRange? = null,
    @SerialName("target")
    val containerPort: Port,
    val protocol: NetworkProtocol? = null,
    val appProtocol: String? = null,
    val mode: Mode? = null,
    val name: String? = null,
) {

    @Serializable
    public enum class Mode {
        @SerialName("host")
        HOST,

        @SerialName("ingress")
        INGRESS,
    }
}

public fun ServiceBuilder.port(
    hostPort: UShort,
    containerPort: UShort,
    initializer: PortBindingBuilder.() -> Unit = {},
): PortBinding {
    return port {
        this.hostPort = PortRange(Port(hostPort))
        this.containerPort = Port(containerPort)
        initializer()
    }
}
