package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.relativePath
import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.pattern

/** Config credential specs only reference configs in [ComposeArbsContext.configKeys]. */
context(context: ComposeArbsContext)
fun Arb.Companion.credentialSpec(): Arb<CredentialSpec> {
    val choices = listOfNotNull<Arb<CredentialSpec>>(
        if (context.configKeys.isEmpty()) null else Arb.element(context.configKeys).map { CredentialSpec.Config(it) },
        Arb.relativePath().map { CredentialSpec.File(it) },
        Arb.pattern("[a-zA-Z0-9_-]{1,20}").map { CredentialSpec.Registry(it) },
    )
    return Arb.choice(choices)
}
