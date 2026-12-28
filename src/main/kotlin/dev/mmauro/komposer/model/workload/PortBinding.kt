package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.PortRangeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.jvm.internal.DefaultConstructorMarker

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

    /**
     * The constructor that [PortBindingBuilder.build] looks up, which Kotlin doesn't generate since [containerPort] is a
     * non-null value class (https://github.com/F43nd1r/autodsl/issues/163).
     *
     * The [defaults] bit mask is ignored, since every default is `null` and the builder already passes `null` for them.
     */
    @Deprecated("Only for AutoDsl", level = DeprecationLevel.HIDDEN)
    @OptIn(ExperimentalStdlibApi::class)
    @JvmExposeBoxed
    public constructor(
        hostIp: IpAddress<*, *>?,
        hostPort: PortRange?,
        containerPort: Port?,
        protocol: NetworkProtocol?,
        appProtocol: String?,
        mode: Mode?,
        name: String?,
        defaults: Int,
        marker: DefaultConstructorMarker?,
    ) : this(
        hostIp = hostIp,
        hostPort = hostPort,
        containerPort = checkNotNull(containerPort) { "containerPort must be assigned." },
        protocol = protocol,
        appProtocol = appProtocol,
        mode = mode,
        name = name,
    )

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
