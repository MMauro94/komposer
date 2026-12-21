package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.uInt

fun Arb.Companion.user() = arbitrary {
    User(
        user = Arb.userId().bind(),
        group = Arb.userId().orNull().bind(),
    )
}

private fun Arb.Companion.userId() = Arb.choice(
    Arb.pattern("[a-z_][a-z0-9_-]{0,15}"),
    Arb.uInt().map { it.toString() },
)
