package com.example.caller;

import com.example.model.Genre;
import com.example.model.LibraryFindBookInput;
import com.example.model.LibraryFindBookQuery;
import com.example.model.LibraryPageQuery;
import com.example.model.YearRange;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.json.JsonMapper;

import java.util.List;

public final class BuilderJavaCaller {

    public static String encode(JsonMapper mapper, Genre genre, List<String> tags, Integer year) throws Exception {
        LibraryFindBookQuery request = LibraryFindBookQuery.builder()
                .input(LibraryFindBookInput.builder().genre(genre).tags(tags).year(year).build()).build();
        return new String(request.encodeRequest(mapper), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String explicitNull(JsonMapper mapper, Genre genre) throws Exception {
        LibraryFindBookQuery request = LibraryFindBookQuery.builder()
                .input(LibraryFindBookInput.builder().genre(genre).tags(null).year(null).build()).build();
        return new String(request.encodeRequest(mapper), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String states(JsonMapper mapper, Genre genre, InputValue<Integer> year, InputValue<List<String>> tags) throws Exception {
        LibraryFindBookQuery request = LibraryFindBookQuery.builder()
                .input(LibraryFindBookInput.builder().genre(genre).yearInput(year).tagsInput(tags).build()).build();
        return new String(request.encodeRequest(mapper), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String nested(JsonMapper mapper, Genre genre) throws Exception {
        LibraryFindBookQuery request = LibraryFindBookQuery.builder()
                .input(LibraryFindBookInput.builder().genre(genre)
                        .range(YearRange.builder().from(1).to(null).build())
                        .ranges(List.of(YearRange.builder().from(2).to(3).note("n").build(), YearRange.builder().from(4).note(null).build()))
                        .build())
                .build();
        return new String(request.encodeRequest(mapper), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String page(JsonMapper mapper, boolean size, boolean nullSize) throws Exception {
        LibraryPageQuery.Builder builder = LibraryPageQuery.builder();
        if (size) {
            builder.size(nullSize ? null : 7);
        }
        return new String(builder.build().encodeRequest(mapper), java.nio.charset.StandardCharsets.UTF_8);
    }

    private BuilderJavaCaller() {
    }
}
