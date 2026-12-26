package dev.mmauro.komposer.model

import dev.mmauro.komposer.dockerCompose
import dev.mmauro.komposer.model.service.RestartPolicy.UnlessStopped
import dev.mmauro.komposer.model.service.service
import dev.mmauro.komposer.model.volume.volume
import dev.mmauro.komposer.model.workload.BindMount
import dev.mmauro.komposer.model.workload.DependsOn.Condition.HEALTHY
import dev.mmauro.komposer.model.workload.EnvFile
import dev.mmauro.komposer.model.workload.Extends
import dev.mmauro.komposer.model.workload.VolumeMount
import dev.mmauro.komposer.model.workload.bindMount
import dev.mmauro.komposer.model.workload.dependsOn
import dev.mmauro.komposer.model.workload.envFile
import dev.mmauro.komposer.model.workload.environment
import dev.mmauro.komposer.model.workload.imageName
import dev.mmauro.komposer.model.workload.mount
import dev.mmauro.komposer.model.workload.volumeMount
import dev.mmauro.komposer.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempfile
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeSingle
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.writeText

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

                    bindMount(source = Path("/path/on/host"), target = Path("/path/in/container"))
                }

                val dataVolume = volume("data") { name = "app_data" }
                service("app") {
                    imageName = "service"

                    dependsOn(db) {
                        condition = HEALTHY
                    }
                    envFile(env.toPath())
                    environment("ENV", "value")

                    dataVolume.mount {
                        target = Path("/data")
                    }
                }
            }

            compose.validate()

            compose.services shouldHaveSize 2
            compose.services.first() should {
                it.key shouldBe "db"
                it.image.shouldNotBeNull().toString() shouldBe "postgres:18"
                it.volumes.shouldNotBeNull().shouldBeSingle().shouldBeInstanceOf<BindMount>()
            }

            compose.services.last() should {
                it.key shouldBe "app"
                it.environment shouldBe mapOf("ENV" to "value")
                it.volumes.shouldNotBeNull().shouldBeSingle().shouldBeInstanceOf<VolumeMount>()
            }
        }

        // extends merges another service into this one, so it's tested here instead of with arbitrary services,
        // where the merged fields could clash
        test("extends") {
            val compose = dockerCompose {
                val base = service("base") { imageName = "alpine" }
                service("app") { extends = Extends(base) }
            }

            compose.validate()
        }

        // env files must exist, so they are tested here instead of with arbitrary services
        test("env_file format") {
            val env = tempfile().toPath()
            val compose = dockerCompose {
                service("app") {
                    imageName = "alpine"
                    envFile {
                        path = env
                        format = EnvFile.Format.RAW
                    }
                }
            }

            compose.validate()
        }

        // included files must exist, so include is tested here instead of with arbitrary models
        test("include") {
            val included = tempfile(suffix = ".yaml").toPath()
            included.writeText(
                """
                    services:
                      other:
                        image: alpine
                """.trimIndent(),
            )
            val env = tempfile().toPath()
            val compose = dockerCompose {
                include {
                    path = setOf(included)
                    envFile = setOf(env)
                    projectDirectory = included.parent
                }
                service("app") { imageName = "alpine" }
            }

            compose.validate()
        }
    },
)
