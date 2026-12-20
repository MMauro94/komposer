package dev.mmauro.komposer.model.workload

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
}
