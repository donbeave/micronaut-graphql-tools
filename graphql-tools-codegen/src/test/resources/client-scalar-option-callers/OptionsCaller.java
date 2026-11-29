package com.example.caller;

import com.example.codec.Rgb;
import com.example.options.model.Item;
import com.example.options.model.ItemItem;
import com.example.options.model.ItemVariables;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public final class OptionsCaller {

    public static ItemItem item(JsonMapper mapper, String url, Rgb color, Object blob, List<Rgb> colors) throws Exception {
        return send(mapper, url, new Item(new ItemVariables(color, InputValue.of(blob), InputValue.of(colors))));
    }

    private static <V, R> R send(JsonMapper mapper, String url, OperationDescriptor<V, R> operation) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(operation.encodeRequest(mapper))).build();
        HttpResponse<String> reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        return operation.decodeResponse(mapper, reply.body()).dataOrThrow();
    }

    private OptionsCaller() {
    }
}
