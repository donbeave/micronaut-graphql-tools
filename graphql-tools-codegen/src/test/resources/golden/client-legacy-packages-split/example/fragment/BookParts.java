package example.fragment;

import example.type.Genre;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
public interface BookParts {
    String id();

    String title();

    Genre genre();
}
