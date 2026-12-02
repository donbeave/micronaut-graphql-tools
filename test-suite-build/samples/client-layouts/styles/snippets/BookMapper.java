/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
// tag::book-mapper[]
package example.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import example.model.SelectedBookQuery;

@Mapper(
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    unmappedSourcePolicy = ReportingPolicy.ERROR
)
interface BookMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = {"__typename", "fragments"})
    @Mapping(
        target = "bookDetailsTitle",
        expression = "java(book.fragments().bookDetails().title())"
    )
    BookView map(SelectedBookQuery.Book book);
}

record BookView(String title, String bookDetailsTitle) {}
// end::book-mapper[]
