package dev.mmauro.komposer.model.workload

@JvmInline
value class Port(val value: UShort) : Comparable<Port> {

    init {
        require(value >= MIN_VALUE) { "port must be at least $MIN_VALUE" }
    }

    override fun compareTo(other: Port) = value.compareTo(other.value)

    override fun toString() = value.toString()

    companion object {
        const val MIN_VALUE: UShort = 1u
        const val MAX_VALUE: UShort = UShort.MAX_VALUE
    }
}
