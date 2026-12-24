package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.labels
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.set
import me.saket.bytesize.binaryBytes
import kotlin.time.Duration.Companion.seconds

private const val MAX_MEMORY = 1L shl 34
private const val MAX_DURATION_SECONDS = 3600L

/** With [singleReplica], replicas is at most 1. */
fun Arb.Companion.deploy(singleReplica: Boolean = false) = arbitrary {
    val mode = Arb.enum<Deploy.Mode>().orNull().bind()
    val replicated = mode == null || mode == Deploy.Mode.REPLICATED || mode == Deploy.Mode.REPLICATED_JOB
    Deploy(
        endpointMode = Arb.enum<Deploy.EndpointMode>().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
        mode = mode,
        placement = Arb.placement().orNull().bind(),
        replicas = if (replicated) Arb.int(0..if (singleReplica) 1 else 5).orNull().bind() else null,
        resources = Arb.resources().orNull().bind(),
        restartPolicy = Arb.deployRestartPolicy().orNull().bind(),
        rollbackConfig = Arb.updateConfig().filter { it.failureAction != Deploy.UpdateConfig.FailureAction.ROLLBACK }.orNull().bind(),
        updateConfig = Arb.updateConfig().orNull().bind(),
    )
}

private val duration = Arb.long(0L..MAX_DURATION_SECONDS).map { it.seconds }

private fun Arb.Companion.placement() = arbitrary {
    Deploy.Placement(
        constraints = Arb.list(Arb.element("node.role==manager", "node.labels.zone==a", "engine.labels.os==linux"), 0..3).orNull().bind(),
        maxReplicasPerNode = Arb.int(0..5).orNull().bind(),
        preferences = Arb.list(
            Arb.element("node.labels.zone", "node.labels.rack").map { Deploy.Placement.Preference(it) },
            0..2,
        ).orNull().bind(),
    )
}

private fun Arb.Companion.resources() = arbitrary {
    val limitMemory = Arb.long(1L..MAX_MEMORY).orNull().bind()
    Deploy.Resources(
        limits = arbitrary {
            Deploy.Resources.Limits(
                cpus = Arb.int(1..800).map { it / 100.0 }.orNull().bind(),
                memory = limitMemory?.binaryBytes,
                pids = Arb.long(1L..4096L).orNull().bind(),
            )
        }.orNull().bind(),
        reservations = arbitrary {
            Deploy.Resources.Reservations(
                cpus = Arb.int(1..800).map { it / 100.0 }.orNull().bind(),
                devices = Arb.list(Arb.deviceReservation(), 0..2).orNull().bind(),
                genericResources = Arb.list(Arb.genericResource(), 0..2).orNull().bind(),
                memory = Arb.long(1L..(limitMemory ?: MAX_MEMORY)).map { it.binaryBytes }.orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.deviceReservation() = arbitrary {
    val byCount = Arb.boolean().bind()
    Deploy.Resources.DeviceReservation(
        capabilities = Arb.set(Arb.element("gpu", "compute", "utility", "video"), 1..3).bind(),
        count = if (byCount) {
            Arb.choice(
                Arb.constant(Deploy.Resources.DeviceReservation.Count.All),
                Arb.int(0..4).map { Deploy.Resources.DeviceReservation.Count.Exactly(it) },
            ).orNull().bind()
        } else {
            null
        },
        deviceIds = if (byCount) null else Arb.set(Arb.element("0", "1", "2", "GPU-abc"), 1..3).orNull().bind(),
        driver = Arb.element("nvidia", "amd").orNull().bind(),
        options = Arb.element(mapOf("virtualization" to "false")).orNull().bind(),
    )
}

private fun Arb.Companion.genericResource() = arbitrary {
    Deploy.Resources.GenericResource(
        Deploy.Resources.GenericResource.DiscreteResourceSpec(
            kind = Arb.element("gpu", "ssd").bind(),
            value = Arb.long(1L..8L).bind(),
        ),
    )
}

private fun Arb.Companion.deployRestartPolicy() = arbitrary {
    Deploy.RestartPolicy(
        condition = Arb.enum<Deploy.RestartPolicy.Condition>().orNull().bind(),
        delay = duration.orNull().bind(),
        maxAttempts = Arb.int(0..10).orNull().bind(),
        window = duration.orNull().bind(),
    )
}

private fun Arb.Companion.updateConfig() = arbitrary {
    Deploy.UpdateConfig(
        delay = duration.orNull().bind(),
        failureAction = Arb.enum<Deploy.UpdateConfig.FailureAction>().orNull().bind(),
        maxFailureRatio = Arb.int(0..100).map { it / 100.0 }.orNull().bind(),
        monitor = duration.orNull().bind(),
        order = Arb.enum<Deploy.UpdateConfig.Order>().orNull().bind(),
        parallelism = Arb.int(0..5).orNull().bind(),
    )
}
