package dev.mmauro.komposer

import dev.mmauro.komposer.model.DockerCompose
import io.kotest.assertions.withClue
import io.kotest.core.TestConfiguration
import io.kotest.engine.spec.tempfile
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.io.path.writeText

context(testConfig: TestConfiguration)
suspend fun DockerCompose.validate() {
    val file = testConfig.tempfile().toPath().toAbsolutePath()
    val serialized = serialize()
    file.writeText(serialized)

    val process = withContext(Dispatchers.IO) {
        ProcessBuilder(
            "docker",
            "compose",
            "-f",
            file.toString(),
            // services with profiles are left out unless their profile is active
            "--profile",
            "*",
            "config",
            "--quiet",
        )
            .redirectErrorStream(true)
            .start()
    }

    val output = process.inputStream.bufferedReader().readText()

    withClue("Docker file: $serialized") {
        withClue("Docker Compose output:\n$output") {
            withContext(Dispatchers.IO) { process.waitFor() } shouldBe 0
        }
    }
}
