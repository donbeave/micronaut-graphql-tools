package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("AbstractBook")
    fun abstractBook(): AbstractBook

    @GraphQLOperation("ConcreteUnionBranch")
    fun concreteUnionBranch(): List<ConcreteUnionResult>

    @GraphQLOperation("Fallback")
    fun fallback(): List<OwnNameHit>

    @GraphQLOperation("Node")
    fun node(): NodeHit

    @GraphQLOperation("ScalarTypename")
    fun scalarTypename(): List<String>

    @GraphQLOperation("Wrapper")
    fun wrapper(): List<WrapperHit>

    @GraphQLOperation("WrongDefault")
    fun wrongDefault(): List<WrongDefaultHit>

    @GraphQLOperation("WrongNames")
    fun wrongNames(): List<WrongNamesHit>

    @GraphQLOperation("WrongSubtype")
    fun wrongSubtype(): List<WrongSubtypeHit>
}

abstract class AbstractBook {
    var title: String = ""
}

data class ConcreteUnionResult(val title: String)

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = OwnNameOther::class)
@JsonSubTypes(
    JsonSubTypes.Type(value = OwnNameBook::class, name = "Book"),
    JsonSubTypes.Type(value = OwnNameMagazine::class, name = "Magazine")
)
interface OwnNameHit

data class OwnNameBook(val title: String) : OwnNameHit

data class OwnNameMagazine(val issue: Int) : OwnNameHit

@JsonTypeName("Other")
class OwnNameOther : OwnNameHit

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = NodeOther::class)
@JsonSubTypes(
    JsonSubTypes.Type(value = BookNodeResult::class, name = "BookNode"),
    JsonSubTypes.Type(value = MagazineNodeResult::class, name = "MagazineNode")
)
interface NodeHit

data class BookNodeResult(val id: String) : NodeHit

data class MagazineNodeResult(val issue: Int) : NodeHit

data class NodeOther(val id: String) : NodeHit

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.WRAPPER_OBJECT,
    property = "__typename",
    defaultImpl = WrapperOther::class
)
@JsonSubTypes(JsonSubTypes.Type(value = WrapperBook::class, name = "Book"))
interface WrapperHit

data class WrapperBook(val title: String) : WrapperHit

class WrapperOther : WrapperHit

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = UnrelatedDefault::class)
@JsonSubTypes(JsonSubTypes.Type(value = WrongDefaultBook::class, name = "Book"))
interface WrongDefaultHit

data class WrongDefaultBook(val title: String) : WrongDefaultHit

class UnrelatedDefault

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = WrongNamesOther::class)
@JsonSubTypes(JsonSubTypes.Type(value = WrongNamesBook::class, names = ["Novel"]))
interface WrongNamesHit

data class WrongNamesBook(val title: String) : WrongNamesHit

class WrongNamesOther : WrongNamesHit

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = WrongSubtypeOther::class)
@JsonSubTypes(JsonSubTypes.Type(value = UnrelatedBook::class, name = "Book"))
interface WrongSubtypeHit

data class UnrelatedBook(val title: String)

class WrongSubtypeOther : WrongSubtypeHit
