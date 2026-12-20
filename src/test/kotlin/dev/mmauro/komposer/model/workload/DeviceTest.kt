package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.absolutePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set

fun Arb.Companion.device(): Arb<Device> = Arb.choice(Arb.deviceBinding(), Arb.cdiDevice())

private fun Arb.Companion.deviceBinding() = arbitrary {
    DeviceBinding(
        hostPath = Arb.devicePath().bind(),
        containerPath = Arb.devicePath().orNull().bind(),
        permissions = Arb.set(Arb.enum<DeviceBinding.CgroupPermission>(), 1..3).orNull().bind(),
    )
}

// ':' is the separator in the short syntax
private fun Arb.Companion.devicePath() = Arb.absolutePath().filter { ':' !in it.toString() }

private fun Arb.Companion.cdiDevice() = arbitrary {
    CdiDevice(
        vendor = Arb.pattern("[a-z]([a-z0-9.-]{0,20}[a-z0-9])?").bind(),
        deviceClass = Arb.pattern("[a-z]([a-z0-9_-]{0,20}[a-z0-9])?").bind(),
        name = Arb.pattern("[a-zA-Z0-9]([a-zA-Z0-9._-]{0,20}[a-zA-Z0-9])?").bind(),
    )
}
