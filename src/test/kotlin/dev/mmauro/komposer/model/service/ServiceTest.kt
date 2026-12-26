package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.network.ipAddress
import dev.mmauro.komposer.model.orNull
import dev.mmauro.komposer.model.workload.BUILD_PLATFORMS
import dev.mmauro.komposer.model.workload.Capability
import dev.mmauro.komposer.model.workload.CgroupMode
import dev.mmauro.komposer.model.workload.Isolation
import dev.mmauro.komposer.model.workload.UsernsMode
import dev.mmauro.komposer.model.workload.UtsMode
import dev.mmauro.komposer.model.workload.blkioConfig
import dev.mmauro.komposer.model.workload.build
import dev.mmauro.komposer.model.workload.credentialSpec
import dev.mmauro.komposer.model.workload.dependsOnMap
import dev.mmauro.komposer.model.workload.device
import dev.mmauro.komposer.model.workload.externalLinks
import dev.mmauro.komposer.model.workload.extraHosts
import dev.mmauro.komposer.model.workload.fileMode
import dev.mmauro.komposer.model.workload.gpus
import dev.mmauro.komposer.model.workload.healthCheck
import dev.mmauro.komposer.model.workload.imageReference
import dev.mmauro.komposer.model.workload.ipcMode
import dev.mmauro.komposer.model.workload.links
import dev.mmauro.komposer.model.workload.logging
import dev.mmauro.komposer.model.workload.mounts
import dev.mmauro.komposer.model.workload.networkAttachments
import dev.mmauro.komposer.model.workload.networkMode
import dev.mmauro.komposer.model.workload.percent
import dev.mmauro.komposer.model.workload.pidMode
import dev.mmauro.komposer.model.workload.portBinding
import dev.mmauro.komposer.model.workload.portExposure
import dev.mmauro.komposer.model.workload.pullPolicy
import dev.mmauro.komposer.model.workload.serviceConfigs
import dev.mmauro.komposer.model.workload.serviceModels
import dev.mmauro.komposer.model.workload.serviceSecrets
import dev.mmauro.komposer.model.workload.signal
import dev.mmauro.komposer.model.workload.tmpfs
import dev.mmauro.komposer.model.workload.ulimits
import dev.mmauro.komposer.model.workload.user
import dev.mmauro.komposer.model.workload.volumesFrom
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set
import me.saket.bytesize.binaryBytes
import kotlin.io.path.Path
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

private const val MAX_SHM_SIZE = 1L shl 30
private const val MAX_MEMORY = 1L shl 34
private const val MAX_STOP_GRACE_PERIOD_MILLIS = 10L * 60 * 1000

context(context: ComposeArbsContext)
fun Arb.Companion.services() = arbitrary {
    context.serviceKeys.map { key -> service(key).bind() }
}

/** Built in parts, since a single `arbitrary` block with every field is too large for the JVM. */
context(context: ComposeArbsContext)
private fun Arb.Companion.service(key: String) = Arb.serviceCore(key)
    .flatMap { Arb.withProcessFields(it) }
    .flatMap { Arb.withKernelFields(it) }

/** The fields that depend on each other or on other services. */
context(context: ComposeArbsContext)
private fun Arb.Companion.serviceCore(key: String) = arbitrary {
    val hasBuild = Arb.boolean().bind()
    val build = if (hasBuild) Arb.build().bind() else null
    val networkMode = Arb.networkMode(context.servicesBefore(key)).orNull().bind()
    val volumes = Arb.mounts().orNull().bind()
    val containerName = Arb.containerName().orNull(0.3).bind()
    // container_name needs a single replica
    val deploy = Arb.deploy(singleReplica = containerName != null).orNull().bind()
    // service-level resource fields must match deploy.resources, so only one of them is set
    val hasDeployResources = deploy?.resources != null
    // links can't be used when the network is shared with the host, a service or a container
    val canLink = networkMode == null

    Service(
        key = key,
        build = build,
        platform = Arb.element(build?.platforms ?: BUILD_PLATFORMS).orNull().bind(),
        pullPolicy = Arb.pullPolicy().orNull().bind(),
        pullRefreshAfter = Arb.long(1L..MAX_STOP_GRACE_PERIOD_MILLIS).map { it.milliseconds }.orNull().bind(),
        image = if (hasBuild) {
            Arb.imageReference().orNull(0.5).bind()
        } else {
            Arb.imageReference().bind()
        },
        containerName = containerName,
        attach = Arb.boolean().orNull().bind(),
        deploy = deploy,
        develop = Arb.develop().orNull().bind(),
        postStart = Arb.list(Arb.serviceHook(), 0..2).orNull().bind(),
        provider = Arb.provider().orNull().bind(),
        preStop = Arb.list(Arb.serviceHook(), 0..2).orNull().bind(),
        scale = Arb.scale(deploy, singleReplica = containerName != null).bind(),
        useApiSocket = Arb.boolean().orNull().bind(),
        restart = Arb.restartPolicy().orNull().bind(),
        dependsOn = Arb.dependsOnMap(context.servicesBefore(key)).bind(),
        volumes = volumes,
        networkMode = networkMode,
        networks = if (networkMode == null) Arb.networkAttachments().bind() else null,
        cpus = Arb.int(1..800).map { it / 100.0 }.orNull(forceNull = hasDeployResources).bind(),
        memLimit = Arb.long(0L..MAX_MEMORY).map { it.binaryBytes }.orNull(forceNull = hasDeployResources).bind(),
        memReservation = Arb.long(0L..MAX_MEMORY).map { it.binaryBytes }.orNull(forceNull = hasDeployResources).bind(),
        pidsLimit = Arb.long(-1L..4096L).orNull(forceNull = hasDeployResources).bind(),
        ipc = Arb.ipcMode(context.servicesBefore(key)).orNull().bind(),
        links = Arb.links(context.servicesBefore(key)).orNull(forceNull = !canLink).bind(),
        externalLinks = Arb.externalLinks().orNull(forceNull = !canLink).bind(),
        volumesFrom = Arb.volumesFrom(context.servicesBefore(key)).orNull().bind(),
        tmpfs = Arb.tmpfs(volumes.orEmpty().map { it.target }.toSet()).orNull().bind(),
    )
}

context(context: ComposeArbsContext)
private fun Arb.Companion.withProcessFields(service: Service) = arbitrary {
    service.copy(
        environment = Arb.map(
            // the list form splits on '=' and rejects names with trailing spaces
            Arb.dockerComposeEscapedString().filter { it.isNotEmpty() && '=' !in it && it == it.trimEnd() },
            Arb.dockerComposeEscapedString().orNull(),
            maxSize = 10,
        ).orNull().bind(),
        ports = Arb.list(Arb.portBinding(), 0..5).orNull().bind(),
        expose = Arb.list(Arb.portExposure(), 0..5).orNull().bind(),
        devices = Arb.list(Arb.device(), 0..5).orNull().bind(),
        ulimits = Arb.ulimits().orNull().bind(),
        pid = Arb.pidMode().orNull().bind(),
        capAdd = Arb.set(Arb.enum<Capability>(), 0..5).orNull().bind(),
        capDrop = Arb.set(Arb.enum<Capability>(), 0..5).orNull().bind(),
        healthcheck = Arb.healthCheck().orNull().bind(),
        hostname = Arb.pattern("[a-z0-9]([a-z0-9-]{0,30}[a-z0-9])?").orNull().bind(),
        command = Arb.list(Arb.dockerComposeEscapedString(), 0..5).orNull().bind(),
        privileged = Arb.boolean().orNull().bind(),
        shmSize = Arb.long(0L..MAX_SHM_SIZE).map { it.binaryBytes }.orNull().bind(),
        user = Arb.user().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
        annotations = Arb.labels().orNull().bind(),
        // label files must exist
        labelFile = Arb.list(Arb.element(Path("/dev/null")), 1..2).orNull().bind(),
        profiles = Arb.set(Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{0,15}"), 0..3).orNull().bind(),
        entrypoint = Arb.list(Arb.dockerComposeEscapedString(), 0..5).orNull().bind(),
        workingDir = Arb.absolutePath().orNull().bind(),
        init = Arb.boolean().orNull().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        stdinOpen = Arb.boolean().orNull().bind(),
        tty = Arb.boolean().orNull().bind(),
        stopSignal = Arb.signal().orNull().bind(),
        stopGracePeriod = Arb.long(1L..MAX_STOP_GRACE_PERIOD_MILLIS).map { it.milliseconds }.orNull().bind(),
        umask = Arb.fileMode().orNull().bind(),
        dns = Arb.set(Arb.ipAddress(), 0..3).orNull().bind(),
        dnsOpt = Arb.set(Arb.element("ndots:2", "timeout:1", "attempts:3", "rotate", "use-vc", "edns0"), 0..3).orNull().bind(),
        dnsSearch = Arb.set(Arb.domain(), 0..3).orNull().bind(),
        domainname = Arb.domain().orNull().bind(),
        extraHosts = Arb.extraHosts().orNull().bind(),
        logging = Arb.logging().orNull().bind(),
        macAddress = Arb.pattern("([0-9a-f]{2}:){5}[0-9a-f]{2}").orNull().bind(),
        configs = Arb.serviceConfigs().orNull().bind(),
        credentialSpec = Arb.credentialSpec().orNull().bind(),
        models = Arb.serviceModels().orNull().bind(),
        secrets = Arb.serviceSecrets().orNull().bind(),
        gpus = Arb.gpus().orNull().bind(),
    )
}

private fun Arb.Companion.withKernelFields(service: Service) = arbitrary {
    service.copy(
        cpuCount = Arb.long(1L..64L).orNull().bind(),
        cpuPercent = Arb.percent().orNull().bind(),
        cpuShares = Arb.long(2L..262_144L).orNull().bind(),
        cpuPeriod = Arb.long(1_000L..1_000_000L).map { it.microseconds }.orNull().bind(),
        cpuQuota = Arb.long(1_000L..1_000_000L).map { it.microseconds }.orNull().bind(),
        cpuRtPeriod = Arb.long(1_000L..1_000_000L).map { it.microseconds }.orNull().bind(),
        cpuRtRuntime = Arb.long(1_000L..1_000_000L).map { it.microseconds }.orNull().bind(),
        cpuset = Arb.element("0", "0-3", "0,2", "1-2,4").orNull().bind(),
        memswapLimit = Arb.long(0L..MAX_MEMORY).map { it.binaryBytes }.orNull().bind(),
        memSwappiness = Arb.percent().orNull().bind(),
        oomKillDisable = Arb.boolean().orNull().bind(),
        oomScoreAdj = Arb.int(-1000..1000).orNull().bind(),
        blkioConfig = Arb.blkioConfig().orNull().bind(),
        storageOpt = Arb.element(mapOf("size" to "1G"), mapOf("size" to "20G")).orNull().bind(),
        cgroup = Arb.enum<CgroupMode>().orNull().bind(),
        cgroupParent = Arb.pattern("[a-z][a-z0-9-]{0,20}").orNull().bind(),
        uts = Arb.enum<UtsMode>().orNull().bind(),
        usernsMode = Arb.enum<UsernsMode>().orNull().bind(),
        isolation = Arb.enum<Isolation>().orNull().bind(),
        runtime = Arb.element("runc", "crun", "nvidia", "io.containerd.runc.v2").orNull().bind(),
        sysctls = Arb.element(
            mapOf("net.core.somaxconn" to "1024"),
            mapOf("net.ipv4.tcp_syncookies" to "0", "net.ipv4.ip_forward" to "1"),
        ).orNull().bind(),
        securityOpt = Arb.set(
            Arb.element("no-new-privileges:true", "seccomp:unconfined", "apparmor:unconfined", "label:disable"),
            0..3,
        ).orNull().bind(),
        groupAdd = Arb.set(Arb.element("mail", "video", "audio", "100", "1000"), 0..3).orNull().bind(),
        deviceCgroupRules = Arb.set(Arb.element("c 1:3 mr", "a 7:* rmw", "b 8:0 r"), 0..3).orNull().bind(),
    )
}

/** Matches [Deploy.replicas], and is only set for replicated modes. */
private fun Arb.Companion.scale(deploy: Deploy?, singleReplica: Boolean): Arb<Int?> = when {
    deploy?.replicas != null -> Arb.element(deploy.replicas, null)
    deploy?.mode == Deploy.Mode.GLOBAL || deploy?.mode == Deploy.Mode.GLOBAL_JOB -> Arb.constant(null)
    else -> Arb.int(0..if (singleReplica) 1 else 3).orNull()
}

private fun Arb.Companion.containerName() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}")

fun Arb.Companion.serviceKey() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
