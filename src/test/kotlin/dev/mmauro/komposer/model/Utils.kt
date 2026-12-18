package dev.mmauro.komposer.model

import io.kotest.property.Arb
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string

fun Arb.Companion.dockerComposeEscapedString(minLength: Int = 0): Arb<String> =
    Arb.string(minSize = minLength).map { it.replace("$", "$$") }
