package dev.mmauro.komposer.serializers

import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds

/** Writes a [Duration] as a whole number of microseconds. */
internal object MicrosecondsSerializer : KSerializerUnsupportedDeserialization<Duration> {
    override val descriptor = PrimitiveSerialDescriptor("Microseconds", PrimitiveKind.LONG)

    override fun serialize(encoder: Encoder, value: Duration) {
        val micros = value.inWholeMicroseconds
        require(micros.microseconds == value) { "duration must be whole microseconds" }
        encoder.encodeLong(micros)
    }
}
