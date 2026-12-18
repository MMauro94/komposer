package dev.mmauro.komposer.model

import io.kotest.property.Arb
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.labels(): Arb<Map<String, String>> = Arb.map(
    Arb.key(),
    Arb.dockerComposeEscapedString(),
    maxSize = 10,
)

private fun Arb.Companion.key() = Arb.pattern("[a-zA-Z0-9._/-]+")
