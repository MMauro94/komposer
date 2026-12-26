package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import me.saket.bytesize.ByteSize
import java.nio.file.Path
import kotlin.time.Duration

private const val MIN_OOM_SCORE_ADJ = -1000
private const val MAX_OOM_SCORE_ADJ = 1000

/**
 * Properties shared by services, jobs and pre_start hooks (`container_spec` in the compose spec).
 */
public interface ContainerSpec {
    public val annotations: Map<String, String>?
    public val blkioConfig: BlkioConfig?
    public val capAdd: Set<Capability>?
    public val capDrop: Set<Capability>?
    public val cgroup: CgroupMode?
    public val cgroupParent: String?
    public val command: List<String>?
    public val configs: List<ServiceConfig>?
    public val cpuCount: Long?
    public val cpuPercent: Percent?
    public val cpuPeriod: Duration?
    public val cpuQuota: Duration?
    public val cpuRtPeriod: Duration?
    public val cpuRtRuntime: Duration?
    public val cpus: Double?
    public val cpuset: String?
    public val cpuShares: Long?
    public val credentialSpec: CredentialSpec?
    public val deviceCgroupRules: Set<String>?
    public val devices: List<Device>?
    public val dns: Set<IpAddress<*, *>>?
    public val dnsOpt: Set<String>?
    public val dnsSearch: Set<String>?
    public val domainname: String?
    public val entrypoint: List<String>?
    public val envFile: List<EnvFile>?
    public val environment: Map<String, String?>?
    public val extraHosts: Map<String, Set<HostAddress>>?
    public val gpus: Gpus?
    public val groupAdd: Set<String>?
    public val hostname: String?
    public val image: ImageReference?
    public val init: Boolean?
    public val ipc: IpcMode?
    public val isolation: Isolation?
    public val labelFile: List<Path>?
    public val labels: Map<String, String>?
    public val logging: Logging?
    public val macAddress: String?
    public val memLimit: ByteSize?
    public val memReservation: ByteSize?
    public val memswapLimit: ByteSize?
    public val memSwappiness: Percent?
    public val models: Map<String, ServiceModel>?
    public val networkMode: NetworkMode?
    public val networks: List<NetworkAttachment>?
    public val oomKillDisable: Boolean?
    public val oomScoreAdj: Int?
    public val pid: PidMode?
    public val pidsLimit: Long?
    public val platform: String?
    public val privileged: Boolean?
    public val pullPolicy: PullPolicy?
    public val pullRefreshAfter: Duration?
    public val readOnly: Boolean?
    public val runtime: String?
    public val secrets: List<ServiceSecret>?
    public val securityOpt: Set<String>?
    public val shmSize: ByteSize?
    public val stopGracePeriod: Duration?
    public val stopSignal: Signal?
    public val storageOpt: Map<String, String>?
    public val sysctls: Map<String, String>?
    public val tmpfs: Set<Tmpfs>?
    public val ulimits: Ulimits?
    public val umask: FileMode?
    public val useApiSocket: Boolean?
    public val user: User?
    public val usernsMode: UsernsMode?
    public val uts: UtsMode?
    public val volumes: List<Mount>?
    public val volumesFrom: Set<VolumesFrom>?
    public val workingDir: Path?
}

internal fun ContainerSpec.requireValidContainerSpec() {
    require(networkMode == null || networks.isNullOrEmpty()) { "network_mode and networks must not be both set" }
    val targets = volumes.orEmpty().map { it.target } + tmpfs.orEmpty().map { it.path }
    require(targets.size == targets.toSet().size) { "mount targets must be unique" }
    val volumesFrom = volumesFrom.orEmpty()
    require(volumesFrom.distinctBy { it.source }.size == volumesFrom.size) { "volumes_from sources must be unique" }
    val oomScoreAdj = oomScoreAdj
    require(oomScoreAdj == null || oomScoreAdj in MIN_OOM_SCORE_ADJ..MAX_OOM_SCORE_ADJ) {
        "oom_score_adj must be in $MIN_OOM_SCORE_ADJ..$MAX_OOM_SCORE_ADJ"
    }
}
