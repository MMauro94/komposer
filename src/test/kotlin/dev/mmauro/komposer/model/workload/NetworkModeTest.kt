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
fun Arb.Companion.networkMode(availableServices: List<String>): Arb<NetworkMode> = Arb.choice(
    listOfNotNull(
        Arb.constant(NetworkMode.None),
        Arb.constant(NetworkMode.Host),
        Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}").map { NetworkMode.Container(it) },
        availableServices.takeIf { it.isNotEmpty() }?.let { services ->
            Arb.element(services).map { NetworkMode.Service(it) }
        },
    ),
)
