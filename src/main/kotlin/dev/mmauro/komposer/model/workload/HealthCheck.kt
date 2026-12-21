package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.serializers.DurationSerializer
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encoding.Encoder
import kotlin.time.Duration

@Serializable
@AutoDsl(DockerComposeDsl::class)
public data class HealthCheck(
    val test: Test? = null,
    @Serializable(with = DurationSerializer::class)
    val interval: Duration? = null,
    @Serializable(with = DurationSerializer::class)
    val timeout: Duration? = null,
    val retries: Int? = null,
    @Serializable(with = DurationSerializer::class)
    val startPeriod: Duration? = null,
    @Serializable(with = DurationSerializer::class)
    val startInterval: Duration? = null,
) {

    /** The command that checks the container. Exit code 0 means healthy, 1 means unhealthy. */
    @Serializable(with = HealthCheckTestSerializer::class)
    public sealed interface Test {

        /** Disables the healthcheck set by the image. */
        public data object None : Test

        /** Runs [command] directly, without a shell. */
        public data class Cmd(val command: List<String>) : Test {
            public constructor(vararg command: String) : this(command.toList())

            init {
                require(command.isNotEmpty()) { "command must not be empty" }
            }
        }

        /** Runs [command] with the container's default shell. */
        public data class Shell(val command: String) : Test {
            init {
                require(command.isNotEmpty()) { "command must not be empty" }
            }
        }
    }
}

internal object HealthCheckTestSerializer : KSerializerUnsupportedDeserialization<HealthCheck.Test> {
    private val delegate = ListSerializer(String.serializer())
    override val descriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: HealthCheck.Test) {
        val encoded = when (value) {
            HealthCheck.Test.None -> listOf("NONE")
            is HealthCheck.Test.Cmd -> listOf("CMD") + value.command
            is HealthCheck.Test.Shell -> listOf("CMD-SHELL", value.command)
        }
        encoder.encodeSerializableValue(delegate, encoded)
    }
}
