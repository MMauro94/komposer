package dev.mmauro.komposer.model.volume

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = VolumeDriver.Serializer::class)
sealed interface VolumeDriver {

    data object Local : VolumeDriver {
        override fun toString() = "local"
    }

    data class Plugin(val name: String) : VolumeDriver {
        override fun toString() = name
    }

    object Serializer : KSerializerUnsupportedDeserialization<VolumeDriver> {
        override val descriptor = PrimitiveSerialDescriptor("VolumeDriver", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: VolumeDriver) {
            encoder.encodeString(value.toString())
        }
    }
}
