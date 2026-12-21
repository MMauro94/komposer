package dev.mmauro.komposer.model.workload

import kotlinx.serialization.Serializable

@Serializable
@JvmInline
public value class Percent(public val value: Int) {
    init {
        require(value in MIN_VALUE..MAX_VALUE) { "percent must be in $MIN_VALUE..$MAX_VALUE" }
    }

    public companion object {
        public const val MIN_VALUE: Int = 0
        public const val MAX_VALUE: Int = 100
    }
}
