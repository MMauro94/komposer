package dev.mmauro.komposer.model

import dev.mmauro.komposer.dockerCompose
import dev.mmauro.komposer.model.service.RestartPolicy.UnlessStopped
import dev.mmauro.komposer.model.service.service
import dev.mmauro.komposer.model.workload.DependsOn.Condition.HEALTHY
import dev.mmauro.komposer.model.workload.dependsOn
import dev.mmauro.komposer.model.workload.envFile
import dev.mmauro.komposer.model.workload.environment
import dev.mmauro.komposer.model.workload.imageName
import dev.mmauro.komposer.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempfile

class DockerComposeExamplesTest : FunSpec(
    {
        test("example") {
            val env = tempfile()
            val compose = dockerCompose {
                val db = service("db") {
                    image {
                        name = "postgres"
                        tag = "18"
                    }
                    restart = UnlessStopped
                }

                service("app") {
                    imageName = "service"

                    dependsOn(db) {
                        condition = HEALTHY
                    }
                    envFile(env.toPath())
                    environment("ENV", "value")
                }
            }

            compose.validate()
        }
    },
)
