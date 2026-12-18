package dev.mmauro.komposer.model.volume

import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.labels
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.volumes() = Arb.map(Arb.key(), Arb.volume(), maxSize = 10)

private fun Arb.Companion.volume() = Arb.boolean().flatMap { external ->
    if (external) {
        Arb.name().orNull().map { name ->
            Volume(
                external = true,
                name = name,
            )
        }
    } else {
        Arb.bind(
            Arb.dockerComposeEscapedString().orNull(),
            Arb.driverOpts().orNull(),
            Arb.labels().orNull(),
            Arb.name().orNull(),
        ) { driver, driverOpts, labels, name ->
            Volume(
                driver = driver,
                driverOpts = driverOpts,
                external = false,
                labels = labels,
                name = name,
            )
        }
    }
}

private fun Arb.Companion.key() = Arb.pattern("[a-zA-Z0-9._-]+")

private fun Arb.Companion.name() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9._-]*")

private fun Arb.Companion.driverOpts() = Arb.map(
    Arb.dockerComposeEscapedString(minLength = 1),
    Arb.dockerComposeEscapedString(),
    maxSize = 100,
)
