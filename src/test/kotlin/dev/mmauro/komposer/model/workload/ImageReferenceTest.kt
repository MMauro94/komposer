package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.imageReference(withDigest: Boolean = true) = arbitrary {
    ImageReference(
        name = Arb.imageName().bind(),
        registry = Arb.registry().orNull(0.3).bind(),
        tag = Arb.imageTag().orNull(0.5).bind(),
        digest = if (withDigest) Arb.digest().orNull(0.7).bind() else null,
    )
}

private fun Arb.Companion.imageName() = Arb.list(Arb.pattern("[a-z0-9]+"), range = 1..3).map { it.joinToString("/") }

private fun Arb.Companion.registry() = Arb.element(
    "docker.io",
    "ghcr.io",
    "quay.io",
    "registry.example.com",
    "localhost:5000",
    "registry.example.com:5000",
    "127.0.0.1",
    "192.168.0.1:1234",
)

private fun Arb.Companion.digest() = Arb.pattern("sha256:[0-9a-f]{64}")

private fun Arb.Companion.imageTag() = Arb.pattern("[a-zA-Z0-9_][a-zA-Z0-9_.-]{0,20}")
