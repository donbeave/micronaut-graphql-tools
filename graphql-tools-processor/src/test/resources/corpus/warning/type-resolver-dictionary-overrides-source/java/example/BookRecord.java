package example;

import io.micronaut.core.annotation.Introspected;

@Introspected
public class BookRecord {

    public String getAuthor() {
        return "author";
    }

}
