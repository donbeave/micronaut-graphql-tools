package com.example.caller

import com.example.model.Genre
import com.example.model.LibraryFindBookInput
import com.example.model.LibraryFindBookQuery
import com.example.model.LibraryPageQuery
import com.example.model.YearRange
import io.micronaut.graphql.tools.client.InputValue
import io.micronaut.json.JsonMapper

object BuilderKotlinCaller {

    @JvmStatic
    fun encode(mapper: JsonMapper, genre: Genre, tags: List<String>, year: Int): String {
        val request = LibraryFindBookQuery.builder()
            .input(LibraryFindBookInput.builder().genre(genre).tags(tags).year(year).build()).build()
        return String(request.encodeRequest(mapper), Charsets.UTF_8)
    }

    @JvmStatic
    fun explicitNull(mapper: JsonMapper, genre: Genre): String {
        val request = LibraryFindBookQuery.builder()
            .input(LibraryFindBookInput.builder().genre(genre).tags(null).year(null).build()).build()
        return String(request.encodeRequest(mapper), Charsets.UTF_8)
    }

    @JvmStatic
    fun states(mapper: JsonMapper, genre: Genre, year: InputValue<Int>, tags: InputValue<List<String>>): String {
        val request = LibraryFindBookQuery.builder()
            .input(LibraryFindBookInput.builder().genre(genre).yearInput(year).tagsInput(tags).build()).build()
        return String(request.encodeRequest(mapper), Charsets.UTF_8)
    }

    @JvmStatic
    fun nested(mapper: JsonMapper, genre: Genre): String {
        val request = LibraryFindBookQuery.builder()
            .input(
                LibraryFindBookInput.builder().genre(genre)
                    .range(YearRange.builder().from(1).to(null).build())
                    .ranges(listOf(YearRange.builder().from(2).to(3).note("n").build(), YearRange.builder().from(4).note(null).build()))
                    .build()
            )
            .build()
        return String(request.encodeRequest(mapper), Charsets.UTF_8)
    }

    @JvmStatic
    fun page(mapper: JsonMapper, size: Boolean, nullSize: Boolean): String {
        val builder = LibraryPageQuery.builder()
        if (size) {
            builder.size(if (nullSize) null else 7)
        }
        return String(builder.build().encodeRequest(mapper), Charsets.UTF_8)
    }
}
