package com.example.model

import io.micronaut.core.`annotation`.Introspected
import java.util.Objects
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Boolean
import kotlin.Int
import kotlin.String

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public class Review {
    public var stars: Int = 0

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Review) {
            return false
        }
        return Objects.equals(this.stars, other.stars)
    }

    override fun hashCode(): Int {
        return Objects.hash(stars)
    }

    override fun toString(): String {
        return "Review{" + "stars=" + stars + "}"
    }
}
