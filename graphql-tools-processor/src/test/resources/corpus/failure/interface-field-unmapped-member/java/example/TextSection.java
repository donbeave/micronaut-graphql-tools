package example;

import io.micronaut.core.annotation.Introspected;

@Introspected
public class TextSection implements Section {

    @Override
    public String getId() {
        return "1";
    }

    @Override
    public String getTitle() {
        return "title";
    }

    public String getText() {
        return "text";
    }

}
