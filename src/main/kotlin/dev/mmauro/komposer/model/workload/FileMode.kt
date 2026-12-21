package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

/**
 * Unix permission bits, e.g. `FileMode("1777")`.
 */
@Serializable(with = FileMode.Serializer::class)
@JvmInline
public value class FileMode(public val value: UShort) {

    public constructor(octal: String) : this(octal.toUShort(radix = 8))

    init {
        require(value <= MAX_VALUE) { "file mode must be at most 7777 (octal)" }
    }

    override fun toString(): String = value.toString(radix = 8).padStart(length = 4, padChar = '0')

    public companion object {
        /** `0o7777` */
        public const val MAX_VALUE: UShort = 0xFFFu
    }

    internal object Serializer : KSerializerUnsupportedDeserialization<FileMode> {
        override val descriptor = PrimitiveSerialDescriptor("FileMode", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: FileMode) {
            // compose reads string modes as octal
            encoder.encodeString(value.toString())
        }
    }
}
