package com.example.resolver;

import com.example.model.Document;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.documents.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface DocumentsQueryResolver extends QueryResolver {
    List<Document> documents();
}
