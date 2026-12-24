package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

private const val NAME_PATTERN = "[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}"

/**
 * [availableServices] must not be empty and must only contain services defined before the current one,
 * to avoid dependency cycles.
 */
fun Arb.Companion.link(availableServices: List<String>) = arbitrary {
    Link(
        service = Arb.element(availableServices).bind(),
        alias = Arb.pattern(NAME_PATTERN).orNull().bind(),
    )
}

fun Arb.Companion.externalLink() = arbitrary {
    ExternalLink(
        container = Arb.pattern(NAME_PATTERN).bind(),
        alias = Arb.pattern(NAME_PATTERN).orNull().bind(),
    )
}
