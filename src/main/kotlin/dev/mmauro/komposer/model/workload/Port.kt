package dev.mmauro.komposer.model.workload

import kotlinx.serialization.Serializable

@Serializable
@JvmInline
public value class Port(public val value: UShort) : Comparable<Port> {

    init {
        require(value >= MIN_VALUE) { "port must be at least $MIN_VALUE" }
    }

    override fun compareTo(other: Port): Int = value.compareTo(other.value)

    override fun toString(): String = value.toString()

    public companion object {
        public const val MIN_VALUE: UShort = 1u
        public const val MAX_VALUE: UShort = UShort.MAX_VALUE
    }
}
