package dev.mmauro.komposer.serializers

import at.asitplus.cidre.IpAddress
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

internal object IpAddressSerializer : KSerializer<IpAddress<*, *>> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("IpAddress", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpAddress<*, *>) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): IpAddress<*, *> {
        return IpAddress(decoder.decodeString())
    }
}

internal object IpV4AddressSerializer : KSerializer<IpAddress.V4> {
    override val descriptor = PrimitiveSerialDescriptor("IpV4Address", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpAddress.V4) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): IpAddress.V4 {
        return IpAddress.V4(decoder.decodeString())
    }
}

internal object IpV6AddressSerializer : KSerializer<IpAddress.V6> {
    override val descriptor = PrimitiveSerialDescriptor("IpV6Address", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpAddress.V6) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): IpAddress.V6 {
        return IpAddress.V6(decoder.decodeString())
    }
}
