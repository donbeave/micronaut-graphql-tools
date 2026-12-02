package example

import jakarta.inject.Singleton

@Singleton
class SectionResolver implements SectionResolverContract {
    @Override
    String contractSummary(Section section) { "Contract summary of ${section.title}" }
}
