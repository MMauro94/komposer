package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.workload.Capability
import dev.mmauro.komposer.model.workload.DependsOn
import dev.mmauro.komposer.model.workload.build
import dev.mmauro.komposer.model.workload.dependsOn
import dev.mmauro.komposer.model.workload.device
import dev.mmauro.komposer.model.workload.healthCheck
import dev.mmauro.komposer.model.workload.imageReference
import dev.mmauro.komposer.model.workload.mounts
import dev.mmauro.komposer.model.workload.networkAttachments
import dev.mmauro.komposer.model.workload.networkMode
import dev.mmauro.komposer.model.workload.pidMode
import dev.mmauro.komposer.model.workload.portBinding
import dev.mmauro.komposer.model.workload.portExposure
import dev.mmauro.komposer.model.workload.signal
import dev.mmauro.komposer.model.workload.ulimits
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set
import me.saket.bytesize.binaryBytes
import kotlin.time.Duration.Companion.milliseconds

private const val MAX_SHM_SIZE = 1L shl 30
private const val MAX_STOP_GRACE_PERIOD_MILLIS = 10L * 60 * 1000

/** `0o777` */
private const val MAX_UMASK = 0x1FF

context(context: ComposeArbsContext)
fun Arb.Companion.services() = arbitrary {
    context.serviceKeys.map { key -> service(key).bind() }
}

context(context: ComposeArbsContext)
private fun Arb.Companion.service(key: String) = arbitrary {
    val hasBuild = Arb.boolean().bind()
    val networkMode = Arb.networkMode(context.servicesBefore(key)).orNull().bind()

    Service(
        key = key,
        build = if (hasBuild) Arb.build().bind() else null,
        image = if (hasBuild) {
            Arb.imageReference().orNull(0.5).bind()
        } else {
            Arb.imageReference().bind()
        },
        containerName = Arb.containerName().orNull(0.3).bind(),
        restart = Arb.restartPolicy().orNull().bind(),
        dependsOn = Arb.dependsOnMap(context.servicesBefore(key)).bind(),
        environment = Arb.map(
            // the list form splits on '=' and rejects names with trailing spaces
            Arb.dockerComposeEscapedString().filter { it.isNotEmpty() && '=' !in it && it == it.trimEnd() },
            Arb.dockerComposeEscapedString(),
            maxSize = 10,
        ).orNull().bind(),
        ports = Arb.list(Arb.portBinding(), 0..5).orNull().bind(),
        expose = Arb.list(Arb.portExposure(), 0..5).orNull().bind(),
        volumes = Arb.mounts().orNull().bind(),
        networkMode = networkMode,
        networks = if (networkMode == null) Arb.networkAttachments().bind() else null,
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
        user = Arb.pattern("[a-z_][a-z0-9_-]{0,15}(:[a-z_][a-z0-9_-]{0,15})?").orNull().bind(),
        labels = Arb.labels().orNull().bind(),
        entrypoint = Arb.list(Arb.dockerComposeEscapedString(), 0..5).orNull().bind(),
        workingDir = Arb.absolutePath().orNull().bind(),
        init = Arb.boolean().orNull().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        stdinOpen = Arb.boolean().orNull().bind(),
        tty = Arb.boolean().orNull().bind(),
        stopSignal = Arb.signal().orNull().bind(),
        stopGracePeriod = Arb.long(1L..MAX_STOP_GRACE_PERIOD_MILLIS).map { it.milliseconds }.orNull().bind(),
        umask = Arb.int(0..MAX_UMASK).map { it.toUShort() }.orNull().bind(),
    )
}

private fun Arb.Companion.dependsOnMap(availableServices: List<String>): Arb<Map<String, DependsOn>?> =
    if (availableServices.isEmpty()) {
        Arb.constant(null)
    } else {
        Arb.map(
            Arb.element(availableServices),
            Arb.dependsOn(),
            maxSize = minOf(10, availableServices.size),
        ).orNull()
    }

private fun Arb.Companion.containerName() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}")

fun Arb.Companion.serviceKey() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
