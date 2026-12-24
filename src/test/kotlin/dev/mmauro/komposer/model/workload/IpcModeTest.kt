package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.pattern

/**
 * [availableServices] must only contain services defined before the current one, to avoid dependency cycles.
 */
fun Arb.Companion.ipcMode(availableServices: List<String>): Arb<IpcMode> = Arb.choice(
    listOfNotNull(
        Arb.constant(IpcMode.None),
        Arb.constant(IpcMode.Private),
        Arb.constant(IpcMode.Shareable),
        Arb.constant(IpcMode.Host),
        Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}").map { IpcMode.Container(it) },
        availableServices.takeIf { it.isNotEmpty() }?.let { services ->
            Arb.element(services).map { IpcMode.Service(it) }
        },
    ),
)
