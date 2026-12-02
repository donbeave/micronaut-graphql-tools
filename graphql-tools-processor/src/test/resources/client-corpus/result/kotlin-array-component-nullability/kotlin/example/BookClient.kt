package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query NonNullElements { labels }")
    fun nonNullElements(): Array<String>

    @GraphQLOperation("query NullableElements { labels }")
    fun nullableElements(): Array<String?>

    @GraphQLOperation("query NullableArray { nonNullLabels }")
    fun nullableArray(): Array<String>?

    @GraphQLOperation("query OmittedNonNullArray { labels @include(if: false) }")
    fun omittedNonNullArray(): Array<String>

    @GraphQLOperation("query OmittedNullableArray { labels @include(if: false) }")
    fun omittedNullableArray(): Array<String>?
}
