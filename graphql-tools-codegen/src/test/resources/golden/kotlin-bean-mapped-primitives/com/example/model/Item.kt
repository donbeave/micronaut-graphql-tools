package com.example.model

import io.micronaut.core.`annotation`.Introspected
import java.util.Objects
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public class Item {
    public var other: Item? = null

    public var balance: Long = 0L

    public var ratio: Double = 0.0

    public var count: Int = 0

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Item) {
            return false
        }
        return Objects.equals(this.other, other.other) && Objects.equals(this.balance, other.balance) && Objects.equals(this.ratio, other.ratio) && Objects.equals(this.count, other.count)
    }

    override fun hashCode(): Int {
        return Objects.hash(other, balance, ratio, count)
    }

    override fun toString(): String {
        return "Item{" + "other=" + other + ", balance=" + balance + ", ratio=" + ratio + ", count=" + count + "}"
    }
}
