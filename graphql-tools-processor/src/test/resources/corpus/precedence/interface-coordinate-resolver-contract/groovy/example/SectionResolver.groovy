package example

import jakarta.inject.Singleton

@Singleton
class SectionResolver implements SectionResolverContract {
    String contractSummary(Section section) { "Contract summary of ${section.title}" }
}
