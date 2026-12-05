package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

class Results {

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = Other::class)
    @JsonSubTypes(JsonSubTypes.Type(value = BookHit::class, name = "Book"))
    abstract class Hit

    class BookHit(var title: String?, var pages: Int) : Hit()

    class Other : Hit()
}
