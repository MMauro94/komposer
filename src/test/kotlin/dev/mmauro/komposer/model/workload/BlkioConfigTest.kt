package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import me.saket.bytesize.binaryBytes
import kotlin.io.path.Path

private const val MAX_BPS = 1L shl 32
private const val MAX_IOPS = 100_000L

fun Arb.Companion.blkioConfig() = arbitrary {
    BlkioConfig(
        weight = Arb.blkioWeight().orNull().bind(),
        weightDevice = Arb.list(Arb.weightDevice(), 0..3).orNull().bind(),
        deviceReadBps = Arb.list(Arb.bpsLimit(), 0..3).orNull().bind(),
        deviceWriteBps = Arb.list(Arb.bpsLimit(), 0..3).orNull().bind(),
        deviceReadIops = Arb.list(Arb.iopsLimit(), 0..3).orNull().bind(),
        deviceWriteIops = Arb.list(Arb.iopsLimit(), 0..3).orNull().bind(),
    )
}

private fun Arb.Companion.blkioWeight() = Arb.int(BlkioWeight.MIN_VALUE..BlkioWeight.MAX_VALUE).map { BlkioWeight(it) }

private fun Arb.Companion.blockDevice() = Arb.element("/dev/sda", "/dev/sdb", "/dev/nvme0n1", "/dev/vda").map { Path(it) }

private fun Arb.Companion.weightDevice() = arbitrary {
    BlkioConfig.WeightDevice(Arb.blockDevice().bind(), Arb.blkioWeight().bind())
}

private fun Arb.Companion.bpsLimit() = arbitrary {
    BlkioConfig.BpsLimit(Arb.blockDevice().bind(), Arb.long(1L..MAX_BPS).bind().binaryBytes)
}

private fun Arb.Companion.iopsLimit() = arbitrary {
    BlkioConfig.IopsLimit(Arb.blockDevice().bind(), Arb.long(1L..MAX_IOPS).bind())
}
