package dev.mmauro.komposer.serializers

import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString

internal object PathSerializer : KSerializerUnsupportedDeserialization<Path> {
    override val descriptor = PrimitiveSerialDescriptor("Path", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Path) {
        return encoder.encodeString(value.invariantSeparatorsPathString)
    }
}
