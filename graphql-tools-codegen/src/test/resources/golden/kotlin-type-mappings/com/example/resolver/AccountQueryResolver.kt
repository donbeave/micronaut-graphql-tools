package com.example.resolver

import com.example.model.Account
import io.micronaut.graphql.tools.resolver.QueryResolver
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.account.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface AccountQueryResolver : QueryResolver {
    public fun account(id: String, since: Instant?): Account?
}
