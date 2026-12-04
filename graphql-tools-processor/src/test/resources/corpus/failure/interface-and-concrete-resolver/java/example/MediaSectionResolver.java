package example;

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(MediaSection.class)
public class MediaSectionResolver {
    public String summary(MediaSection section) {
        return "media " + section.getTitle();
    }
}
