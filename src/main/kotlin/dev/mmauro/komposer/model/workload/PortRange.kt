package dev.mmauro.komposer.model.workload

public data class PortRange(
    override val start: Port,
    override val endInclusive: Port,
) : ClosedRange<Port> {

    public constructor(port: Port) : this(port, port)

    init {
        require(start <= endInclusive) { "port range must not be empty" }
    }

    public val size: UInt get() = endInclusive.value - start.value + 1u

    override fun toString(): String = if (start == endInclusive) "$start" else "$start-$endInclusive"
}
