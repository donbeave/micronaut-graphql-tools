package example;

import jakarta.inject.Singleton;

@Singleton
public class SectionResolver implements SectionResolverContract {
    @Override
    public String contractSummary(Section section) {
        return "Contract summary of " + section.getTitle();
    }
}
