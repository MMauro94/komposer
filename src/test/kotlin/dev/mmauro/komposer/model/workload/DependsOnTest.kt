package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.dependsOn() = arbitrary {
    DependsOn(
        condition = Arb.enum<DependsOn.Condition>().bind(),
        restart = Arb.boolean().orNull().bind(),
        required = Arb.boolean().orNull().bind(),
    )
}

/**
 * [availableServices] must only contain services defined before the current one, to avoid dependency cycles.
 */
fun Arb.Companion.dependsOnMap(availableServices: List<String>): Arb<Map<String, DependsOn>?> =
    if (availableServices.isEmpty()) {
        Arb.constant(null)
    } else {
        Arb.map(
            Arb.element(availableServices),
            Arb.dependsOn(),
            maxSize = minOf(10, availableServices.size),
        ).orNull()
    }
