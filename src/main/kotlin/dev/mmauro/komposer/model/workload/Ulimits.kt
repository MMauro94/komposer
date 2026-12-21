package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.encoding.encodeStructure
import me.saket.bytesize.ByteSize
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Resource limits for each process in the container (`setrlimit`). Values are passed to the kernel as-is.
 */
@Serializable
@AutoDsl(DockerComposeDsl::class)
public data class Ulimits(
    /** Address space. */
    @SerialName("as")
    @Serializable(with = ByteSizeLimitSerializer::class)
    val addressSpace: Limit<ByteSize>? = null,
    /** Core dump size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val core: Limit<ByteSize>? = null,
    /** CPU time, in whole seconds. */
    @Serializable(with = SecondsLimitSerializer::class)
    val cpu: Limit<Duration>? = null,
    /** Data segment size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val data: Limit<ByteSize>? = null,
    /** File size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val fsize: Limit<ByteSize>? = null,
    /** Number of file locks. */
    @Serializable(with = CountLimitSerializer::class)
    val locks: Limit<Long>? = null,
    /** Locked memory. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val memlock: Limit<ByteSize>? = null,
    /** POSIX message queue size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val msgqueue: Limit<ByteSize>? = null,
    /** Highest nice priority, as `20 - nice`. */
    @Serializable(with = CountLimitSerializer::class)
    val nice: Limit<Long>? = null,
    /** Number of open files. */
    @Serializable(with = CountLimitSerializer::class)
    val nofile: Limit<Long>? = null,
    /** Number of processes of the user. */
    @Serializable(with = CountLimitSerializer::class)
    val nproc: Limit<Long>? = null,
    /** Resident set size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val rss: Limit<ByteSize>? = null,
    /** Highest real-time priority. */
    @Serializable(with = CountLimitSerializer::class)
    val rtprio: Limit<Long>? = null,
    /** Real-time CPU time without blocking, in whole microseconds. */
    @Serializable(with = MicrosecondsLimitSerializer::class)
    val rttime: Limit<Duration>? = null,
    /** Number of pending signals. */
    @Serializable(with = CountLimitSerializer::class)
    val sigpending: Limit<Long>? = null,
    /** Stack size. */
    @Serializable(with = ByteSizeLimitSerializer::class)
    val stack: Limit<ByteSize>? = null,
) {

    /**
     * A `null` value means unlimited. If [soft] is unlimited, [hard] must be unlimited too.
     */
    public data class Limit<T : Comparable<T>>(val soft: T?, val hard: T?) {
        init {
            require(soft != null || hard == null) { "soft limit must not be unlimited when hard limit is set" }
            require(soft == null || hard == null || soft <= hard) { "soft limit must not exceed hard limit" }
        }
    }

    /** Writes a [Limit] as `{soft, hard}` in the unit given by [toLong], with `-1` for unlimited. */
    internal abstract class LimitSerializer<T : Comparable<T>>(
        serialName: String,
        private val toLong: (T) -> Long,
    ) : KSerializerUnsupportedDeserialization<Limit<T>> {

        override val descriptor = buildClassSerialDescriptor(serialName) {
            element<Long>("soft")
            element<Long>("hard")
        }

        override fun serialize(encoder: Encoder, value: Limit<T>) {
            encoder.encodeStructure(descriptor) {
                encodeLongElement(descriptor, 0, value.soft.toRaw())
                encodeLongElement(descriptor, 1, value.hard.toRaw())
            }
        }

        private fun T?.toRaw() = if (this == null) {
            UNLIMITED
        } else {
            toLong(this).also { require(it >= 0) { "limit must not be negative" } }
        }

        private companion object {
            const val UNLIMITED = -1L
        }
    }

    internal object ByteSizeLimitSerializer : LimitSerializer<ByteSize>("ByteSizeLimit", ByteSize::inWholeBytes)

    internal object CountLimitSerializer : LimitSerializer<Long>("CountLimit", { it })

    internal object SecondsLimitSerializer : LimitSerializer<Duration>("SecondsLimit", { duration ->
        duration.inWholeSeconds.also { require(it.seconds == duration) { "limit must be whole seconds" } }
    })

    internal object MicrosecondsLimitSerializer : LimitSerializer<Duration>("MicrosecondsLimit", { duration ->
        duration.inWholeMicroseconds.also { require(it.microseconds == duration) { "limit must be whole microseconds" } }
    })
}

@Suppress("UnusedReceiverParameter")
public fun <T : Comparable<T>> UlimitsBuilder.limit(value: T): Ulimits.Limit<T> = Ulimits.Limit(value, value)

@Suppress("UnusedReceiverParameter")
public fun <T : Comparable<T>> UlimitsBuilder.unlimited(): Ulimits.Limit<T> = Ulimits.Limit(null, null)
