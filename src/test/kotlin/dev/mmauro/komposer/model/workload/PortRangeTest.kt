package dev.mmauro.komposer.model.workload

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.checkAll

class PortRangeTest : FunSpec(
    {
        test("ranges ending before they start are rejected") {
            checkAll(Arb.port(), Arb.port()) { a, b ->
                if (a != b) {
                    shouldThrow<IllegalArgumentException> { PortRange(maxOf(a, b), minOf(a, b)) }
                }
            }
        }

        test("ranges starting before or at their end are accepted") {
            checkAll(Arb.port(), Arb.port()) { a, b ->
                shouldNotThrowAny { PortRange(minOf(a, b), maxOf(a, b)) }
            }
        }
    },
)

const val MAX_PORT_RANGE_SIZE = 10

fun Arb.Companion.portRange(size: Int) = arbitrary {
    val start = Arb.port(max = Port((Port.MAX_VALUE - size.toUInt()).toUShort())).bind()
    PortRange(start, Port((start.value + size.toUInt()).toUShort()))
}
