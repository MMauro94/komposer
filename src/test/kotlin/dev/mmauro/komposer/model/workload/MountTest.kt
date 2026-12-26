package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.relativePath
import dev.mmauro.komposer.model.volume.volumeKey
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import me.saket.bytesize.binaryBytes
import kotlin.io.path.Path

private const val MAX_TMPFS_SIZE = 1L shl 30

/** Mounts with unique targets. Volume mounts only reference volumes in [ComposeArbsContext.volumeKeys]. */
context(context: ComposeArbsContext)
fun Arb.Companion.mounts(): Arb<List<Mount>> {
    val choices = listOfNotNull<Arb<Mount>>(
        Arb.bindMount(),
        if (context.volumeKeys.isEmpty()) null else Arb.volumeMount(context.volumeKeys),
        Arb.imageMount(),
        Arb.clusterMount(),
        Arb.npipeMount(),
        Arb.tmpfsMount(),
    )
    return Arb.list(Arb.choice(choices), 0..5).map { mounts -> mounts.distinctBy { it.target } }
}

private fun Arb.Companion.bindMount() = arbitrary {
    val readOnly = Arb.boolean().orNull().bind()
    // writable and readonly recursive modes need a read-only mount
    val recursiveModes = if (readOnly == true) {
        BindMount.RecursiveMode.entries
    } else {
        listOf(BindMount.RecursiveMode.ENABLED, BindMount.RecursiveMode.DISABLED)
    }
    BindMount(
        source = Arb.absolutePath().bind(),
        target = Arb.absolutePath().bind(),
        readOnly = readOnly,
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
        options = arbitrary {
            BindMount.BindOptions(
                propagation = Arb.enum<BindMount.PropagationMode>().orNull().bind(),
                createHostPath = Arb.boolean().orNull().bind(),
                recursive = Arb.element(recursiveModes).orNull().bind(),
                selinux = Arb.enum<BindMount.SelinuxRelabel>().orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.volumeMount(volumeKeys: List<String>) = arbitrary {
    VolumeMount(
        volumeName = Arb.element(volumeKeys).bind(),
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
        options = arbitrary {
            VolumeMount.VolumeOptions(
                labels = Arb.labels().orNull().bind(),
                nocopy = Arb.boolean().orNull().bind(),
                subpath = Arb.relativePath().orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.imageMount() = arbitrary {
    ImageMount(
        image = Arb.imageReference().bind(),
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
        options = arbitrary {
            ImageMount.ImageOptions(
                subpath = Arb.relativePath().orNull().bind(),
            )
        }.orNull().bind(),
    )
}

private fun Arb.Companion.clusterMount() = arbitrary {
    ClusterMount(
        volumeName = Arb.choice(Arb.volumeKey(), Arb.volumeKey().map { "group:$it" }).bind(),
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
    )
}

private fun Arb.Companion.npipeMount() = arbitrary {
    NpipeMount(
        source = Arb.pipePath().bind(),
        target = Arb.pipePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
    )
}

private fun Arb.Companion.pipePath() = Arb.pattern("[a-z][a-z0-9_]{0,15}").map { Path("""\\.\pipe\$it""") }

private fun Arb.Companion.tmpfsMount() = arbitrary {
    TmpfsMount(
        target = Arb.absolutePath().bind(),
        readOnly = Arb.boolean().orNull().bind(),
        consistency = Arb.enum<Mount.Consistency>().orNull().bind(),
        options = arbitrary {
            TmpfsMount.TmpfsOptions(
                size = Arb.long(0L..MAX_TMPFS_SIZE).map { it.binaryBytes }.orNull().bind(),
                mode = Arb.fileMode().orNull().bind(),
            )
        }.orNull().bind(),
    )
}
