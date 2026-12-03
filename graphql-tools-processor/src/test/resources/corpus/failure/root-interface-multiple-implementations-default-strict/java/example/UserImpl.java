package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(User.class)
public class UserImpl implements User {
}
