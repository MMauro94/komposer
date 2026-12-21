package dev.mmauro.komposer

import dev.mmauro.komposer.model.dockerComposeEscapedString
import io.kotest.property.Arb
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.driverOpts() = Arb.map(
    // keys starting with x- are compose extensions, and driver_opts has no list form
    Arb.dockerComposeEscapedString(minLength = 1).filter { !it.startsWith("x-") },
    Arb.dockerComposeEscapedString(),
    maxSize = 100,
)

fun Arb.Companion.pluginName() = Arb.pattern("[a-z0-9]+(/[a-z0-9]+)?(:[a-z0-9.]+)?")
