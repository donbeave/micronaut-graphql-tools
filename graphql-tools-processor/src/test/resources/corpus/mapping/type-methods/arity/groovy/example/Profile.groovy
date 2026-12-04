package example

import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.annotation.GraphQLField
import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
class Profile {

    String alias = 'alias'

    @GraphQLField
    String displayName() {
        return 'display name'
    }

    @GraphQLField
    String handle(String userId, DataFetchingEnvironment env) {
        return 'handle'
    }

    @GraphQLField
    String label(String userId) {
        return 'label'
    }

    @GraphQLField
    String nickname(DataFetchingEnvironment env) {
        return 'nickname'
    }

}
