package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.IpV4AddressSerializer
import dev.mmauro.komposer.serializers.IpV6AddressSerializer
import kotlinx.serialization.Serializable

/**
 * Attaches a workload to the top-level network with the given [key].
 */
@Serializable
@AutoDsl(KomposerDsl::class)
public data class NetworkAttachment(
    override val key: String,
    val aliases: List<String>? = null,
    val driverOpts: Map<String, String>? = null,
    val gwPriority: Int? = null,
    val interfaceName: String? = null,
    @Serializable(with = IpV4AddressSerializer::class)
    val ipv4Address: IpAddress.V4? = null,
    @Serializable(with = IpV6AddressSerializer::class)
    val ipv6Address: IpAddress.V6? = null,
    val linkLocalIps: List<
        @Serializable(with = IpAddressSerializer::class)
        IpAddress<*, *>,
        >? = null,
    val macAddress: String? = null,
    val priority: Int? = null,
    val useServiceNameAlias: Boolean? = null,
) : Keyed {

    internal object ListKeyedSerializer : KeyedListSerializer<NetworkAttachment>(serializer())
}

public fun ContainerSpec.hasNetwork(key: String): Boolean = networks.orEmpty().any { it.key == key }
