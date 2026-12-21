package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.file
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.build() = arbitrary {
    Build(
        context = Arb.context().orNull(0.2).bind(),
        // tags name a new image, so they can't have a digest
        tags = Arb.list(Arb.imageReference(withDigest = false), range = 0..10).orNull(0.3).bind(),
    )
}

private fun Arb.Companion.context() = Arb.choice(
    Arb.file().map { it.toString().replace("$", "$$") },
    Arb.domain().map { "https://$it/repo.git" },
)
