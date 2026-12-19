package dev.mmauro.komposer.model.workload

data class PortRange(
    override val start: Port,
    override val endInclusive: Port,
) : ClosedRange<Port> {

    constructor(port: Port) : this(port, port)

    init {
        require(start <= endInclusive) { "port range must not be empty" }
    }

    val size: UInt get() = endInclusive.value - start.value + 1u

    override fun toString() = if (start == endInclusive) "$start" else "$start-$endInclusive"
}
