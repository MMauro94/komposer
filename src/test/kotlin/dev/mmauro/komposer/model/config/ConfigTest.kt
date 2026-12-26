package dev.mmauro.komposer.model.config

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.relativePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

context(context: ComposeArbsContext)
fun Arb.Companion.configs() = arbitrary {
    context.configKeys.map { key -> config(key).bind() }
}

private enum class ConfigSource { CONTENT, ENVIRONMENT, FILE }

private fun Arb.Companion.config(key: String) = arbitrary {
    val external = Arb.boolean().bind()
    val source = if (external) null else Arb.enum<ConfigSource>().bind()
    Config(
        key = key,
        content = if (source == ConfigSource.CONTENT) Arb.dockerComposeEscapedString().bind() else null,
        environment = if (source == ConfigSource.ENVIRONMENT) Arb.pattern("[A-Z_][A-Z0-9_]{0,15}").bind() else null,
        external = if (external) true else Arb.element(false, null).bind(),
        file = if (source == ConfigSource.FILE) Arb.relativePath().bind() else null,
        labels = Arb.labels().orNull().bind(),
        name = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9._-]*").orNull().bind(),
        templateDriver = Arb.element("golang").orNull().bind(),
    )
}

fun Arb.Companion.configKey() = Arb.pattern("[a-zA-Z0-9._-]+")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
