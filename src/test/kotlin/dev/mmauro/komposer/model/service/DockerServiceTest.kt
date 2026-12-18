package dev.mmauro.komposer.model.service

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.services() = Arb.map(Arb.serviceKey(), Arb.service(), maxSize = 10)

private fun Arb.Companion.service() = arbitrary {
    val hasBuild = Arb.boolean().bind()

    Service(
        build = if (hasBuild) Arb.build().bind() else null,
        image = if (hasBuild) {
            Arb.imageReference().orNull(0.5).bind()
        } else {
            Arb.imageReference().bind()
        },
        containerName = Arb.containerName().orNull(0.3).bind(),
        restart = Arb.restartPolicy().orNull().bind(),
    )
}

private fun Arb.Companion.containerName() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}")

private fun Arb.Companion.serviceKey() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")
