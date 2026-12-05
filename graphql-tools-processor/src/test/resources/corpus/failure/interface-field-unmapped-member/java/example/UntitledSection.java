package example;

import io.micronaut.core.annotation.Introspected;

@Introspected
public class UntitledSection implements IdentifiedSection {

    @Override
    public String getId() {
        return "1";
    }

    public String getUrl() {
        return "url";
    }

}
