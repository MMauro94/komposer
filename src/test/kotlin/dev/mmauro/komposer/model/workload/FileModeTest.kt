package dev.mmauro.komposer.model.workload

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll

class FileModeTest : FunSpec(
    {
        test("modes above 7777 (octal) are rejected") {
            checkAll(Arb.int(FileMode.MAX_VALUE.toInt() + 1..UShort.MAX_VALUE.toInt())) {
                shouldThrow<IllegalArgumentException> { FileMode(it.toUShort()) }
            }
        }

        test("modes up to 7777 (octal) are accepted") {
            checkAll(Arb.int(0..FileMode.MAX_VALUE.toInt())) {
                shouldNotThrowAny { FileMode(it.toUShort()) }
            }
        }

        test("octal constructor") {
            FileMode("1777").value shouldBe 0x3FFu.toUShort()
            FileMode("022").toString() shouldBe "0022"
        }
    },
)

fun Arb.Companion.fileMode() = Arb.int(0..FileMode.MAX_VALUE.toInt()).map { FileMode(it.toUShort()) }
