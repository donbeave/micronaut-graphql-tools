package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('Property')
    List<PropertyHit> property()

    @GraphQLOperation('Names')
    List<NamesHit> names()

    @GraphQLOperation('Book')
    BookDto book()

    @GraphQLOperation('TypeName')
    List<TypeNameDto> typeName()

    @GraphQLOperation('Node')
    NodeHit node()

    @GraphQLOperation('Fallback')
    List<FallbackHit> fallback()
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = '__typename', defaultImpl = PropertyOther)
@JsonSubTypes([@JsonSubTypes.Type(value = PropertyBook, name = 'Book')])
interface PropertyHit {
}

class PropertyBook implements PropertyHit {
    String title
}

class PropertyOther implements PropertyHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = NamesOther)
@JsonSubTypes([@JsonSubTypes.Type(value = NamesBook, names = ['Book', 'Novel'])])
interface NamesHit {
}

class NamesBook implements NamesHit {
    String title
}

class NamesOther implements NamesHit {
    String label
}

class BookDto {
    String title
}

class TypeNameDto {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = NodeOther)
@JsonSubTypes([
    @JsonSubTypes.Type(value = BookNodeResult, name = 'BookNode'),
    @JsonSubTypes.Type(value = MagazineNodeResult, name = 'MagazineNode')
])
interface NodeHit {
}

class BookNodeResult implements NodeHit {
    String id
}

class MagazineNodeResult implements NodeHit {
    String id
}

class NodeOther implements NodeHit {
    String id
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = FallbackOther)
@JsonSubTypes([
    @JsonSubTypes.Type(value = FallbackBook, name = 'Book'),
    @JsonSubTypes.Type(value = FallbackMagazine, name = 'Magazine')
])
interface FallbackHit {
}

class FallbackBook implements FallbackHit {
    String title
}

class FallbackMagazine implements FallbackHit {
    int issue
}

@JsonTypeName('Other')
class FallbackOther implements FallbackHit {
    String label
}
