package dev.mmauro.komposer.model.workload

/**
 * Properties shared by services and jobs (`workload_spec` in the compose spec).
 */
public interface Workload : ContainerSpec {
    public val build: Build?
    public val dependsOn: Map<String, DependsOn>?
    public val expose: List<PortExposure>?
    public val extends: Extends?
    public val healthcheck: HealthCheck?
    public val ports: List<PortBinding>?
    public val profiles: Set<String>?
    public val stdinOpen: Boolean?
    public val tty: Boolean?
}

internal fun Workload.requireValidWorkload() {
    requireValidContainerSpec()
    val platforms = build?.platforms
    require(platform == null || platforms == null || platform in platforms) { "build.platforms must include platform" }
}
