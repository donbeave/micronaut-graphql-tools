package com.example.caller;

import com.example.first.model.Echo;
import com.example.first.model.EchoEcho;
import com.example.first.model.EchoVariables;
import com.example.first.model.ReadingInput;
import com.example.first.model.Store;
import com.example.first.model.StoreStore;
import com.example.first.model.StoreVariables;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.json.JsonMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

public final class ScalarCaller {

    public static EchoEcho echo(JsonMapper mapper, String url, YearMonth month, BigDecimal amount, Long big, Instant moment,
                                List<YearMonth> months) throws Exception {
        return send(mapper, url, new Echo(new EchoVariables(month, amount, big, moment, InputValue.of(months))));
    }

    public static StoreStore store(JsonMapper mapper, String url, YearMonth month, Long big) throws Exception {
        ReadingInput input = new ReadingInput(InputValue.of(month), InputValue.of(big), InputValue.omitted());
        return send(mapper, url, new Store(new StoreVariables(input)));
    }

    private static <V, R> R send(JsonMapper mapper, String url, OperationDescriptor<V, R> operation) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(operation.encodeRequest(mapper))).build();
        HttpResponse<String> reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        return operation.decodeResponse(mapper, reply.body()).dataOrThrow();
    }

    private ScalarCaller() {
    }
}
