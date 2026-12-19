package dev.mmauro.komposer.model.workload

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.property.Arb
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.uInt
import io.kotest.property.checkAll

class PortTest : FunSpec(
    {
        test("port 0 is rejected") {
            shouldThrow<IllegalArgumentException> { Port(0u) }
        }

        test("ports from 1 to 65535 are accepted") {
            checkAll(Arb.uInt(Port.MIN_VALUE.toUInt()..Port.MAX_VALUE.toUInt())) {
                shouldNotThrowAny { Port(it.toUShort()) }
            }
        }
    },
)

fun Arb.Companion.port(max: Port = Port(Port.MAX_VALUE)) =
    Arb.uInt(Port.MIN_VALUE.toUInt()..max.value.toUInt()).map { Port(it.toUShort()) }
