package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("Property")
    fun property(): List<PropertyHit>

    @GraphQLOperation("Names")
    fun names(): List<NamesHit>

    @GraphQLOperation("Book")
    fun book(): BookDto

    @GraphQLOperation("TypeName")
    fun typeName(): List<TypeNameDto>

    @GraphQLOperation("Node")
    fun node(): NodeHit

    @GraphQLOperation("Fallback")
    fun fallback(): List<FallbackHit>
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "__typename", defaultImpl = PropertyOther::class)
@JsonSubTypes(JsonSubTypes.Type(value = PropertyBook::class, name = "Book"))
interface PropertyHit

data class PropertyBook(val title: String) : PropertyHit

class PropertyOther : PropertyHit

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = NamesOther::class)
@JsonSubTypes(JsonSubTypes.Type(value = NamesBook::class, names = ["Book", "Novel"]))
interface NamesHit

data class NamesBook(val title: String) : NamesHit

data class NamesOther(val label: String) : NamesHit

data class BookDto(val title: String)

class TypeNameDto

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = NodeOther::class)
@JsonSubTypes(
    JsonSubTypes.Type(value = BookNodeResult::class, name = "BookNode"),
    JsonSubTypes.Type(value = MagazineNodeResult::class, name = "MagazineNode")
)
interface NodeHit

data class BookNodeResult(val id: String) : NodeHit

data class MagazineNodeResult(val id: String) : NodeHit

data class NodeOther(val id: String) : NodeHit

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = FallbackOther::class)
@JsonSubTypes(
    JsonSubTypes.Type(value = FallbackBook::class, name = "Book"),
    JsonSubTypes.Type(value = FallbackMagazine::class, name = "Magazine")
)
interface FallbackHit

data class FallbackBook(val title: String) : FallbackHit

data class FallbackMagazine(val issue: Int) : FallbackHit

@JsonTypeName("Other")
data class FallbackOther(val label: String) : FallbackHit
