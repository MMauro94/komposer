package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Logging(
    val driver: LoggingDriver? = null,
    val options: Map<String, String>? = null,
)

@Serializable(with = LoggingDriverSerializer::class)
public sealed interface LoggingDriver {

    public data object JsonFile : LoggingDriver {
        override fun toString(): String = "json-file"
    }

    public data object Local : LoggingDriver {
        override fun toString(): String = "local"
    }

    public data object None : LoggingDriver {
        override fun toString(): String = "none"
    }

    public data object Syslog : LoggingDriver {
        override fun toString(): String = "syslog"
    }

    public data object Journald : LoggingDriver {
        override fun toString(): String = "journald"
    }

    public data object Gelf : LoggingDriver {
        override fun toString(): String = "gelf"
    }

    public data object Fluentd : LoggingDriver {
        override fun toString(): String = "fluentd"
    }

    public data object Awslogs : LoggingDriver {
        override fun toString(): String = "awslogs"
    }

    public data object Splunk : LoggingDriver {
        override fun toString(): String = "splunk"
    }

    public data object Etwlogs : LoggingDriver {
        override fun toString(): String = "etwlogs"
    }

    public data object Gcplogs : LoggingDriver {
        override fun toString(): String = "gcplogs"
    }

    public data class Plugin(val name: String) : LoggingDriver {
        override fun toString(): String = name
    }
}

internal object LoggingDriverSerializer : KSerializerUnsupportedDeserialization<LoggingDriver> {
    override val descriptor = PrimitiveSerialDescriptor("LoggingDriver", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LoggingDriver) {
        encoder.encodeString(value.toString())
    }
}
