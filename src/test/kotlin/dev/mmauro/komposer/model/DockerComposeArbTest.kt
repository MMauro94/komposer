package dev.mmauro.komposer.model

import dev.mmauro.komposer.DockerCompose
import dev.mmauro.komposer.model.config.configs
import dev.mmauro.komposer.model.job.jobs
import dev.mmauro.komposer.model.model.models
import dev.mmauro.komposer.model.network.networks
import dev.mmauro.komposer.model.secret.secrets
import dev.mmauro.komposer.model.service.services
import dev.mmauro.komposer.model.volume.volumes
import dev.mmauro.komposer.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.concurrency.TestExecutionMode
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.checkAll

class DockerComposeArbTest : FunSpec(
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

private fun Arb.Companion.dockerCompose() = arbitrary {
    val context = Arb.composeArbsContext().bind()
    context(context) {
        DockerCompose(
            // Services may reference these configs, so they can only be omitted when there are none
            configs = if (context.configKeys.isEmpty()) Arb.configs().orNull().bind() else Arb.configs().bind(),
            // Services may reference these models, so they can only be omitted when there are none
            models = if (context.modelKeys.isEmpty()) Arb.models().orNull().bind() else Arb.models().bind(),
            jobs = Arb.jobs().orNull().bind(),
            name = Arb.dockerProjectName().bind(),
            services = Arb.services().bind(),
            // Services may reference these volumes, so they can only be omitted when there are none
            volumes = if (context.volumeKeys.isEmpty()) Arb.volumes().orNull().bind() else Arb.volumes().bind(),
            // Services may reference these networks, so they can only be omitted when there are none
            networks = if (context.networkKeys.isEmpty()) Arb.networks().orNull().bind() else Arb.networks().bind(),
            // Services may reference these secrets, so they can only be omitted when there are none
            secrets = if (context.secretKeys.isEmpty()) Arb.secrets().orNull().bind() else Arb.secrets().bind(),
        )
    }
}

private fun Arb.Companion.dockerProjectName() = Arb.pattern("[a-z0-9][a-z0-9_-]*")
