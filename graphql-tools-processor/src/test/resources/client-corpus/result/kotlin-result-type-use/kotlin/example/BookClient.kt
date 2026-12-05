package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation
import java.util.ArrayList

data class Box<T>(var value: T)

open class Base<T>(open var value: T)

class Derived : Base<Array<String>>(arrayOf())

class NullableDerived : Base<Array<String?>>(arrayOf())

open class StringList<T> : ArrayList<T>()

class NonNullStringList : StringList<String>()

class NullableStringList : StringList<String?>()

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { direct }")
    fun direct(): Array<String>

    @GraphQLOperation("query { nullableDirect }")
    fun nullableDirect(): Array<String?>

    @GraphQLOperation("query { primitiveArray }")
    fun primitiveArray(): IntArray

    @GraphQLOperation("query { nullablePrimitiveArray }")
    fun nullablePrimitiveArray(): IntArray?

    @GraphQLOperation("query { primitiveEnum }")
    fun primitiveEnum(): IntArray

    @GraphQLOperation("query { boxed { value } }")
    fun boxed(): Box<Array<String>>

    @GraphQLOperation("query { nullableBoxed { value } }")
    fun nullableBoxed(): Box<Array<String?>>

    @GraphQLOperation("query { inherited { value } }")
    fun inherited(): Derived

    @GraphQLOperation("query { nullableInherited { value } }")
    fun nullableInherited(): NullableDerived

    @GraphQLOperation("query { items }")
    fun items(): NonNullStringList

    @GraphQLOperation("query { nullableItems }")
    fun nullableItems(): NullableStringList
}
