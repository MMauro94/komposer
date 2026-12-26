package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.relativePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.file
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set
import me.saket.bytesize.binaryBytes

private const val MAX_SHM_SIZE = 1L shl 30
private const val NAME_PATTERN = "[a-zA-Z][a-zA-Z0-9_-]{0,15}"

val BUILD_PLATFORMS = listOf("linux/amd64", "linux/arm64", "linux/arm/v7")

@Suppress("LongMethod")
context(context: ComposeArbsContext)
fun Arb.Companion.build() = arbitrary {
    val inlineDockerfile = Arb.boolean().bind()
    Build(
        // service:x contexts are left out, since they need x to have a build section
        additionalContexts = Arb.map(
            Arb.pattern(NAME_PATTERN),
            Arb.element("./other", "../shared", "https://github.com/user/repo.git", "docker-image://alpine:3"),
            maxSize = 3,
        ).orNull().bind(),
        args = Arb.map(Arb.pattern(NAME_PATTERN), Arb.dockerComposeEscapedString().orNull(), maxSize = 3).orNull().bind(),
        cacheFrom = Arb.list(Arb.element("type=registry,ref=user/app:cache", "type=local,src=/tmp/cache"), 0..2).orNull().bind(),
        cacheTo = Arb.list(Arb.element("type=inline", "type=local,dest=/tmp/cache"), 0..2).orNull().bind(),
        context = Arb.context().orNull(0.2).bind(),
        dockerfile = if (inlineDockerfile) null else Arb.relativePath().orNull().bind(),
        dockerfileInline = if (inlineDockerfile) Arb.element("FROM alpine", "FROM alpine\nRUN echo hi").orNull().bind() else null,
        entitlements = Arb.list(Arb.element("network.host", "security.insecure"), 0..2).orNull().bind(),
        extraHosts = Arb.extraHosts().orNull().bind(),
        isolation = Arb.enum<Isolation>().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
        network = Arb.element("host", "none", "default").orNull().bind(),
        noCache = Arb.boolean().orNull().bind(),
        noCacheFilter = Arb.set(Arb.pattern(NAME_PATTERN), 0..3).orNull().bind(),
        platforms = Arb.list(Arb.element(BUILD_PLATFORMS), 1..3).orNull().bind(),
        privileged = Arb.boolean().orNull().bind(),
        provenance = Arb.element("true", "false", "mode=min", "mode=max").orNull().bind(),
        pull = Arb.boolean().orNull().bind(),
        sbom = Arb.element("true", "false").orNull().bind(),
        secrets = Arb.serviceSecrets().orNull().bind(),
        shmSize = Arb.long(0L..MAX_SHM_SIZE).map { it.binaryBytes }.orNull().bind(),
        ssh = Arb.ssh().orNull().bind(),
        // tags name a new image, so they can't have a digest
        tags = Arb.list(Arb.imageReference(withDigest = false), range = 0..10).orNull(0.3).bind(),
        target = Arb.pattern(NAME_PATTERN).orNull().bind(),
        ulimits = Arb.ulimits().orNull().bind(),
    )
}

private fun Arb.Companion.context() = Arb.choice(
    Arb.file().map { it.toString().replace("$", "$$") },
    Arb.domain().map { "https://$it/repo.git" },
)

/** Only the `default` key can be written without a path. */
private fun Arb.Companion.ssh() = arbitrary {
    val path = Arb.element("/run/ssh-agent.sock", "~/.ssh/id_ed25519")
    val default = Arb.boolean().bind()
    val keys = Arb.map(Arb.pattern(NAME_PATTERN).filter { it != "default" }, path, maxSize = 2).bind()
    if (default) keys + ("default" to path.orNull().bind()) else keys
}
