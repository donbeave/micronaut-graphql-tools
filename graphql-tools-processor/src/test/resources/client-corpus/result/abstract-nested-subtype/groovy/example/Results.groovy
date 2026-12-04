package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

class Results {

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = Other)
    @JsonSubTypes([@JsonSubTypes.Type(value = BookHit, name = 'Book')])
    abstract static class Hit {
    }

    static class BookHit extends Hit {
        String title
        int pages
    }

    static class Other extends Hit {
    }
}
