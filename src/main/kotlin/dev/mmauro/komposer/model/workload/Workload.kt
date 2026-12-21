package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import me.saket.bytesize.ByteSize
import java.nio.file.Path
import kotlin.time.Duration

/**
 * Properties shared by services and jobs (`container_spec` and `workload_spec` in the compose spec).
 */
interface Workload {
    val build: Build?
    val image: ImageReference?
    val dependsOn: Map<String, DependsOn>?
    val envFile: List<EnvFile>?
    val environment: Map<String, String>?
    val ports: List<PortBinding>?
    val expose: List<PortExposure>?
    val volumes: List<Mount>?
    val networkMode: NetworkMode?
    val networks: List<NetworkAttachment>?
    val devices: List<Device>?
    val ulimits: Ulimits?
    val pid: PidMode?
    val capAdd: Set<Capability>?
    val capDrop: Set<Capability>?
    val healthcheck: HealthCheck?
    val hostname: String?
    val command: List<String>?
    val privileged: Boolean?
    val shmSize: ByteSize?
    val user: User?
    val labels: Map<String, String>?
    val entrypoint: List<String>?
    val workingDir: Path?
    val init: Boolean?
    val readOnly: Boolean?
    val stdinOpen: Boolean?
    val tty: Boolean?
    val stopSignal: Signal?
    val stopGracePeriod: Duration?
    val umask: FileMode?
    val dns: Set<IpAddress<*, *>>?
    val dnsOpt: Set<String>?
    val dnsSearch: Set<String>?
    val domainname: String?
    val extraHosts: Map<String, Set<HostAddress>>?
    val macAddress: String?
}
