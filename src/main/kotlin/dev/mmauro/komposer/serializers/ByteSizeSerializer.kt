package dev.mmauro.komposer.serializers

import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import me.saket.bytesize.ByteSize

/**
 * Unit suffixes of the compose byte value format, largest first. Compose treats them as binary units (`1gb` is 1 GiB).
 */
private val UNITS = listOf(
    "gb" to (1L shl 30),
    "mb" to (1L shl 20),
    "kb" to (1L shl 10),
)

/**
 * Serializes a [ByteSize] as a compose byte value: `"1gb"` when it is an exact number of GiB, MiB or KiB, otherwise
 * as its number of bytes. Always a string, since some fields (e.g. `deploy.resources.limits.memory`) reject numbers.
 */
internal object ByteSizeSerializer : KSerializerUnsupportedDeserialization<ByteSize> {
    override val descriptor = PrimitiveSerialDescriptor("ByteSize", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: ByteSize) {
        val bytes = value.inWholeBytes
        val unit = UNITS.firstOrNull { (_, multiplier) -> bytes != 0L && bytes % multiplier == 0L }
        if (unit == null) {
            encoder.encodeString(bytes.toString())
        } else {
            val (suffix, multiplier) = unit
            encoder.encodeString("${bytes / multiplier}$suffix")
        }
    }
}
