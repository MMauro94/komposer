package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = SignalSerializer::class)
public sealed interface Signal {

    public enum class Standard : Signal {
        SIGHUP,
        SIGINT,
        SIGQUIT,
        SIGILL,
        SIGTRAP,
        SIGABRT,
        SIGBUS,
        SIGFPE,
        SIGKILL,
        SIGUSR1,
        SIGSEGV,
        SIGUSR2,
        SIGPIPE,
        SIGALRM,
        SIGTERM,
        SIGSTKFLT,
        SIGCHLD,
        SIGCONT,
        SIGSTOP,
        SIGTSTP,
        SIGTTIN,
        SIGTTOU,
        SIGURG,
        SIGXCPU,
        SIGXFSZ,
        SIGVTALRM,
        SIGPROF,
        SIGWINCH,
        SIGIO,
        SIGPWR,
        SIGSYS,
    }

    public data class RealTime(val offset: Int) : Signal {
        init {
            require(offset in 0..MAX_OFFSET) { "real-time signal offset must be in 0..$MAX_OFFSET" }
        }

        // Docker only knows SIGRTMIN+0..15 and SIGRTMAX-14..0 by name
        override fun toString(): String = when {
            offset == 0 -> "SIGRTMIN"
            offset <= MAX_RTMIN_OFFSET -> "SIGRTMIN+$offset"
            offset == MAX_OFFSET -> "SIGRTMAX"
            else -> "SIGRTMAX-${MAX_OFFSET - offset}"
        }

        public companion object {
            public const val MAX_OFFSET: Int = 30
            private const val MAX_RTMIN_OFFSET = 15
        }
    }
}

internal object SignalSerializer : KSerializerUnsupportedDeserialization<Signal> {
    override val descriptor = PrimitiveSerialDescriptor("Signal", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Signal) {
        encoder.encodeString(value.toString())
    }
}
