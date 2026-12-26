package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.workload.CgroupMode
import dev.mmauro.komposer.model.workload.Isolation
import dev.mmauro.komposer.model.workload.UsernsMode
import dev.mmauro.komposer.model.workload.UtsMode
import dev.mmauro.komposer.model.workload.blkioConfig
import dev.mmauro.komposer.model.workload.capabilities
import dev.mmauro.komposer.model.workload.cgroupParent
import dev.mmauro.komposer.model.workload.commandArgs
import dev.mmauro.komposer.model.workload.cpuCount
import dev.mmauro.komposer.model.workload.cpuShares
import dev.mmauro.komposer.model.workload.cpuTime
import dev.mmauro.komposer.model.workload.cpus
import dev.mmauro.komposer.model.workload.cpuset
import dev.mmauro.komposer.model.workload.credentialSpec
import dev.mmauro.komposer.model.workload.deviceCgroupRules
import dev.mmauro.komposer.model.workload.devices
import dev.mmauro.komposer.model.workload.dnsOptions
import dev.mmauro.komposer.model.workload.dnsSearch
import dev.mmauro.komposer.model.workload.dnsServers
import dev.mmauro.komposer.model.workload.environment
import dev.mmauro.komposer.model.workload.extraHosts
import dev.mmauro.komposer.model.workload.fileMode
import dev.mmauro.komposer.model.workload.gpus
import dev.mmauro.komposer.model.workload.groupAdd
import dev.mmauro.komposer.model.workload.hostname
import dev.mmauro.komposer.model.workload.image
import dev.mmauro.komposer.model.workload.ipcMode
import dev.mmauro.komposer.model.workload.labelFiles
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
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

/** Built in parts, since a single `arbitrary` block with every field is too large for the JVM. */
context(context: ComposeArbsContext)
fun Arb.Companion.preStartHook(serviceKey: String) = Arb.hookCore(serviceKey)
    .flatMap { Arb.hookProcessFields(it) }
    .flatMap { Arb.hookKernelFields(it) }

/** The fields that depend on each other or on other services. The image is inherited from the service when missing. */
context(context: ComposeArbsContext)
private fun Arb.Companion.hookCore(serviceKey: String) = arbitrary {
    val networkMode = Arb.networkMode(context.servicesBefore(serviceKey)).orNull().bind()
    val volumes = Arb.mounts().orNull().bind()

    PreStartHook(
        perReplica = Arb.boolean().orNull().bind(),
        image = Arb.image(required = false).bind(),
        platform = Arb.platform(null).orNull().bind(),
        pullPolicy = Arb.pullPolicy().orNull().bind(),
        pullRefreshAfter = Arb.shortDuration().orNull().bind(),
        useApiSocket = Arb.boolean().orNull().bind(),
        volumes = volumes,
        networkMode = networkMode,
        networks = if (networkMode == null) Arb.networkAttachments().bind() else null,
        cpus = Arb.cpus().orNull().bind(),
        memLimit = Arb.memory().orNull().bind(),
        memReservation = Arb.memory().orNull().bind(),
        pidsLimit = Arb.pidsLimit().orNull().bind(),
        ipc = Arb.ipcMode(context.servicesBefore(serviceKey)).orNull().bind(),
        volumesFrom = Arb.volumesFrom(context.servicesBefore(serviceKey)).orNull().bind(),
        tmpfs = Arb.tmpfs(volumes.orEmpty().map { it.target }.toSet()).orNull().bind(),
    )
}

context(context: ComposeArbsContext)
private fun Arb.Companion.hookProcessFields(hook: PreStartHook) = arbitrary {
    hook.copy(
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
    )
}

private fun Arb.Companion.hookKernelFields(hook: PreStartHook) = arbitrary {
    hook.copy(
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
