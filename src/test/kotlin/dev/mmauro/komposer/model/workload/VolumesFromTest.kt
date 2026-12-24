package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set

/**
 * Entries with unique sources.
 * [availableServices] must only contain services defined before the current one, to avoid dependency cycles.
 */
fun Arb.Companion.volumesFrom(availableServices: List<String>): Arb<Set<VolumesFrom>> =
    Arb.set(Arb.volumesFromEntry(availableServices), 0..3)
        .map { volumesFrom -> volumesFrom.distinctBy { it.source }.toSet() }

private fun Arb.Companion.volumesFromEntry(availableServices: List<String>): Arb<VolumesFrom> = arbitrary {
    VolumesFrom(
        source = Arb.volumesFromSource(availableServices).bind(),
        readOnly = Arb.boolean().orNull().bind(),
    )
}

private fun Arb.Companion.volumesFromSource(availableServices: List<String>): Arb<VolumesFrom.Source> = Arb.choice(
    listOfNotNull(
        Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}").map { VolumesFrom.Source.Container(it) },
        availableServices.takeIf { it.isNotEmpty() }?.let { services ->
            Arb.element(services).map { VolumesFrom.Source.Service(it) }
        },
    ),
)
