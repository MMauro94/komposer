package dev.mmauro.komposer.model

import dev.mmauro.komposer.DockerCompose
import dev.mmauro.komposer.model.service.services
import dev.mmauro.komposer.model.volume.volumes
import dev.mmauro.komposer.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.concurrency.TestExecutionMode
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.checkAll

class DockerComposeTest : FunSpec(
    {
        testExecutionMode = TestExecutionMode.Concurrent

        repeat(100) { shard ->
            test("arbitrary docker compose models are valid - shard $shard") {
                checkAll(iterations = 10, Arb.dockerCompose()) { dockerCompose ->
                    dockerCompose.validate()
                }
            }
        }
    },
)

private fun Arb.Companion.dockerCompose() = Arb.bind(
    Arb.dockerProjectName().orNull(),
    Arb.services(),
    Arb.volumes(),
) { name, services, volumes ->
    DockerCompose(
        name = name,
        services = services,
        volumes = volumes,
    )
}

private fun Arb.Companion.dockerProjectName() = Arb.pattern("[a-z0-9][a-z0-9_-]*")
