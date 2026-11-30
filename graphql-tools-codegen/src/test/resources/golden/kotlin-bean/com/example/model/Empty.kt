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
public class Empty {
    public var note: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Empty) {
            return false
        }
        return Objects.equals(this.note, other.note)
    }

    override fun hashCode(): Int {
        return Objects.hash(note)
    }

    override fun toString(): String {
        return "Empty{" + "note=" + note + "}"
    }
}
