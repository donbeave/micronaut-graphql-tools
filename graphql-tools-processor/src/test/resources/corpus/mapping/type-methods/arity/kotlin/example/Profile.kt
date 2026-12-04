package example

import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.annotation.GraphQLField
import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
class Profile {

    val alias: String = "alias"

    @GraphQLField
    fun displayName(): String = "display name"

    @GraphQLField
    fun handle(userId: String, env: DataFetchingEnvironment): String = "handle"

    @GraphQLField
    fun label(userId: String): String = "label"

    @GraphQLField
    fun nickname(env: DataFetchingEnvironment): String = "nickname"

}
