package dev.mmauro.komposer.model

import io.kotest.property.Arb
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.file
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.string
import kotlin.io.path.Path

fun Arb.Companion.dockerComposeEscapedString(minLength: Int = 0): Arb<String> =
    Arb.string(minSize = minLength).map { it.replace("$", "$$") }

fun Arb.Companion.relativePath() = Arb.file()
    .map { it.path.trimStart('/').replace("$", "$$") }
    .filter { it.isNotEmpty() }
    .map { Path(it) }

fun Arb.Companion.absolutePath() = Arb.relativePath().map { Path("/").resolve(it) }

/** Always null when [forceNull] is set, otherwise like [orNull]. */
fun <T : Any> Arb<T>.orNull(forceNull: Boolean): Arb<T?> = if (forceNull) Arb.constant(null) else orNull()
