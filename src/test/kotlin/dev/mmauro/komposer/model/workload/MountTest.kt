package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.file
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import me.saket.bytesize.binaryBytes
import kotlin.io.path.Path

private const val MAX_TMPFS_SIZE = 1L shl 30
private const val MAX_MODE = 0xFFF

/** Mounts with unique targets. Volume mounts only reference volumes in [ComposeArbsContext.volumeKeys]. */
context(context: ComposeArbsContext)
fun Arb.Companion.mounts(): Arb<List<Mount>> {
    val mount = if (context.volumeKeys.isEmpty()) {
        Arb.choice(Arb.bindMount(), Arb.tmpfsMount())
    } else {
        Arb.choice(Arb.bindMount(), Arb.volumeMount(context.volumeKeys), Arb.tmpfsMount())
    }
    return Arb.list(mount, 0..5).map { mounts -> mounts.distinctBy { it.target } }
}

private fun Arb.Companion.bindMount() = arbitrary {
    BindMount(
        source = Arb.absolutePath().bind(),
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        options = arbitrary {
            BindMount.BindOptions(
                propagation = Arb.enum<BindMount.PropagationMode>().orNull().bind(),
                createHostPath = Arb.boolean().orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.volumeMount(volumeKeys: List<String>) = arbitrary {
    VolumeMount(
        volumeName = Arb.element(volumeKeys).bind(),
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        options = arbitrary {
            VolumeMount.VolumeOptions(
                nocopy = Arb.boolean().orNull().bind(),
                subpath = Arb.relativePath().orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.tmpfsMount() = arbitrary {
    TmpfsMount(
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        options = arbitrary {
            TmpfsMount.TmpfsOptions(
                size = Arb.long(0L..MAX_TMPFS_SIZE).map { it.binaryBytes }.orNull().bind(),
                mode = Arb.int(0..MAX_MODE).map { it.toUShort() }.orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.relativePath() = Arb.file()
    .map { it.path.trimStart('/').replace("$", "$$") }
    .filter { it.isNotEmpty() }
    .map { Path(it) }

private fun Arb.Companion.absolutePath() = Arb.relativePath().map { Path("/").resolve(it) }
