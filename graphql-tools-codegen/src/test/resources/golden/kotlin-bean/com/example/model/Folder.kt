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
public class Folder : Node, SearchResult {
    override lateinit var id: String

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Folder) {
            return false
        }
        return Objects.equals(this.id, other.id)
    }

    override fun hashCode(): Int {
        return Objects.hash(id)
    }

    override fun toString(): String {
        return "Folder{" + "id=" + id + "}"
    }
}
