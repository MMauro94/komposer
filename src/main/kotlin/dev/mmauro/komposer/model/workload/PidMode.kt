package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = PidModeSerializer::class)
public sealed interface PidMode {

    public data object Host : PidMode

    public data class Container(val container: String) : PidMode
}

internal object PidModeSerializer : KSerializerUnsupportedDeserialization<PidMode> {
    override val descriptor = PrimitiveSerialDescriptor("PidMode", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: PidMode) {
        val encoded = when (value) {
            PidMode.Host -> "host"
            is PidMode.Container -> "container:${value.container}"
        }
        encoder.encodeString(encoded)
    }
}
