package com.example;

import com.example.model.Find;
import com.example.model.FindFind;
import com.example.model.ItemInput;
import com.example.model.Save;
import com.example.model.SaveSave;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;
import io.micronaut.graphql.tools.client.annotation.GraphQLVariable;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The declarative client of the operations: one method for each operation, which the annotation processor of the client checks against the schema.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@GraphQLClient
public interface Client {
    /**
     * Runs the query {@code Find}.
     */
    @GraphQLOperation(Find.DOCUMENT)
    @Nullable FindFind find(@GraphQLVariable("case") InputValue<Integer> case_, @GraphQLVariable("OrderId") InputValue<String> orderId);

    /**
     * Runs the mutation {@code Save}.
     */
    @GraphQLOperation(Save.DOCUMENT)
    @Nullable SaveSave save(ItemInput input, @GraphQLVariable("default") InputValue<Boolean> default_);
}
