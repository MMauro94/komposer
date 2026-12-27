package dev.mmauro.komposer.model.job

import at.asitplus.cidre.IpAddress
import com.faendir.kotlin.autodsl.AutoDsl
import com.faendir.kotlin.autodsl.AutoDslSingular
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.DockerComposeBuilder
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.model.workload.BlkioConfig
import dev.mmauro.komposer.model.workload.Build
import dev.mmauro.komposer.model.workload.Capability
import dev.mmauro.komposer.model.workload.CgroupMode
import dev.mmauro.komposer.model.workload.CredentialSpec
import dev.mmauro.komposer.model.workload.DependsOn
import dev.mmauro.komposer.model.workload.Device
import dev.mmauro.komposer.model.workload.EnvFile
import dev.mmauro.komposer.model.workload.Extends
import dev.mmauro.komposer.model.workload.FileMode
import dev.mmauro.komposer.model.workload.Gpus
import dev.mmauro.komposer.model.workload.HealthCheck
import dev.mmauro.komposer.model.workload.HostAddress
import dev.mmauro.komposer.model.workload.HostAddressesKeyValueListSerializer
import dev.mmauro.komposer.model.workload.ImageReference
import dev.mmauro.komposer.model.workload.IpcMode
import dev.mmauro.komposer.model.workload.Isolation
import dev.mmauro.komposer.model.workload.Logging
import dev.mmauro.komposer.model.workload.Mount
import dev.mmauro.komposer.model.workload.NetworkAttachment
import dev.mmauro.komposer.model.workload.NetworkMode
import dev.mmauro.komposer.model.workload.Percent
import dev.mmauro.komposer.model.workload.PidMode
import dev.mmauro.komposer.model.workload.PortBinding
import dev.mmauro.komposer.model.workload.PortExposure
import dev.mmauro.komposer.model.workload.PullPolicy
import dev.mmauro.komposer.model.workload.ServiceConfig
import dev.mmauro.komposer.model.workload.ServiceModel
import dev.mmauro.komposer.model.workload.ServiceSecret
import dev.mmauro.komposer.model.workload.Signal
import dev.mmauro.komposer.model.workload.Tmpfs
import dev.mmauro.komposer.model.workload.Ulimits
import dev.mmauro.komposer.model.workload.User
import dev.mmauro.komposer.model.workload.UsernsMode
import dev.mmauro.komposer.model.workload.UtsMode
import dev.mmauro.komposer.model.workload.VolumesFrom
import dev.mmauro.komposer.model.workload.Workload
import dev.mmauro.komposer.model.workload.requireValidWorkload
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.DurationSerializer
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.MicrosecondsSerializer
import dev.mmauro.komposer.serializers.NullableStringKeyValueListSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable
import me.saket.bytesize.ByteSize
import java.nio.file.Path
import kotlin.time.Duration

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Job(
    override val key: String,
    val triggers: Triggers,
    @Serializable(with = StringKeyValueListSerializer::class)
    override val annotations: Map<String, String>? = null,
    override val blkioConfig: BlkioConfig? = null,
    override val capAdd: Set<Capability>? = null,
    override val capDrop: Set<Capability>? = null,
    override val cgroup: CgroupMode? = null,
    override val cgroupParent: String? = null,
    override val command: List<String>? = null,
    override val configs: List<ServiceConfig>? = null,
    override val cpuCount: Long? = null,
    override val cpuPercent: Percent? = null,
    @Serializable(with = MicrosecondsSerializer::class)
    override val cpuPeriod: Duration? = null,
    @Serializable(with = MicrosecondsSerializer::class)
    override val cpuQuota: Duration? = null,
    @Serializable(with = MicrosecondsSerializer::class)
    override val cpuRtPeriod: Duration? = null,
    @Serializable(with = MicrosecondsSerializer::class)
    override val cpuRtRuntime: Duration? = null,
    override val cpus: Double? = null,
    override val cpuset: String? = null,
    override val cpuShares: Long? = null,
    override val credentialSpec: CredentialSpec? = null,
    override val deviceCgroupRules: Set<String>? = null,
    override val devices: List<Device>? = null,
    override val dns: Set<
        @Serializable(with = IpAddressSerializer::class)
        IpAddress<*, *>,
        >? = null,
    override val dnsOpt: Set<String>? = null,
    override val dnsSearch: Set<String>? = null,
    override val domainname: String? = null,
    override val entrypoint: List<String>? = null,
    override val envFile: List<EnvFile>? = null,
    @Serializable(with = NullableStringKeyValueListSerializer::class)
    override val environment: Map<String, String?>? = null,
    @Serializable(with = HostAddressesKeyValueListSerializer::class)
    override val extraHosts: Map<String, Set<HostAddress>>? = null,
    override val gpus: Gpus? = null,
    override val groupAdd: Set<String>? = null,
    override val hostname: String? = null,
    override val image: ImageReference? = null,
    override val init: Boolean? = null,
    override val ipc: IpcMode? = null,
    override val isolation: Isolation? = null,
    override val labelFile: List<
        @Serializable(with = PathSerializer::class)
        Path,
        >? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    override val labels: Map<String, String>? = null,
    override val logging: Logging? = null,
    override val macAddress: String? = null,
    @Serializable(with = ByteSizeSerializer::class)
    override val memLimit: ByteSize? = null,
    @Serializable(with = ByteSizeSerializer::class)
    override val memReservation: ByteSize? = null,
    @Serializable(with = ByteSizeSerializer::class)
    override val memswapLimit: ByteSize? = null,
    override val memSwappiness: Percent? = null,
    override val models: Map<String, ServiceModel>? = null,
    override val networkMode: NetworkMode? = null,
    @Serializable(with = NetworkAttachment.ListKeyedSerializer::class)
    override val networks: List<NetworkAttachment>? = null,
    override val oomKillDisable: Boolean? = null,
    override val oomScoreAdj: Int? = null,
    override val pid: PidMode? = null,
    override val pidsLimit: Long? = null,
    override val platform: String? = null,
    override val privileged: Boolean? = null,
    override val pullPolicy: PullPolicy? = null,
    @Serializable(with = DurationSerializer::class)
    override val pullRefreshAfter: Duration? = null,
    override val readOnly: Boolean? = null,
    override val runtime: String? = null,
    override val secrets: List<ServiceSecret>? = null,
    override val securityOpt: Set<String>? = null,
    @Serializable(with = ByteSizeSerializer::class)
    override val shmSize: ByteSize? = null,
    @Serializable(with = DurationSerializer::class)
    override val stopGracePeriod: Duration? = null,
    override val stopSignal: Signal? = null,
    override val storageOpt: Map<String, String>? = null,
    override val sysctls: Map<String, String>? = null,
    @AutoDslSingular("tmpfs")
    override val tmpfs: Set<Tmpfs>? = null,
    override val ulimits: Ulimits? = null,
    override val umask: FileMode? = null,
    override val useApiSocket: Boolean? = null,
    override val user: User? = null,
    override val usernsMode: UsernsMode? = null,
    override val uts: UtsMode? = null,
    override val volumes: List<Mount>? = null,
    @AutoDslSingular("volumesFrom")
    override val volumesFrom: Set<VolumesFrom>? = null,
    @Serializable(with = PathSerializer::class)
    override val workingDir: Path? = null,
    override val build: Build? = null,
    override val dependsOn: Map<String, DependsOn>? = null,
    override val expose: List<PortExposure>? = null,
    override val extends: Extends? = null,
    override val healthcheck: HealthCheck? = null,
    override val ports: List<PortBinding>? = null,
    override val profiles: Set<String>? = null,
    override val stdinOpen: Boolean? = null,
    override val tty: Boolean? = null,
) : Keyed, Workload {

    init {
        requireValidWorkload()
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Job>(serializer())
}

public fun DockerComposeBuilder.job(key: String, initializer: JobBuilder.() -> Unit): Job {
    return job {
        this.key = key
        initializer()
    }
}
