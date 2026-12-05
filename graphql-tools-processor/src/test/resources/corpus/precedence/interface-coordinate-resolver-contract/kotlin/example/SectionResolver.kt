package example

import jakarta.inject.Singleton

@Singleton
class SectionResolver : SectionResolverContract {
    override fun contractSummary(section: Section): String = "Contract summary of ${section.title}"
}
