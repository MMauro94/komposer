package dev.mmauro.komposer

import dev.mmauro.komposer.model.dockerComposeEscapedString
import io.kotest.property.Arb
import io.kotest.property.arbitrary.map

fun Arb.Companion.driverOpts() = Arb.map(
    Arb.dockerComposeEscapedString(minLength = 1),
    Arb.dockerComposeEscapedString(),
    maxSize = 100,
)
