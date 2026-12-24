package dev.mmauro.komposer.serializers

import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import kotlin.time.Duration

private const val NANOS_IN_MICRO = 1_000
private const val MICROS_IN_MILLI = 1_000

internal object DurationSerializer : KSerializerUnsupportedDeserialization<Duration> {
    override val descriptor = PrimitiveSerialDescriptor("Duration", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Duration) {
        encoder.encodeString(value.toComposeString())
    }
}

/** Formats a duration as a compose duration, e.g. `1h30m` or `250ms`. */
internal fun Duration.toComposeString(): String {
    require(!isNegative()) { "duration must not be negative" }
    require(isFinite()) { "duration must be finite" }

    return if (this == Duration.ZERO) {
        "0s"
    } else {
        toComponents { hours, minutes, seconds, nanoseconds ->
            sequence {
                yield(hours to "h")
                yield(minutes to "m")
                yield(seconds to "s")
                val micros = nanoseconds / NANOS_IN_MICRO
                if (micros % MICROS_IN_MILLI == 0) {
                    yield(micros / MICROS_IN_MILLI to "ms")
                } else {
                    yield(micros to "us")
                }
            }
                .filter { [value, _] -> value.toLong() != 0L }
                .joinToString(separator = "") { [value, unit] -> "$value$unit" }
        }
    }
}
