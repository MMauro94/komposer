package dev.mmauro.komposer

import dev.mmauro.komposer.model.service.ImageReference
import io.kotest.core.spec.style.FunSpec

class Test : FunSpec(
    {
        test("asd") {
            dockerCompose {
                service("name") {
                    image = ImageReference.github("asd")
                }
                volume("vvv") {}
            }.validate()
        }
    },
)
