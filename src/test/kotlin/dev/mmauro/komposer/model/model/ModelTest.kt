package dev.mmauro.komposer.model.model

import dev.mmauro.komposer.model.ComposeArbsContext
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

private const val MAX_CONTEXT_SIZE = 131_072

context(context: ComposeArbsContext)
fun Arb.Companion.models() = arbitrary {
    context.modelKeys.map { key -> model(key).bind() }
}

private fun Arb.Companion.model(key: String) = arbitrary {
    Model(
        key = key,
        model = Arb.element("ai/smollm2", "ai/llama3.2:1B-Q8_0", "hf.co/bartowski/model-GGUF").bind(),
        contextSize = Arb.int(1..MAX_CONTEXT_SIZE).orNull().bind(),
        name = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9._-]*").orNull().bind(),
        runtimeFlags = Arb.list(Arb.element("--temp", "0.2", "--verbose", "--threads", "4"), 0..4).orNull().bind(),
    )
}

fun Arb.Companion.modelKey() = Arb.pattern("[a-zA-Z0-9._-]+")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
