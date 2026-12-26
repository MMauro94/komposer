package dev.mmauro.komposer.model.job

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.labels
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
import dev.mmauro.komposer.model.workload.extraHosts
import dev.mmauro.komposer.model.workload.fileMode
import dev.mmauro.komposer.model.workload.gpus
import dev.mmauro.komposer.model.workload.groupAdd
import dev.mmauro.komposer.model.workload.healthCheck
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
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

context(context: ComposeArbsContext)
fun Arb.Companion.jobs() = arbitrary {
    context.jobKeys.map { key -> job(key).bind() }
}

/** Built in parts, since a single `arbitrary` block with every field is too large for the JVM. */
context(context: ComposeArbsContext)
private fun Arb.Companion.job(key: String) = Arb.jobCore(key)
    .flatMap { Arb.jobProcessFields(it) }
    .flatMap { Arb.jobKernelFields(it) }

/** The fields that depend on each other or on services. Jobs can reference every service. */
context(context: ComposeArbsContext)
private fun Arb.Companion.jobCore(key: String) = arbitrary {
    val build = Arb.build().orNull(0.5).bind()
    val networkMode = Arb.networkMode(context.serviceKeys).orNull().bind()
    val volumes = Arb.mounts().orNull().bind()

    Job(
        key = key,
        triggers = Arb.triggers().bind(),
        build = build,
        dependsOn = Arb.dependsOnMap(context.serviceKeys).bind(),
        image = Arb.image(required = build == null).bind(),
        platform = Arb.platform(build?.platforms).orNull().bind(),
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
        ipc = Arb.ipcMode(context.serviceKeys).orNull().bind(),
        volumesFrom = Arb.volumesFrom(context.serviceKeys).orNull().bind(),
        tmpfs = Arb.tmpfs(volumes.orEmpty().map { it.target }.toSet()).orNull().bind(),
    )
}

context(context: ComposeArbsContext)
private fun Arb.Companion.jobProcessFields(job: Job) = arbitrary {
    job.copy(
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

private fun Arb.Companion.jobKernelFields(job: Job) = arbitrary {
    job.copy(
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

private fun Arb.Companion.triggers() = arbitrary {
    val manual = Arb.boolean().orNull().bind()
    Triggers(
        manual = manual,
        schedule = if (manual == null) {
            Arb.list(Arb.schedule(), 0..3).bind()
        } else {
            Arb.list(Arb.schedule(), 0..3).orNull().bind()
        },
    )
}

private fun Arb.Companion.schedule() = arbitrary {
    Schedule(
        cron = Arb.element("0 * * * *", "*/5 * * * *", "0 0 * * 0", "@daily").bind(),
        concurrency = Arb.enum<Schedule.Concurrency>().orNull().bind(),
        missedFires = Arb.enum<Schedule.MissedFires>().orNull().bind(),
        timezone = Arb.element("UTC", "Europe/Rome", "America/New_York").orNull().bind(),
    )
}
