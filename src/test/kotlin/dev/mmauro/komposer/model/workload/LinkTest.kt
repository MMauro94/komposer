package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set

private const val NAME_PATTERN = "[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}"

/**
 * [availableServices] must only contain services defined before the current one, to avoid dependency cycles.
 */
fun Arb.Companion.links(availableServices: List<String>): Arb<Set<Link>> = if (availableServices.isEmpty()) {
    Arb.constant(emptySet())
} else {
    Arb.set(Arb.link(availableServices), 0..3)
}

fun Arb.Companion.externalLinks(): Arb<Set<ExternalLink>> = Arb.set(Arb.externalLink(), 0..3)

private fun Arb.Companion.link(availableServices: List<String>) = arbitrary {
    Link(
        service = Arb.element(availableServices).bind(),
        alias = Arb.pattern(NAME_PATTERN).orNull().bind(),
    )
}

private fun Arb.Companion.externalLink() = arbitrary {
    ExternalLink(
        container = Arb.pattern(NAME_PATTERN).bind(),
        alias = Arb.pattern(NAME_PATTERN).orNull().bind(),
    )
}
