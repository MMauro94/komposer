package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.absolutePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.set
import java.nio.file.Path

/** Tmpfs entries with unique paths, none of them in [usedTargets]. */
fun Arb.Companion.tmpfs(usedTargets: Set<Path>): Arb<Set<Tmpfs>> = Arb.set(Arb.tmpfsEntry(), 0..3)
    .map { tmpfs -> tmpfs.distinctBy { it.path }.filter { it.path !in usedTargets }.toSet() }

private fun Arb.Companion.tmpfsEntry() = arbitrary {
    Tmpfs(
        // the short syntax splits the path from the options on ':'
        path = Arb.absolutePath().filter { ':' !in it.toString() }.bind(),
        options = Arb.set(
            Arb.element("rw", "ro", "noexec", "nosuid", "nodev", "size=64m", "mode=1777", "uid=1000", "gid=1000"),
            0..4,
        ).orNull().bind(),
    )
}
