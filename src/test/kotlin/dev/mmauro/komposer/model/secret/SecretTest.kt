package dev.mmauro.komposer.model.secret

import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.relativePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

context(context: ComposeArbsContext)
fun Arb.Companion.secrets() = arbitrary {
    context.secretKeys.map { key -> secret(key).bind() }
}

private fun Arb.Companion.secret(key: String) = arbitrary {
    val external = Arb.boolean().bind()
    val fromFile = Arb.boolean().bind()
    Secret(
        key = key,
        driver = Arb.element("vault", "secrets-store").orNull().bind(),
        driverOpts = Arb.driverOpts().orNull().bind(),
        environment = if (external || fromFile) null else Arb.pattern("[A-Z_][A-Z0-9_]{0,15}").bind(),
        external = if (external) true else Arb.element(false, null).bind(),
        file = if (!external && fromFile) Arb.relativePath().bind() else null,
        labels = Arb.labels().orNull().bind(),
        name = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9._-]*").orNull().bind(),
        templateDriver = Arb.element("golang").orNull().bind(),
    )
}

fun Arb.Companion.secretKey() = Arb.pattern("[a-zA-Z0-9._-]+")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
