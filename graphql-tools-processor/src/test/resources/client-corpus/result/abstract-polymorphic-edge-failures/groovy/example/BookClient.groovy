package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('AbstractBook')
    AbstractBook abstractBook()

    @GraphQLOperation('ConcreteUnionBranch')
    List<ConcreteUnionResult> concreteUnionBranch()

    @GraphQLOperation('Fallback')
    List<OwnNameHit> fallback()

    @GraphQLOperation('Node')
    NodeHit node()

    @GraphQLOperation('ScalarTypename')
    List<String> scalarTypename()

    @GraphQLOperation('Wrapper')
    List<WrapperHit> wrapper()

    @GraphQLOperation('WrongDefault')
    List<WrongDefaultHit> wrongDefault()

    @GraphQLOperation('WrongNames')
    List<WrongNamesHit> wrongNames()

    @GraphQLOperation('WrongSubtype')
    List<WrongSubtypeHit> wrongSubtype()
}

abstract class AbstractBook {
    String title
}

class ConcreteUnionResult {
    String title
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = OwnNameOther)
@JsonSubTypes([
    @JsonSubTypes.Type(value = OwnNameBook, name = 'Book'),
    @JsonSubTypes.Type(value = OwnNameMagazine, name = 'Magazine')
])
interface OwnNameHit {
}

class OwnNameBook implements OwnNameHit {
    String title
}

class OwnNameMagazine implements OwnNameHit {
    int issue
}

@JsonTypeName('Other')
class OwnNameOther implements OwnNameHit {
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
    int issue
}

class NodeOther implements NodeHit {
    String id
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT, property = '__typename', defaultImpl = WrapperOther)
@JsonSubTypes([@JsonSubTypes.Type(value = WrapperBook, name = 'Book')])
interface WrapperHit {
}

class WrapperBook implements WrapperHit {
    String title
}

class WrapperOther implements WrapperHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = UnrelatedDefault)
@JsonSubTypes([@JsonSubTypes.Type(value = WrongDefaultBook, name = 'Book')])
interface WrongDefaultHit {
}

class WrongDefaultBook implements WrongDefaultHit {
    String title
}

class UnrelatedDefault {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = WrongNamesOther)
@JsonSubTypes([@JsonSubTypes.Type(value = WrongNamesBook, names = ['Novel'])])
interface WrongNamesHit {
}

class WrongNamesBook implements WrongNamesHit {
    String title
}

class WrongNamesOther implements WrongNamesHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = WrongSubtypeOther)
@JsonSubTypes([@JsonSubTypes.Type(value = UnrelatedBook, name = 'Book')])
interface WrongSubtypeHit {
}

class UnrelatedBook {
    String title
}

class WrongSubtypeOther implements WrongSubtypeHit {
}
