package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.relativePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.set

fun Arb.Companion.develop() = arbitrary {
    Develop(
        watch = Arb.list(Arb.watch(), 0..3).orNull().bind(),
    )
}

private fun Arb.Companion.watch() = arbitrary {
    val action = Arb.enum<Develop.Action>().bind()
    val patterns = Arb.set(Arb.element("*.log", "node_modules/", "**/*.tmp", "src/**"), 0..3)
    Develop.Watch(
        action = action,
        path = Arb.relativePath().bind(),
        exec = if (action == Develop.Action.SYNC_EXEC) Arb.serviceHook().bind() else null,
        ignore = patterns.orNull().bind(),
        include = patterns.orNull().bind(),
        initialSync = Arb.boolean().orNull().bind(),
        target = if (action == Develop.Action.REBUILD) Arb.absolutePath().orNull().bind() else Arb.absolutePath().bind(),
    )
}
