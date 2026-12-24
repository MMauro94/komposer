package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.DurationSerializer
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import me.saket.bytesize.ByteSize
import kotlin.time.Duration

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Deploy(
    val endpointMode: EndpointMode? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
    val mode: Mode? = null,
    val placement: Placement? = null,
    val replicas: Int? = null,
    val resources: Resources? = null,
    val restartPolicy: RestartPolicy? = null,
    val rollbackConfig: UpdateConfig? = null,
    val updateConfig: UpdateConfig? = null,
) {
    init {
        require(replicas == null || replicas >= 0) { "replicas must not be negative" }
        require(replicas == null || mode == null || mode == Mode.REPLICATED || mode == Mode.REPLICATED_JOB) {
            "replicas needs a replicated mode"
        }
        require(rollbackConfig?.failureAction != UpdateConfig.FailureAction.ROLLBACK) {
            "rollback_config can't use failure_action rollback"
        }
    }

    @Serializable
    public enum class Mode {
        @SerialName("replicated")
        REPLICATED,

        @SerialName("global")
        GLOBAL,

        @SerialName("replicated-job")
        REPLICATED_JOB,

        @SerialName("global-job")
        GLOBAL_JOB,
    }

    @Serializable
    public enum class EndpointMode {
        @SerialName("vip")
        VIP,

        @SerialName("dnsrr")
        DNSRR,
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class Placement(
        val constraints: List<String>? = null,
        val maxReplicasPerNode: Int? = null,
        val preferences: List<Preference>? = null,
    ) {
        init {
            require(maxReplicasPerNode == null || maxReplicasPerNode >= 0) { "max_replicas_per_node must not be negative" }
        }

        @Serializable
        @AutoDsl(KomposerDsl::class)
        public data class Preference(val spread: String)
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class Resources(
        val limits: Limits? = null,
        val reservations: Reservations? = null,
    ) {
        init {
            val limit = limits?.memory
            val reservation = reservations?.memory
            require(limit == null || reservation == null || reservation <= limit) {
                "memory reservation must not exceed the limit"
            }
        }

        @Serializable
        @AutoDsl(KomposerDsl::class)
        public data class Limits(
            val cpus: Double? = null,
            @Serializable(with = ByteSizeSerializer::class)
            val memory: ByteSize? = null,
            val pids: Long? = null,
        )

        @Serializable
        @AutoDsl(KomposerDsl::class)
        public data class Reservations(
            val cpus: Double? = null,
            val devices: List<DeviceReservation>? = null,
            val genericResources: List<GenericResource>? = null,
            @Serializable(with = ByteSizeSerializer::class)
            val memory: ByteSize? = null,
        )

        @Serializable
        @AutoDsl(KomposerDsl::class)
        public data class DeviceReservation(
            val capabilities: Set<String>,
            val count: Count? = null,
            val deviceIds: Set<String>? = null,
            val driver: String? = null,
            val options: Map<String, String>? = null,
        ) {
            init {
                require(capabilities.isNotEmpty()) { "capabilities must not be empty" }
                require(count == null || deviceIds == null) { "count and device_ids must not be both set" }
            }

            @Serializable(with = CountSerializer::class)
            public sealed interface Count {
                public data object All : Count

                public data class Exactly(val value: Int) : Count {
                    init {
                        require(value >= 0) { "count must not be negative" }
                    }
                }
            }

            internal object CountSerializer : KSerializerUnsupportedDeserialization<Count> {
                override val descriptor = PrimitiveSerialDescriptor("DeviceCount", PrimitiveKind.STRING)

                override fun serialize(encoder: Encoder, value: Count) {
                    when (value) {
                        Count.All -> encoder.encodeString("all")
                        is Count.Exactly -> encoder.encodeInt(value.value)
                    }
                }
            }
        }

        @Serializable
        @AutoDsl(KomposerDsl::class)
        public data class GenericResource(val discreteResourceSpec: DiscreteResourceSpec) {

            @Serializable
            @AutoDsl(KomposerDsl::class)
            public data class DiscreteResourceSpec(
                val kind: String,
                val value: Long,
            )
        }
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class RestartPolicy(
        val condition: Condition? = null,
        @Serializable(with = DurationSerializer::class)
        val delay: Duration? = null,
        val maxAttempts: Int? = null,
        @Serializable(with = DurationSerializer::class)
        val window: Duration? = null,
    ) {
        init {
            require(maxAttempts == null || maxAttempts >= 0) { "max_attempts must not be negative" }
        }

        @Serializable
        public enum class Condition {
            @SerialName("none")
            NONE,

            @SerialName("on-failure")
            ON_FAILURE,

            @SerialName("any")
            ANY,
        }
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class UpdateConfig(
        @Serializable(with = DurationSerializer::class)
        val delay: Duration? = null,
        val failureAction: FailureAction? = null,
        val maxFailureRatio: Double? = null,
        @Serializable(with = DurationSerializer::class)
        val monitor: Duration? = null,
        val order: Order? = null,
        val parallelism: Int? = null,
    ) {
        init {
            require(maxFailureRatio == null || maxFailureRatio in 0.0..1.0) { "max_failure_ratio must be in 0..1" }
            require(parallelism == null || parallelism >= 0) { "parallelism must not be negative" }
        }

        @Serializable
        public enum class FailureAction {
            @SerialName("continue")
            CONTINUE,

            @SerialName("rollback")
            ROLLBACK,

            @SerialName("pause")
            PAUSE,
        }

        @Serializable
        public enum class Order {
            @SerialName("start-first")
            START_FIRST,

            @SerialName("stop-first")
            STOP_FIRST,
        }
    }
}
