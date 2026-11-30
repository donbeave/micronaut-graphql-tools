package com.example.model

import io.micronaut.core.`annotation`.Introspected
import java.util.Objects
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.collections.List

/**
 * A thing for sale.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public class Product : Node, Named, SearchResult {
    override lateinit var id: String

    override lateinit var name: String

    override var nickname: String? = null

    override lateinit var children: List<Node>

    override var oldName: String? = null

    override var count: Int = 0

    public var price: Double = 0.0

    public var inStock: Boolean = false

    public var color: Color? = null

    public var tags: List<String>? = null

    public var matrix: List<List<Int?>>? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Product) {
            return false
        }
        return id == other.id && name == other.name && nickname == other.nickname && children == other.children && oldName == other.oldName && count == other.count && price == other.price && inStock == other.inStock && color == other.color && tags == other.tags && matrix == other.matrix
    }

    override fun hashCode(): Int {
        return Objects.hash(id, name, nickname, children, oldName, count, price, inStock, color, tags, matrix)
    }

    override fun toString(): String {
        return "Product{" + "id=" + id + ", name=" + name + ", nickname=" + nickname + ", children=" + children + ", oldName=" + oldName + ", count=" + count + ", price=" + price + ", inStock=" + inStock + ", color=" + color + ", tags=" + tags + ", matrix=" + matrix + "}"
    }
}
