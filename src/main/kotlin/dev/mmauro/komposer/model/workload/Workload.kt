package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import me.saket.bytesize.ByteSize
import java.nio.file.Path
import kotlin.time.Duration

/**
 * Properties shared by services and jobs (`container_spec` and `workload_spec` in the compose spec).
 */
public interface Workload {
    public val annotations: Map<String, String>?
    public val blkioConfig: BlkioConfig?
    public val build: Build?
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
    public val dependsOn: Map<String, DependsOn>?
    public val deviceCgroupRules: Set<String>?
    public val devices: List<Device>?
    public val dns: Set<IpAddress<*, *>>?
    public val dnsOpt: Set<String>?
    public val dnsSearch: Set<String>?
    public val domainname: String?
    public val entrypoint: List<String>?
    public val envFile: List<EnvFile>?
    public val environment: Map<String, String?>?
    public val expose: List<PortExposure>?
    public val extends: Extends?
    public val extraHosts: Map<String, Set<HostAddress>>?
    public val gpus: Gpus?
    public val groupAdd: Set<String>?
    public val healthcheck: HealthCheck?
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
    public val ports: List<PortBinding>?
    public val privileged: Boolean?
    public val profiles: Set<String>?
    public val pullPolicy: PullPolicy?
    public val pullRefreshAfter: Duration?
    public val readOnly: Boolean?
    public val runtime: String?
    public val secrets: List<ServiceSecret>?
    public val securityOpt: Set<String>?
    public val shmSize: ByteSize?
    public val stdinOpen: Boolean?
    public val stopGracePeriod: Duration?
    public val stopSignal: Signal?
    public val storageOpt: Map<String, String>?
    public val sysctls: Map<String, String>?
    public val tmpfs: Set<Tmpfs>?
    public val tty: Boolean?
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
