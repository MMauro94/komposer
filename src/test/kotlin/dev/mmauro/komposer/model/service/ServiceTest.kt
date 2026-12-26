package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.orNull
import dev.mmauro.komposer.model.workload.CgroupMode
import dev.mmauro.komposer.model.workload.Isolation
import dev.mmauro.komposer.model.workload.UsernsMode
import dev.mmauro.komposer.model.workload.UtsMode
import dev.mmauro.komposer.model.workload.blkioConfig
import dev.mmauro.komposer.model.workload.build
import dev.mmauro.komposer.model.workload.capabilities
import dev.mmauro.komposer.model.workload.cgroupParent
import dev.mmauro.komposer.model.workload.commandArgs
import dev.mmauro.komposer.model.workload.cpuCount
import dev.mmauro.komposer.model.workload.cpuShares
import dev.mmauro.komposer.model.workload.cpuTime
import dev.mmauro.komposer.model.workload.cpus
import dev.mmauro.komposer.model.workload.cpuset
import dev.mmauro.komposer.model.workload.credentialSpec
import dev.mmauro.komposer.model.workload.dependsOnMap
import dev.mmauro.komposer.model.workload.deviceCgroupRules
import dev.mmauro.komposer.model.workload.devices
import dev.mmauro.komposer.model.workload.dnsOptions
import dev.mmauro.komposer.model.workload.dnsSearch
import dev.mmauro.komposer.model.workload.dnsServers
import dev.mmauro.komposer.model.workload.environment
import dev.mmauro.komposer.model.workload.externalLinks
import dev.mmauro.komposer.model.workload.extraHosts
import dev.mmauro.komposer.model.workload.fileMode
import dev.mmauro.komposer.model.workload.gpus
import dev.mmauro.komposer.model.workload.groupAdd
import dev.mmauro.komposer.model.workload.healthCheck
import dev.mmauro.komposer.model.workload.hostname
import dev.mmauro.komposer.model.workload.image
import dev.mmauro.komposer.model.workload.ipcMode
import dev.mmauro.komposer.model.workload.labelFiles
import dev.mmauro.komposer.model.workload.links
import dev.mmauro.komposer.model.workload.logging
import dev.mmauro.komposer.model.workload.macAddress
import dev.mmauro.komposer.model.workload.memory
import dev.mmauro.komposer.model.workload.mounts
import dev.mmauro.komposer.model.workload.networkAttachments
import dev.mmauro.komposer.model.workload.networkMode
import dev.mmauro.komposer.model.workload.oomScoreAdj
import dev.mmauro.komposer.model.workload.percent
import dev.mmauro.komposer.model.workload.pidMode
import dev.mmauro.komposer.model.workload.pidsLimit
import dev.mmauro.komposer.model.workload.platform
import dev.mmauro.komposer.model.workload.portBindings
import dev.mmauro.komposer.model.workload.portExposures
import dev.mmauro.komposer.model.workload.profiles
import dev.mmauro.komposer.model.workload.pullPolicy
import dev.mmauro.komposer.model.workload.runtime
import dev.mmauro.komposer.model.workload.securityOpt
import dev.mmauro.komposer.model.workload.serviceConfigs
import dev.mmauro.komposer.model.workload.serviceModels
import dev.mmauro.komposer.model.workload.serviceSecrets
import dev.mmauro.komposer.model.workload.shmSize
import dev.mmauro.komposer.model.workload.shortDuration
import dev.mmauro.komposer.model.workload.signal
import dev.mmauro.komposer.model.workload.storageOpt
import dev.mmauro.komposer.model.workload.sysctls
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
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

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
    val build = Arb.build().orNull(0.5).bind()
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
        attach = Arb.boolean().orNull().bind(),
        containerName = containerName,
        deploy = deploy,
        develop = Arb.develop().orNull().bind(),
        externalLinks = Arb.externalLinks().orNull(forceNull = !canLink).bind(),
        links = Arb.links(context.servicesBefore(key)).orNull(forceNull = !canLink).bind(),
        postStart = Arb.list(Arb.serviceHook(), 0..2).orNull().bind(),
        preStart = Arb.list(Arb.preStartHook(key), 0..2).orNull().bind(),
        preStop = Arb.list(Arb.serviceHook(), 0..2).orNull().bind(),
        provider = Arb.provider().orNull().bind(),
        restart = Arb.restartPolicy().orNull().bind(),
        scale = Arb.scale(deploy, singleReplica = containerName != null).bind(),
        build = build,
        dependsOn = Arb.dependsOnMap(context.servicesBefore(key)).bind(),
        image = Arb.image(required = build == null).bind(),
        platform = Arb.platform(build?.platforms).orNull().bind(),
        pullPolicy = Arb.pullPolicy().orNull().bind(),
        pullRefreshAfter = Arb.shortDuration().orNull().bind(),
        useApiSocket = Arb.boolean().orNull().bind(),
        volumes = volumes,
        networkMode = networkMode,
        networks = if (networkMode == null) Arb.networkAttachments().bind() else null,
        cpus = Arb.cpus().orNull(forceNull = hasDeployResources).bind(),
        memLimit = Arb.memory().orNull(forceNull = hasDeployResources).bind(),
        memReservation = Arb.memory().orNull(forceNull = hasDeployResources).bind(),
        pidsLimit = Arb.pidsLimit().orNull(forceNull = hasDeployResources).bind(),
        ipc = Arb.ipcMode(context.servicesBefore(key)).orNull().bind(),
        volumesFrom = Arb.volumesFrom(context.servicesBefore(key)).orNull().bind(),
        tmpfs = Arb.tmpfs(volumes.orEmpty().map { it.target }.toSet()).orNull().bind(),
    )
}

context(context: ComposeArbsContext)
private fun Arb.Companion.withProcessFields(service: Service) = arbitrary {
    service.copy(
        environment = Arb.environment().orNull().bind(),
        devices = Arb.devices().orNull().bind(),
        ulimits = Arb.ulimits().orNull().bind(),
        pid = Arb.pidMode().orNull().bind(),
        capAdd = Arb.capabilities().orNull().bind(),
        capDrop = Arb.capabilities().orNull().bind(),
        hostname = Arb.hostname().orNull().bind(),
        command = Arb.commandArgs().orNull().bind(),
        privileged = Arb.boolean().orNull().bind(),
        shmSize = Arb.shmSize().orNull().bind(),
        user = Arb.user().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
        annotations = Arb.labels().orNull().bind(),
        labelFile = Arb.labelFiles().orNull().bind(),
        entrypoint = Arb.commandArgs().orNull().bind(),
        workingDir = Arb.absolutePath().orNull().bind(),
        init = Arb.boolean().orNull().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        stopSignal = Arb.signal().orNull().bind(),
        stopGracePeriod = Arb.shortDuration().orNull().bind(),
        umask = Arb.fileMode().orNull().bind(),
        dns = Arb.dnsServers().orNull().bind(),
        dnsOpt = Arb.dnsOptions().orNull().bind(),
        dnsSearch = Arb.dnsSearch().orNull().bind(),
        domainname = Arb.domain().orNull().bind(),
        extraHosts = Arb.extraHosts().orNull().bind(),
        logging = Arb.logging().orNull().bind(),
        macAddress = Arb.macAddress().orNull().bind(),
        configs = Arb.serviceConfigs().orNull().bind(),
        credentialSpec = Arb.credentialSpec().orNull().bind(),
        models = Arb.serviceModels().orNull().bind(),
        secrets = Arb.serviceSecrets().orNull().bind(),
        gpus = Arb.gpus().orNull().bind(),
        ports = Arb.portBindings().orNull().bind(),
        expose = Arb.portExposures().orNull().bind(),
        healthcheck = Arb.healthCheck().orNull().bind(),
        profiles = Arb.profiles().orNull().bind(),
        stdinOpen = Arb.boolean().orNull().bind(),
        tty = Arb.boolean().orNull().bind(),
    )
}

private fun Arb.Companion.withKernelFields(service: Service) = arbitrary {
    service.copy(
        cpuCount = Arb.cpuCount().orNull().bind(),
        cpuPercent = Arb.percent().orNull().bind(),
        cpuShares = Arb.cpuShares().orNull().bind(),
        cpuPeriod = Arb.cpuTime().orNull().bind(),
        cpuQuota = Arb.cpuTime().orNull().bind(),
        cpuRtPeriod = Arb.cpuTime().orNull().bind(),
        cpuRtRuntime = Arb.cpuTime().orNull().bind(),
        cpuset = Arb.cpuset().orNull().bind(),
        memswapLimit = Arb.memory().orNull().bind(),
        memSwappiness = Arb.percent().orNull().bind(),
        oomKillDisable = Arb.boolean().orNull().bind(),
        oomScoreAdj = Arb.oomScoreAdj().orNull().bind(),
        blkioConfig = Arb.blkioConfig().orNull().bind(),
        storageOpt = Arb.storageOpt().orNull().bind(),
        cgroup = Arb.enum<CgroupMode>().orNull().bind(),
        cgroupParent = Arb.cgroupParent().orNull().bind(),
        uts = Arb.enum<UtsMode>().orNull().bind(),
        usernsMode = Arb.enum<UsernsMode>().orNull().bind(),
        isolation = Arb.enum<Isolation>().orNull().bind(),
        runtime = Arb.runtime().orNull().bind(),
        sysctls = Arb.sysctls().orNull().bind(),
        securityOpt = Arb.securityOpt().orNull().bind(),
        groupAdd = Arb.groupAdd().orNull().bind(),
        deviceCgroupRules = Arb.deviceCgroupRules().orNull().bind(),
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
